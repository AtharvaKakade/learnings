package com.fusion.ServiceImpls;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.ClientRegisterRequest;
import com.fusion.Dtos.LoginRequest;
import com.fusion.Entity.*;
import com.fusion.Exceptions.MobileAlreadyExistsException;
import com.fusion.Exceptions.RoleNotFoundException;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.ClientRepository;
import com.fusion.Repository.OtpDataRepository;
import com.fusion.Repository.UserRepository;
import com.fusion.Repository.UserRoleRepository;
import com.fusion.Security.JwtUtils;
import com.fusion.Services.ClientRegistrationService;
import com.fusion.Services.SendEmailService;
import com.fusion.Services.WhatsappService;
import com.fusion.enums.ClientStatus;
import com.fusion.enums.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class ClientRegistrationServiceImpl implements ClientRegistrationService {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SendEmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private WhatsappService whatsappService;

    @Autowired
    private OtpDataRepository otpDataRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public ResponseEntity<?> authenticateUser(LoginRequest loginRequest) throws Exception {
        try {
            // First try to authenticate as associate

            System.out.println("Inside Controller");
            Users user = userRepository.findByMobile(loginRequest.getMobile()).orElse(null);
            System.out.println("Userr r r rr r r r " + user);
            Map<String, Object> response = new HashMap<>();

            String bcryptedPassword = passwordEncoder.encode(loginRequest.getPassword());
            System.out.println("Admin Bcrypted Password " + bcryptedPassword);
            if (user != null) {
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getMobile(),
                                loginRequest.getPassword()
                        )
                );
                UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getMobile());
                System.out.println("User Details   " + userDetails);
                String token = jwtUtils.generateToken(userDetails, user.getRole().getRole().toString());
                response.put("token", token);
                response.put("userType", user.getRole().getRole());
                return ResponseEntity.ok(ResponseUtil.buildResponse("Sign-in successful", HttpStatus.OK, response));
            }

            // Then try as client

            Client client = clientRepository.findByMobile(loginRequest.getMobile()).orElse(null);

            System.out.println("Cliiiient    " + client);
            if (client != null) {

                System.out.println("Mobile No Password " + client.getMobile());
                System.out.println("Password From Client means DB " + client.getPassword());
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getMobile(),
                                loginRequest.getPassword()
                        )
                );
                System.out.println("AUTHENTICATIONNNNNN " + authentication);
                UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getMobile());
                System.out.println("User Details   " + userDetails);
                System.out.println("check role  "+client.getRole().getRole().toString());
                String token = jwtUtils.generateToken(userDetails, client.getRole().getRole().toString());
                response.put("token", token);
                response.put("userType", client.getRole().getRole().toString());
                response.put("Application_Status", client.getStatus());
                response.put("clientType",client.getClientType());
                return ResponseEntity.ok(ResponseUtil.buildResponse("Sign-in successful", HttpStatus.OK, response));
            }else {

                    return ResponseEntity.ok((ResponseUtil.buildResponse("No User Found Please Register first", HttpStatus.NOT_FOUND, null)));

            }



        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credentials Not Matched " + e.getMessage());
        } catch (Exception e) {
            throw new Exception("Exception occurred " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> registerClient(ClientRegisterRequest request) throws JsonProcessingException {

        Client client = clientRepository.findByMobile(request.getMobile()).orElse(null);

        if (client != null && client.getStatus() == ClientStatus.OTP_VERIFIED) {
            throw new MobileAlreadyExistsException("Mobile number already registered");
        }
        System.out.println("here..!!");
            if (client != null && client.getStatus().equals(ClientStatus.PENDING_OTP)) {
                System.out.println("in pending otp");
                String otp = whatsappService.generateOtp(client.getMobile());
                OtpData otpData = new OtpData();
                otpData.setMobile(client.getMobile());
                otpData.setOtp(otp);
                otpDataRepository.save(otpData);
                whatsappService.sendMessage(otp, client.getMobile());
                return ResponseEntity.ok(ResponseUtil.buildResponse("User Registered Successfully and OTP Generated", HttpStatus.OK, null));

            } else {
                System.out.println("in new user");
                UserRole clientRole = userRoleRepository.findByRole(Role.CLIENT)
                        .orElseThrow(() -> new RoleNotFoundException("Default CLIENT role not found"));


                Client clientt = new Client();
                clientt.setMobile(request.getMobile());

    //        client.setPassword(passwordEncoder.encode(request.getPassword()));
                clientt.setRole(clientRole);
                clientt.setClientType(request.getClientType());
                clientt.setStatus(ClientStatus.PENDING_OTP);
                clientRepository.save(clientt);
                String otp = whatsappService.generateOtp(request.getMobile());
                OtpData otpData = new OtpData();
                otpData.setMobile(clientt.getMobile());
                otpData.setOtp(otp);
                otpDataRepository.save(otpData);
                whatsappService.sendMessage(otp, clientt.getMobile());
                return ResponseEntity.ok(ResponseUtil.buildResponse("User Registered Successfully", HttpStatus.OK, Map.of("Registered User ", clientt)));
            }
        }


    @Override
    public ResponseEntity<?> validateOtp(String otp, String mobileNo) {
        Client client = clientRepository.findByMobile(mobileNo).orElse(null);
        assert client != null;
//        if (client.isValidated()) {
//            return ResponseEntity.ok((ResponseUtil.buildResponse("User already validated", HttpStatus.OK, null)));
//        }
        OtpData otpData = otpDataRepository.findByOtpAndMobile(otp, mobileNo).orElse(null);
        if (otpData == null)
            return ResponseEntity.ok((ResponseUtil.buildResponse("OTP not found", HttpStatus.NOT_FOUND, null)));

        if (otpData.getOtp().equals(otp)) {
            System.out.println("kkkkkkkkkkk");
            client.setValidated(true);
            client.setStatus(ClientStatus.OTP_VERIFIED);
            clientRepository.save(client);
            return ResponseEntity.ok((ResponseUtil.buildResponse("Client validated", HttpStatus.OK, null)));
        }
        return ResponseEntity.ok((ResponseUtil.buildResponse("Client not validated", HttpStatus.NOT_ACCEPTABLE, null)));
    }

    @Override
    public ResponseEntity<?> regenerateOtp(String mobile) throws JsonProcessingException {
        OtpData otpData=otpDataRepository.findByMobile(mobile).orElse(null);
        if (otpData==null){
            OtpData otpData1=new OtpData();
            String otp=whatsappService.generateOtp(mobile);
            whatsappService.sendMessage(otp,mobile);
            otpData1.setOtp(otp);
            otpData1.setMobile(mobile);
            otpDataRepository.save(otpData1);
            return ResponseEntity.ok((ResponseUtil.buildResponse("OTP Regenerated Successfully!", HttpStatus.OK, null)));
        }
        String otp = whatsappService.generateOtp(mobile);
        otpData.setOtp(otp);
        whatsappService.sendMessage(otp, mobile);
        otpDataRepository.save(otpData);
        return ResponseEntity.ok((ResponseUtil.buildResponse("OTP Regenerated Successfully!", HttpStatus.OK, null)));
    }


    public ResponseEntity<?> setPassword(String mobile, String password) {
        Client client = clientRepository.findByMobile(mobile).orElseThrow(() -> new RuntimeException("No user exists with this email"));
        if (client.isValidated()) {
            System.out.println(password);
            String hash = passwordEncoder.encode(password);
            client.setPassword(hash);
            clientRepository.save(client);
            return ResponseEntity.ok((ResponseUtil.buildResponse("Password Set Successfully", HttpStatus.OK, null)));
        }
        return ResponseEntity.ok((ResponseUtil.buildResponse("Password Set Failed", HttpStatus.BAD_REQUEST, null)));
    }

    @Override
    public ResponseEntity<?> forgetPassword(String mobile) throws JsonProcessingException {
        Optional<Client> optionalClient = clientRepository.findByMobile(mobile);
        Client client;
        if(optionalClient.isEmpty()){
            return ResponseEntity.ok((ResponseUtil.buildResponse("No User Found Please Register first", HttpStatus.NOT_FOUND, null)));
        }else {
            client=optionalClient.get();
        }
        OtpData otpData=otpDataRepository.findByMobile(mobile).orElse(null);
        if (otpData==null){
            System.out.println("&*&*&&*&*&*&*&*&*&*&&*&*&");
            OtpData otpData1=new OtpData();

            String otp=whatsappService.generateOtp(mobile);
            otpData1.setMobile(mobile);
            otpData1.setOtp(otp);
            otpDataRepository.save(otpData1);
            whatsappService.sendMessage(otp,mobile);
            return ResponseEntity.ok((ResponseUtil.buildResponse("OTP Regenerated Successfully!", HttpStatus.OK, null)));

        }
        String otp = String.valueOf(regenerateOtp(mobile));
        otpData.setOtp(otp);
        whatsappService.sendMessage(otp,mobile);
        otpDataRepository.save(otpData);
        return ResponseEntity.ok((ResponseUtil.buildResponse("OTP Regenerated Successfully!", HttpStatus.OK, null)));
    }
}




// otp_verifction
