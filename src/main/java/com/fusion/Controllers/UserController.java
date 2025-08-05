package com.fusion.Controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.InvoiceDTO;
import com.fusion.Dtos.IpaisaRegisterDTO;
import com.fusion.Entity.Users;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.UserRepository;
import com.fusion.Security.JwtUtils;
import com.fusion.Services.ClientService;
import com.fusion.Services.UserService;
import com.fusion.enums.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private ClientService clientService;
    
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;


    @GetMapping("/pending-applications")
    public ResponseEntity<?> getApplicationsSubmittedToLegal(@RequestHeader("Authorization") String token,
                                                             @RequestParam (defaultValue = "0")int pageNo,
                                                             @RequestParam (defaultValue = "10")int pageNumber,
                                                             @RequestParam (required = false)ClientType clientType,
                                                             @RequestParam(required = false) ClientStatus clientStatus){

        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null) return ResponseUtil.buildResponse("User not found", HttpStatus.OK, null);
        
        Role role = user.getRole().getRole();
        return  clientService.getPendingApplications(pageNo, pageNumber,role,clientType,clientStatus,mobile);
    }



//    @GetMapping("/get")
//    public ResponseEntity<?>getClientDetails(@RequestParam String mobile){
//        return userService.getClientDetails(mobile);
//    }
//
//    /// legal team phasa
//
    @PutMapping("/check-doc")
    public ResponseEntity<?> documentCheckByLegal(@RequestHeader("Authorization") String token,
                                                  @RequestParam Long id,
                                                  @RequestParam String comment,
                                                  @RequestParam DocumentStatus documentStatus){

        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);

        return userService.documentCheck(mobile,id, comment, documentStatus);
    }

    @GetMapping("/paymentdetails")
    public ResponseEntity<?>getPaymentDetails(@RequestHeader("Authorization") String token,
                                              @RequestParam Long id){
        return userService.getPaymentDetails(id);
    }


    @PostMapping("/change/paymentstatus")
    public ResponseEntity<?> changePaymentStatus(@RequestHeader("Authorization") String token,
                                                 @RequestParam Long id,
                                                 @RequestParam String comment,
                                                 @RequestParam PaymentStatus paymentStatus){
        token =token.substring(7);
        String mobile= jwtUtils.extractMobile(token);

        return userService.changePaymentStatus(mobile,id,comment,paymentStatus);
    }

    @GetMapping("/existing-users")
    public ResponseEntity<?> getExistingUsers(@RequestParam String role,@RequestParam(required = false)String searchBy) throws IOException {
        return userService.getExistingUsers(role,searchBy);
    }

    //particular client info
    @GetMapping("/get")
    public ResponseEntity<?> getSingleClient(@RequestHeader("Authorization") String token,
                                             @RequestParam String clientMobile){
        token =token.substring(7);
        String mobile= jwtUtils.extractMobile(token);
        return clientService.getParticularClientToUser(mobile,clientMobile);
    }



    //ipaisa register
    @PostMapping("/ipaisa/register")
    public ResponseEntity<?> ipaisaRegister(@RequestHeader("Authorization") String token,
                                            @RequestBody IpaisaRegisterDTO dto,
                                            @RequestParam Long clientId,
                                            @RequestParam ClientType clientType) throws IOException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return userService.ipaisaRegister(mobile,dto,clientId,clientType);
    }

    //assign client

    @PostMapping("/assignClient")
    public ResponseEntity<?> assignClient(@RequestParam Long userId,
                                          @RequestParam (required = false)Long clientId,
                                          @RequestParam (required = false)ClientType clientType,
                                          @RequestParam (required = false) Long productRequestID){

        return userService.assignClient(userId, clientId,clientType,productRequestID);
    }

    //head la member chi list
    @GetMapping("/members")
    public ResponseEntity<?> getMemberList(@RequestHeader ("Authorization") String token){
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return userService.getMemberList(mobile);
    }

    @GetMapping("/payment-details")
    public ResponseEntity<?> getAllPayments(@RequestHeader ("Authorization") String token,
                                            @RequestParam Long clientId,
                                            @RequestParam ClientType clientType){
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return userService.getAllPayments(clientId,clientType);
    }
    // pass to legal from ONBOARDING
    @PostMapping("/passToLegal")
    public ResponseEntity<?> passFromOnboarding(@RequestParam Long clientID,
                                                @RequestParam ClientType clientType){
        return clientService.passFromOnboarding(clientID,clientType);
    }

    @GetMapping("/count")
    public ResponseEntity<?> getPendingApplicationsCount(@RequestHeader ("Authorization") String token){
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return userService.getPendingApplicationsCount(mobile);
    }

    // services register
    @PostMapping("/services-register")
    public ResponseEntity<?> servicesRegister(@RequestHeader ("Authorization") String token,
                                              @RequestParam String parentId,
                                              @RequestParam String payin,
                                              @RequestParam String payout,
                                              @RequestParam Long clientId,
                                                  @RequestParam ClientType clientType) throws JsonProcessingException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return userService.servicesRegister(mobile,parentId,payin,payout,clientId,clientType);

    }

    @PostMapping("/generateInvoice")
    public ResponseEntity<?> generateInvoice(@RequestHeader ("Authorization") String token,
                                             @RequestBody InvoiceDTO dto) throws JsonProcessingException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.generateInvoice(mobile, dto);
    }

}


