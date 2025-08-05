package com.fusion.ServiceImpls;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fusion.Dtos.*;
import com.fusion.Entity.*;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.*;
import com.fusion.Services.SendEmailService;
import com.fusion.Services.UserService;
import com.fusion.Services.WhatsappService;
import com.fusion.enums.*;
import jakarta.transaction.Transactional;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private IndividualClientRepository individualClientRepository;

    @Autowired
    private DocRepository docRepository;

    @Autowired
    private BusinessClientRepository businessClientRepository;

    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    private AuthorityRepo authorityRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private WhatsappService whatsappService;

    @Autowired
    private SendEmailService emailService;

    @Autowired
    private InvoiceRepo invoiceRepo;

    @Value("${ipaisa.register.url}")
    private String ipaisaUrl;

    @Value("${services.register.url}")
    private String servicesUrl;

    @Autowired
    private OtpDataRepository otpDataRepository;

    @Override
    public ResponseEntity<?> sendOtpForUserRegistration(String mobile) throws JsonProcessingException {
        Users user = userRepository.findByMobile(mobile).orElse(null);

        if (user != null && user.isActive())
            return ResponseEntity.ok(ResponseUtil.buildResponse("User already registered", HttpStatus.BAD_REQUEST, null));


        String otp = whatsappService.generateOtp(mobile);
        OtpData otpData = new OtpData();
        otpData.setMobile(mobile);
        otpData.setOtp(otp);
        otpDataRepository.save(otpData);

        whatsappService.sendMessage(otp, mobile);

        return ResponseEntity.ok(ResponseUtil.buildResponse("OTP sent successfully", HttpStatus.OK, null));
    }

    @Override
    public ResponseEntity<?> validateOtp(String otp, String mobileNo) {
        OtpData otpData = otpDataRepository.findByOtpAndMobile(otp, mobileNo).orElse(null);
        if (otpData == null)
            return ResponseEntity.ok((ResponseUtil.buildResponse("OTP not found", HttpStatus.NOT_FOUND, null)));

        if (otpData.getOtp().equals(otp)) {
            System.out.println("kkkkkkkkkkk");
            return ResponseEntity.ok((ResponseUtil.buildResponse("User validated", HttpStatus.OK, null)));
        }
        return ResponseEntity.ok((ResponseUtil.buildResponse("User not validated", HttpStatus.NOT_ACCEPTABLE, null)));
    }


    @Override
    public ResponseEntity<?> addUser(AddUserDTO dto) {
//        Users users = userRepository.findByMobile(d)
        if (userRepository.findByMobile(dto.getMobile()).isPresent())
            return ResponseEntity.ok(ResponseUtil.buildResponse("User already added try logging in or reset password if unknown", HttpStatus.BAD_REQUEST, null));

        UserRole userRole = userRoleRepository.findByRole(dto.getRole()).orElse(null);
        if (userRole == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User Role entered is incorrect", HttpStatus.BAD_REQUEST, null));

        String password = passwordEncoder.encode("User@1234");

        Users user = new Users();
        user.setMobile(dto.getMobile());
        user.setEmail(dto.getEmail());
        user.setPassword(password);
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setRole(userRole);
        user.setActive(true);
        userRepository.save(user);
        return ResponseEntity.ok(ResponseUtil.buildResponse("User added successfully", HttpStatus.OK, Map.of("user", user)));

    }


    @Override
    public ResponseEntity<?> getClientDetails(String mobile) {
        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("user not found for given mobile", HttpStatus.NOT_FOUND, null));

        Map<String, Object> response = new HashMap<>();
        String clientType = String.valueOf(client.getClientType());
        if (clientType.equals("INDIVIDUAL")) {
            IndividualClient individualClient = individualClientRepository.findById(client.getIndividualClient().getId()).orElse(null);
            if (individualClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Users details not added yet", HttpStatus.OK, null));
            response.put("Client details", individualClient);
            Long id = individualClient.getId();
            List<Docs> docs = docRepository.findByIndividualClientId(id);
            response.put("Documents", docs);
            return ResponseEntity.ok(ResponseUtil.buildResponse("User details", HttpStatus.OK, Map.of("Details", response)));
        }


        if (client == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        response.put("Client details", businessClient);
        Long id = businessClient.getId();
        List<Docs> docsList = docRepository.findByBusinessClientId(id);
        response.put("Documents", docsList);
        return ResponseEntity.ok(ResponseUtil.buildResponse("User details", HttpStatus.OK, Map.of("Details", response)));

    }

    @Override
    public ResponseEntity<?> documentCheck(String mobile, Long id, String comment, DocumentStatus documentStatus) {
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not present", HttpStatus.NOT_FOUND, null));

        Docs doc = docRepository.findById(id).orElse(null);
        if (doc == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Doc not present", HttpStatus.NOT_FOUND, null));

        doc.setComment(comment);
        doc.setDocumentStatus(documentStatus);
        doc.setMarkedByUser(user);
        docRepository.save(doc);

//        List<String> failed = new ArrayList<>();

        String body = "Dear User,\n\n" +
                "The document "+doc.getFileType()+" you submitted have been rejected during the verification process:\n\n" +
                "\n" +
                "Please re-upload the above document at your earliest convenience to continue the onboarding process.\n\n" +
                "If you have any questions, feel free to contact our support team.\n" +
                "Regards,\n" +
                "Verification Team\n" +
                "Fusion";
        String subject = "Verification Update: Document Rejected – Re-upload Needed";

//        Long clientId;
        if (doc.getIndividualClient() == null) {
            Long clientId = doc.getBusinessClient().getId();
            List<Docs> docList = docRepository.findByBusinessClientId(clientId);
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));
            if(documentStatus.equals(DocumentStatus.REJECTED)) {
                String cMail = businessClient.getEmail();
                emailService.sendMail(cMail, subject, body);
            }
//
            for (Docs d : docList) {
                if (isDocumentChecked(d)) {
//                    failed.add(d.getFileType());
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Document checked  successfully also check the rest ones", HttpStatus.OK, null));
                }
            }
            businessClient.setDocumentVerified(true);
            businessClient.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
            businessClient.setAssignedTo(null);
            businessClientRepository.save(businessClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client successfully verified by legal team and forwarded further", HttpStatus.OK, null));

        } else if (doc.getBusinessClient() == null) {
            Long clientId = doc.getIndividualClient().getId();
            List<Docs> docList = docRepository.findByIndividualClientId(clientId);
            IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
            if(documentStatus.equals(DocumentStatus.REJECTED)) {
                String cMail = individualClient.getEmail();
                emailService.sendMail(cMail, subject, body);
            }
            if (individualClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));

            for (Docs d : docList) {
                if (isDocumentChecked(d))
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Document checked  successfully also check the rest ones", HttpStatus.OK, null));
            }

            individualClient.setDocumentVerified(true);
            individualClient.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
            individualClient.setAssignedTo(null);
            individualClientRepository.save(individualClient);

            return ResponseEntity.ok(ResponseUtil.buildResponse("Client successfully verified by legal team and forwarded further", HttpStatus.OK, null));
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found with this doc", HttpStatus.NOT_FOUND, null));
    }

    private boolean isDocumentChecked(Docs docs) {
        return docs.getDocumentStatus() != DocumentStatus.APPROVED;
    }

    @Override
    public ResponseEntity<?> changePaymentStatus(String mobile, Long id, String comment, PaymentStatus paymentStatus) {

        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found for the given mobile number", HttpStatus.NOT_FOUND, null));

        String clientType = null;
        Long clientId = null;
        String userRole = (user.getRole().getRole()).toString();

        String body = "Dear Customer,\n" +
                "We regret to inform you that your recent payment could not be processed and has been rejected during verification.\n" +
                "Because of "+comment+
                "Please review your payment details and re-initiate the transaction to avoid delays in your onboarding process.\n" +
                "If you believe this was a mistake or need any assistance, feel free to reach out to our support team.\n" +
                "Regards,\n" +
                "The Fusion team\n";
        String subject="Payment Rejected – Action Required to Complete Your Onboarding";

        if (userRole.equals("FINANCE_HEAD") || userRole.equals("FINANCE_MEMBER")) {
            PaymentDetails paymentDetails = paymentDetailsRepository.findById(id).orElse(null);
            if (paymentDetails == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("PAYMENT NOT FOUND ", HttpStatus.NOT_FOUND, null));
            if (paymentDetails.getInvoice().getBusinessClient() != null) {
                clientType = String.valueOf(paymentDetails.getInvoice().getBusinessClient().getClient().getClientType());
                clientId = paymentDetails.getInvoice().getBusinessClient().getId();
            } else {
                clientType = String.valueOf(paymentDetails.getInvoice().getIndividualClient().getClient().getClientType());
                clientId = paymentDetails.getInvoice().getIndividualClient().getId();
            }

            System.out.println(paymentStatus);
//            if (paymentStatus.equals(PaymentStatus.APPROVED)) {

            if (clientType.equals("INDIVIDUAL")) {

//            Long clientId= paymentDetails.getClientId();
                IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
                if (individualClient == null)
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Client not present", HttpStatus.NOT_FOUND, null));
                paymentDetails.setPaymentStatus(paymentStatus);
                paymentDetails.setMarkedByUser(user);
                paymentDetails.setComment(comment);
                paymentDetailsRepository.save(paymentDetails);
                if(paymentStatus.equals(PaymentStatus.REJECTED)){
                    emailService.sendMail(individualClient.getEmail(), subject, body);
                } else if (paymentStatus.equals(PaymentStatus.APPROVED)) {
                    individualClient.setClientStatus(ClientStatus.PENDING_ID_CREATION);
                }
                individualClient.setAssignedTo(null);
                individualClientRepository.save(individualClient);

                return ResponseEntity.ok(ResponseUtil.buildResponse("Payment-Status changed ", HttpStatus.OK, null));
            }

//        Long clientId= paymentDetails.getClientId();
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("User not present", HttpStatus.NOT_FOUND, null));
            System.out.println(paymentStatus);
            paymentDetails.setPaymentStatus(paymentStatus);
            paymentDetails.setMarkedByUser(user);
            paymentDetails.setComment(comment);
            paymentDetailsRepository.save(paymentDetails);
            if(paymentStatus.equals(PaymentStatus.REJECTED)){
                emailService.sendMail(businessClient.getEmail(), subject, body);
            } else if (paymentStatus.equals(PaymentStatus.APPROVED)) {
                businessClient.setClientStatus(ClientStatus.PENDING_ID_CREATION);
            }
            businessClient.setAssignedTo(null);
            businessClientRepository.save(businessClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Payment-Status changed", HttpStatus.OK, null));
        }
//        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("payment Status can be changed by only FINANCE Team", HttpStatus.OK, null));

    }

    @Override
    public ResponseEntity<?> getAllPayments(Long clientId, ClientType clientType) {
        if (clientType.equals(ClientType.BUSINESS)) {
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("BusinessClient not Present", HttpStatus.NOT_FOUND, null));
            }
            List<ClientInvoices> invoices = invoiceRepo.findByBusinessClient(businessClient);
            List<PaymentDetails> paymentDetailsList = new ArrayList<>();
            for (ClientInvoices invoice : invoices) {
                PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                if (paymentDetails != null) {
                    paymentDetailsList.add(paymentDetails);
                }
            }
            return ResponseEntity.ok(ResponseUtil.buildResponse("paymentDetails", HttpStatus.OK, Map.of("payemntDetails", paymentDetailsList)));
        }
        IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
        if (individualClient == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("IndividualClient not Present", HttpStatus.NOT_FOUND, null));
        }
        List<ClientInvoices> invoices = invoiceRepo.findByIndividualClient(individualClient);
        List<PaymentDetails> paymentDetailsList = new ArrayList<>();
        for (ClientInvoices invoice : invoices) {
            PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
            if (paymentDetails != null) {
                paymentDetailsList.add(paymentDetails);
            }
        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("paymentDetails", HttpStatus.OK, Map.of("payemntDetails", paymentDetailsList)));
    }

    @Override
    public ResponseEntity<?> getPaymentDetails(Long id) {
        PaymentDetails paymentDetails = paymentDetailsRepository.findById(id).orElse(null);
        if (paymentDetails == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Payment Details NOT FOUND ", HttpStatus.NOT_FOUND, null));

        return ResponseEntity.ok(ResponseUtil.buildResponse("Details", HttpStatus.OK, Map.of("Payment details", paymentDetails)));
    }

    @Override
    public ResponseEntity<?> getExistingUsers(String role, String searchBy) throws IOException {
        OkHttpClient okHttpClient = new OkHttpClient();
//        String url = "https://testapi.ipaisa.co.in/myapp/auth/fusion/getUsersByRole";
//        HttpUrl apiUrl=new HttpUrl.Builder().scheme("https").host(url).addQueryParameter("role",role).addQueryParameter("searchBy",searchBy).build();
        HttpUrl apiUrl = HttpUrl.parse("https://testapi.ipaisa.co.in/myapp/auth/fusion/getUsersByRole").newBuilder().addQueryParameter("role", role).addQueryParameter("searchBy", searchBy).build();
        Request request = new Request.Builder().url(apiUrl).get().build();
        try (Response response = okHttpClient.newCall(request).execute()) {
//            System.out.println(response.body().string());
            if (response.isSuccessful()) {
                ObjectMapper mapper = new ObjectMapper();
                String responseBody = response.body().string();
                List<Map<String, Object>> parsedBody;
                try {
                    parsedBody = mapper.readValue(responseBody, new TypeReference<>() {
                    });
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                return ResponseEntity.ok(ResponseUtil.buildResponse("Retailers list", HttpStatus.OK, Map.of("List", parsedBody)));
            }

        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Retailers List not found", HttpStatus.OK, null));
    }

    @Transactional
    @Override
    public ResponseEntity<?> ipaisaRegister(String mobile, IpaisaRegisterDTO newDTO, Long clientId, ClientType clientType) throws IOException {

        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        String clientEmail = null;
        String clientMobile = null;
        String name = null;
        ProductsInfo productsInfo = null;
        IndividualClient individualClient=null;
        BusinessClient businessClient=null;
        if (clientType.equals(ClientType.INDIVIDUAL)) {
            individualClient = individualClientRepository.findById(clientId).orElse(null);
            if (individualClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));

            productsInfo = productInfoRepository.findByIndividualClient_IdAndProductType(clientId, EDProducts.IPaisa).orElse(null);
            if (productsInfo == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Not applied yet", HttpStatus.BAD_REQUEST, null));
            newDTO.setFirstName(individualClient.getFirstName());
            newDTO.setMiddleName(individualClient.getMiddleName());
            newDTO.setLastName(individualClient.getLastName());
            newDTO.setDob(individualClient.getDob());
            newDTO.setEmail(individualClient.getEmail());
            newDTO.setMobileNumber(individualClient.getClient().getMobile());
            newDTO.setAadharNumber(individualClient.getAadhar());
            newDTO.setBussinessName(individualClient.getBusinessName());
//            newDTO.setUtype(newDTO.getUtype());
//            newDTO.setCategory(newDTO.getCategory());
//            newDTO.setBulkPayout(newDTO.getBulkPayout());
            newDTO.setAddress(individualClient.getAddress().getAddress());
            newDTO.setPincode(individualClient.getAddress().getPincode());
            newDTO.setDistrict(individualClient.getAddress().getDistrict());
            newDTO.setState(individualClient.getAddress().getState());
            newDTO.setCountry(individualClient.getAddress().getCountry());
//            newDTO.setParentId(newDTO.getParentId());
            newDTO.setCommissionsurcharge(newDTO.getCommissionsurcharge());
//            newDTO.setPercentage(dto.getPercentage());
//            newDTO.setSetCharges(dto.getSetCharges());
            clientEmail = individualClient.getEmail();
            clientMobile = individualClient.getClient().getMobile();
            name = individualClient.getFirstName()+" "+individualClient.getLastName();


        } else if (clientType.equals(ClientType.BUSINESS)) {
            businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
            }

            productsInfo = productInfoRepository.findByBusinessClient_IdAndProductType(clientId, EDProducts.IPaisa).orElse(null);
            if (productsInfo == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Not applied yet", HttpStatus.BAD_REQUEST, null));
//            IpaisaRegisterDTO newDTO = new IpaisaRegisterDTO();
            List<CompanyAuthorities> authoritiesList = authorityRepository.findByBusinessClientId(businessClient.getId());
            if (!authoritiesList.isEmpty()) {
                System.out.println("notttttttttttttttttnullllllllllllll");
                CompanyAuthorities authority = authoritiesList.get(0);
                System.out.println(authority.getAadharNumber());
                System.out.println(" jaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
                newDTO.setFirstName(authority.getFirstName());
                newDTO.setMiddleName(authority.getMiddleName());
                newDTO.setLastName(authority.getLastName());
                newDTO.setDob(authority.getDob());
                newDTO.setEmail(businessClient.getEmail());
                newDTO.setMobileNumber(businessClient.getClient().getMobile());
                newDTO.setAadharNumber(authority.getAadharNumber());
                newDTO.setBussinessName(businessClient.getCompanyName());
//                newDTO.setUtype(dto.getUtype());
//                newDTO.setCategory(dto.getCategory());
//                newDTO.setBulkPayout(dto.getBulkPayout());
                newDTO.setAddress(businessClient.getAddress().getAddress());
                newDTO.setPincode(businessClient.getAddress().getPincode());
                newDTO.setState(businessClient.getAddress().getState());
                newDTO.setDistrict(businessClient.getAddress().getDistrict());
                newDTO.setCountry(businessClient.getAddress().getCountry());
//                newDTO.setParentId(dto.getParentId());
//                newDTO.setCommissionsurcharge(dto.getCommissionsurcharge());
//                newDTO.setPercentage(dto.getPercentage());
//                newDTO.setSetCharges(dto.getSetCharges());
                clientEmail = businessClient.getEmail();
                clientMobile = businessClient.getClient().getMobile();
                name = authority.getFirstName()+" "+authority.getLastName();
                System.out.println(newDTO);
            } else {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Authority not added yet", HttpStatus.NOT_FOUND, null));
            }
        }
        OkHttpClient client = new OkHttpClient();
        ObjectMapper mapper = new ObjectMapper();


        String json = mapper.writeValueAsString(newDTO);

        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request request = new Request.Builder()
//                .url("https://testapi.ipaisa.co.in/myapp/auth/fusion/register")
                .url(ipaisaUrl)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            Map<String, Object> parsedBody = mapper.readValue(responseBody, new TypeReference<>() {
            });

            String userId = "";

// Get statusCode and statusCodeValue from the root
            String statusCode = (String) parsedBody.get("statusCode");
            Integer statusCodeValue = (Integer) parsedBody.get("statusCodeValue");

            if ("CREATED".equals(statusCode) && statusCodeValue != null && statusCodeValue == 201) {
                Map<String, Object> outerBody = (Map<String, Object>) parsedBody.get("body");
                if (outerBody != null) {
                    Map<String, Object> user1 = (Map<String, Object>) outerBody.get("user");
                    if (user != null) {
                        userId = (String) user1.get("userid");
                        System.out.println("User ID: " + userId);
                    } else {
                        System.out.println("User object is missing in body.");
                    }
                } else {
                    System.out.println("Body is missing in response.");
                }
            } else {
                System.out.println("Status is not CREATED or statusCodeValue is not 201");
            }


            System.out.println(responseBody);
            if (response.isSuccessful()) {
                productsInfo.setUserId(userId);
                productsInfo.setIdStatus(IDStatus.CREATED);
                productsInfo.setCreatedBy(user);
                productInfoRepository.save(productsInfo);
                String message = "Dear Client,\n\n"
                        + "Congratulations! Your ID has been successfully created on iPaisa.\n\n"
                        + "You can now log in using the following credentials:\n"
                        + "Username: your registered email\n"
                        + "Password: your registered mobile number\n\n"
                        + "We recommend changing your password after your first login for security reasons.\n\n"
                        + "Login here: https://ipaisa.co.in/signin\n\n"
                        + "If you have any questions or need assistance, feel free to reach out to our support team.\n\n"
                        + "Thank you for choosing iPaisaServices.\n\n"
                        + "Best regards,\n"
                        + "The Fusion Team.";


                String wpmsg = "\"Hi %s, your iPaisa ID is created ✅ Login: https://ipaisa.co.in/signin | You can find you login credentials in your registered email\",\n";
                String subject = "Welcome to iPaisa – Your Account Has Been Successfully Created";

                if(clientType.equals(ClientType.INDIVIDUAL)){
                    individualClient.setClientStatus(ClientStatus.SUCCESSFULLY_ONBOARDED);
                    individualClientRepository.save(individualClient);
                }
                else {
                    businessClient.setClientStatus(ClientStatus.SUCCESSFULLY_ONBOARDED);
                    businessClientRepository.save(businessClient);
                }
                emailService.sendMail(clientEmail, subject, message);
                whatsappService.constructIdCreatedPayload(name, "https://ipaisa.co.in/signin",clientMobile);
                return ResponseEntity.ok(ResponseUtil.buildResponse("User registered successfully", HttpStatus.OK, Map.of("data", parsedBody)));
            }
        }
//        return ResponseEntity.ok(ResponseUtil.buildResponse("Individual client assigned successfully", HttpStatus.OK, null));

        return ResponseEntity.ok(ResponseUtil.buildResponse("User not registered", HttpStatus.BAD_REQUEST, null));


    }

    @Override
    public ResponseEntity<?> assignClient(Long userId, Long clientId, ClientType clientType, Long productRequestID) {

        Users user = userRepository.findById(userId).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        if (productRequestID != null) {
            ProductsInfo productsInfo = productInfoRepository.findById(productRequestID).orElse(null);
            if (productsInfo == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Product Request not found", HttpStatus.NOT_FOUND, null));

            productsInfo.setAssignedTo(user);
            productInfoRepository.save(productsInfo);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Member successfully assigned", HttpStatus.OK, null));
        }
        if (clientType.equals(ClientType.INDIVIDUAL)) {
            IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
            if (individualClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));

            if (user.getRole().getRole() == Role.ID_HEAD) {
            }
            individualClient.setAssignedTo(user);
            individualClientRepository.save(individualClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Individual client assigned successfully", HttpStatus.OK, null));

        } else if (clientType.equals(ClientType.BUSINESS)) {
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));

            businessClient.setAssignedTo(user);
            businessClientRepository.save(businessClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Business client assigned successfully", HttpStatus.OK, null));
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Invalid client type", HttpStatus.BAD_REQUEST, null));
    }

    @Override
    public ResponseEntity<?> getMemberList(String mobile) {
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("USer not found", HttpStatus.NOT_FOUND, null));
        List<Users> membersList = List.of();
        if (user.getRole().getRole().equals(Role.LEGAL_HEAD)) {
            membersList = userRepository.findByRole_role(Role.LEGAL_MEMBER);
        } else if (user.getRole().getRole().equals(Role.FINANCE_HEAD)) {
            membersList = userRepository.findByRole_role(Role.FINANCE_MEMBER);
        } else if (user.getRole().getRole().equals(Role.ID_HEAD)) {
            membersList = userRepository.findByRole_role(Role.ID_MEMBER);
        } else {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Not authorized to get members list", HttpStatus.BAD_REQUEST, null));
        }
        List<MemberResponseList> list = new ArrayList<>();
        for (Users users : membersList) {
            MemberResponseList member = new MemberResponseList();
            member.setId(users.getId());
            member.setFirstName(users.getFirstName());
            member.setLastName(users.getLastName());
            member.setRole(users.getRole().getRole());
            member.setActive(users.isActive());
            list.add(member);
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Team list", HttpStatus.OK, Map.of("list", list)));
    }

    @Override
    public ResponseEntity<?> getPendingApplicationsCount(String mobile) {
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        }

        Role role = user.getRole().getRole();
        Map<String, Integer> countMap = new HashMap<>();

        if (role == Role.LEGAL_HEAD || role == Role.LEGAL_MEMBER) {
            IndividualClientFilterRequest filterRequest = new IndividualClientFilterRequest();
            BusinessClientFilterRequest bfilterRequest = new BusinessClientFilterRequest();

            filterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
            bfilterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);

            if (role == Role.LEGAL_MEMBER) {
                filterRequest.setAssignedTo(user.getId());
                bfilterRequest.setAssignedTo(user.getId());
            }

            countMap.put("legal", (int) individualClientRepository.count(IndividualClientSpecification.getClients(filterRequest)));
            countMap.put("blegal", (int) businessClientRepository.count(BusinessClientSpecification.getClients(bfilterRequest)));
        } else if (role == Role.FINANCE_HEAD || role == Role.FINANCE_MEMBER) {
            IndividualClientFilterRequest filterRequest = new IndividualClientFilterRequest();
            BusinessClientFilterRequest bfilterRequest = new BusinessClientFilterRequest();

            filterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
            bfilterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);

            if (role == Role.FINANCE_MEMBER) {
                filterRequest.setAssignedTo(user.getId());
                bfilterRequest.setAssignedTo(user.getId());
            }

            countMap.put("finance", (int) individualClientRepository.count(IndividualClientSpecification.getClients(filterRequest)));
            countMap.put("bfinance", (int) businessClientRepository.count(BusinessClientSpecification.getClients(bfilterRequest)));
        } else if (role == Role.ID_HEAD || role == Role.ID_MEMBER) {
            IndividualClientFilterRequest filterRequest = new IndividualClientFilterRequest();
            BusinessClientFilterRequest bfilterRequest = new BusinessClientFilterRequest();

            filterRequest.setClientStatus(ClientStatus.PENDING_ID_CREATION);
            bfilterRequest.setClientStatus(ClientStatus.PENDING_ID_CREATION);

            if (role == Role.ID_MEMBER) {
                filterRequest.setAssignedTo(user.getId());
                bfilterRequest.setAssignedTo(user.getId());
            }

            countMap.put("id", (int) individualClientRepository.count(IndividualClientSpecification.getClients(filterRequest)));
            countMap.put("bid", (int) businessClientRepository.count(BusinessClientSpecification.getClients(bfilterRequest)));
        } else if (role == Role.ADMIN) {
            for (ClientStatus status : List.of(ClientStatus.PENDING_LEGAL_VERIFICATION, ClientStatus.PENDING_FINANCE_VERIFICATION, ClientStatus.PENDING_ID_CREATION)) {
                IndividualClientFilterRequest filterRequest = new IndividualClientFilterRequest();
                BusinessClientFilterRequest bfilterRequest = new BusinessClientFilterRequest();

                filterRequest.setClientStatus(status);
                bfilterRequest.setClientStatus(status);

                int count = (int) individualClientRepository.count(IndividualClientSpecification.getClients(filterRequest));
                int bcount = (int) businessClientRepository.count(BusinessClientSpecification.getClients(bfilterRequest));

                switch (status) {
                    case PENDING_LEGAL_VERIFICATION -> {
                        countMap.put("legal", count);
                        countMap.put("blegal", bcount);
                    }
                    case PENDING_FINANCE_VERIFICATION -> {
                        countMap.put("finance", count);
                        countMap.put("bfinance", bcount);
                    }
                    case PENDING_ID_CREATION -> {
                        countMap.put("id", count);
                        countMap.put("bid", bcount);
                    }
                }
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Pending counts by role", HttpStatus.OK, Map.of("Count", countMap)));
    }


    @Transactional
    @Override
    public ResponseEntity<?> servicesRegister(String mobile, String parentId, String payin, String payout, Long clientId, ClientType clientType) throws JsonProcessingException {
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        String clientEmail = null;
        String clientMobile = null;
        String name = null;

        ProductsInfo productsInfo = null;
        AddServiceDTO serviceDTO = new AddServiceDTO();
//        ProductsInfo serviceProduct = null;
        if (clientType == ClientType.INDIVIDUAL) {
            IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
            }
             ProductsInfo ipaisaProduct = productInfoRepository.findByIndividualClient_IdAndProductType(individualClient.getId(), EDProducts.IPaisa).orElse(null);
            if (ipaisaProduct == null || ipaisaProduct.getUserId() == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Please apply first for IPaisa!", HttpStatus.BAD_REQUEST, null));
            productsInfo = productInfoRepository.findByIndividualClient_IdAndProductType(individualClient.getId(), EDProducts.IPaisa).orElse(null);
            if (productsInfo == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Please apply first for IPaisa Services!", HttpStatus.BAD_REQUEST, null));

            serviceDTO.setUserId(productsInfo.getUserId());
            serviceDTO.setFirstName(individualClient.getFirstName());
            serviceDTO.setLastName(individualClient.getLastName());
            serviceDTO.setContactNo(individualClient.getClient().getMobile());
            serviceDTO.setEmail(individualClient.getEmail());
            serviceDTO.setOrganisationName(individualClient.getBusinessName());
            serviceDTO.setParentId(parentId);
            serviceDTO.setPayin(payin);
            serviceDTO.setPayout(payout);
            clientEmail = individualClient.getEmail();
            clientMobile = individualClient.getClient().getMobile();
            name = individualClient.getFirstName()+""+individualClient.getLastName();
        } else if (clientType.equals(ClientType.BUSINESS)) {
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
            }
            productsInfo = productInfoRepository.findByBusinessClient_IdAndProductType(clientId, EDProducts.IpaisaServices).orElse(null);
            if (productsInfo == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Not applied yet", HttpStatus.BAD_REQUEST, null));
            ProductsInfo ipaisaProduct = productInfoRepository.findByBusinessClient_IdAndProductType(businessClient.getId(), EDProducts.IPaisa).orElse(null);
            if (ipaisaProduct == null || ipaisaProduct.getUserId() == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("Please apply first for IPaisa!", HttpStatus.BAD_REQUEST, null));
//            IpaisaRegisterDTO newDTO = new IpaisaRegisterDTO();
            List<CompanyAuthorities> authoritiesList = authorityRepository.findByBusinessClientId(businessClient.getId());

            if (authoritiesList != null) {
                CompanyAuthorities authority = authoritiesList.get(0);
                System.out.println(authority.getAadharNumber());
                System.out.println(" jaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
                serviceDTO.setUserId(ipaisaProduct.getUserId());
                serviceDTO.setFirstName(authority.getFirstName());
                serviceDTO.setLastName(authority.getLastName());
                serviceDTO.setContactNo(businessClient.getClient().getMobile());
                serviceDTO.setEmail(businessClient.getEmail());
                serviceDTO.setOrganisationName(businessClient.getCompanyName());
                serviceDTO.setParentId(parentId);
                serviceDTO.setPayin(payin);
                serviceDTO.setPayout(payout);
                clientEmail = businessClient.getEmail();
                clientMobile = businessClient.getClient().getMobile();
                name = authority.getFirstName()+" "+authority.getLastName();
                System.out.println(serviceDTO);
            } else {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Authority not added yet", HttpStatus.NOT_FOUND, null));
            }
        }

        OkHttpClient okHttpClient = new OkHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(serviceDTO);

        RequestBody requestBody = RequestBody.create(json, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(servicesUrl)
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println(responseBody);
            Map<String, Object> parsedBody = mapper.readValue(responseBody, new TypeReference<>() {
            });
            System.out.println(parsedBody);
            String userId = "";


            if (response.isSuccessful()) {
                // Get statusCode and statusCodeValue from the root
                String statusCode = (String) parsedBody.get("statusCode");
                Integer statusCodeValue = (Integer) parsedBody.get("statusCodeValue");

                if (statusCodeValue == 200) {
                    Map<String, Object> outerBody = (Map<String, Object>) parsedBody.get("body");
                    System.out.println(outerBody);
                    if (outerBody != null) {
                        userId = (String) outerBody.get("clientId");
                        System.out.println("************"+userId);
                        productsInfo.setUserId(userId);
                        productsInfo.setIdStatus(IDStatus.CREATED);
                        productsInfo.setCreatedBy(user);
                        productInfoRepository.save(productsInfo);
                        System.out.println("User ID: " + userId);

                    } else {
                        System.out.println("Body is missing in response.");
                    }
                } else {
                    System.out.println("Status is not CREATED or statusCodeValue is not 201");
                }
                String message = "Dear Client,\n\n"
                        + "Congratulations! Your ID has been successfully created on iPaisaServices.\n\n"
                        + "You can now log in using the following credentials:\n"
                        + "Username: your registered email\n"
                        + "Password: your registered mobile number\n\n"
                        + "We recommend changing your password after your first login for security reasons.\n\n"
                        + "Login here: https://services.ipaisa.co.in\n\n"
                        + "If you have any questions or need assistance, feel free to reach out to our support team.\n\n"
                        + "Thank you for choosing iPaisaServices.\n\n"
                        + "Best regards,\n"
                        + "The Fusion Team.";


                String wpmsg = "\"Hi %s, your iPaisaServices ID is created ✅ Login: https://services.ipaisa.co.in | You can find you login credentials in your registered email\",\n";
                String subject = "Welcome to iPaisaServices – Your Account Has Been Successfully Created";
                whatsappService.constructIdCreatedPayload(name, "https://services.ipaisa.co.in",clientMobile);
                emailService.sendMail(clientEmail, subject, message);
                return ResponseEntity.ok(ResponseUtil.buildResponse("User registered successfully", HttpStatus.OK, Map.of("data", parsedBody)));
            }
        } catch (IOException e) {
            System.out.println(e);
            throw new RuntimeException(e.getMessage());
        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Service registration failed", HttpStatus.OK, null));


    }

    @Override
    public ResponseEntity<?> getInvoice(String mobile){
        Client client=clientRepository.findByMobile(mobile).orElse(null);
        if (client == null){return ResponseEntity.ok(ResponseUtil.buildResponse("client not found", HttpStatus.NOT_FOUND, null));}

        ClientType clientType=client.getClientType();
        if(clientType.equals(ClientType.BUSINESS)){
            List<ClientInvoices> invoices=invoiceRepo.findByBusinessClient(client.getBusinessClient());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice", HttpStatus.OK, Map.of("invoice",invoices)));
        }
        List<ClientInvoices> invoices=invoiceRepo.findByIndividualClient(client.getIndividualClient());
        return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice", HttpStatus.OK, Map.of("invoice",invoices)));
    }



}
