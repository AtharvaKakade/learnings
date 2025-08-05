package com.fusion.ServiceImpls;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.*;
import com.fusion.Entity.*;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.*;
import com.fusion.Services.ClientService;
import com.fusion.Services.SendEmailService;
import com.fusion.Services.UserService;
import com.fusion.Services.WhatsappService;
import com.fusion.enums.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private IndividualClientRepository individualClientRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private DocRepository docRepository;

    @Autowired
    private BusinessClientRepository businessClientRepository;

    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    private AuthorityRepo authorityRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductInfoRepository productInfoRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private InvoiceRepo invoiceRepo;

    @Autowired
    private SendEmailService emailService;

    @Autowired
    private WhatsappService whatsappService;

    @Override
    public ResponseEntity<?> generateInvoice(String mobile, InvoiceDTO dto) throws JsonProcessingException {
        Users user = userRepository.findByMobile(mobile).orElse(null);
        if(user == null) return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        if(!user.getRole().getRole().equals( Role.FINANCE_HEAD)){
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not authorized", HttpStatus.BAD_REQUEST, null));
        }
        String toMail = null;
        String mobileNo = null;
        if (dto.getClientType().equals(ClientType.INDIVIDUAL)) {
            Optional<IndividualClient> checkClient = individualClientRepository.findById(dto.getId());
            if (checkClient.isEmpty()) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
            }

            IndividualClient client = checkClient.get();
            ClientInvoices invoice = new ClientInvoices();
            invoice.setInvoiceAmount(dto.getInvoiceAmount());
            invoice.setInvoiceType(dto.getInvoiceType());
            invoice.setBeneAccountNo(dto.getBeneAccountNo());
            invoice.setIfsc(dto.getIfsc());
            invoice.setIndividualClient(client);
//            String id = dto.getClientType().toString() + LocalDateTime.now();
            String id = "INVOICE#"+ System.currentTimeMillis();
            toMail = client.getEmail();
            mobileNo = client.getClient().getMobile();


            invoice.setInvoiceId(id);
            invoiceRepo.save(invoice);
            String subject = "Invoice Generated – Please Complete Your Payment";

            String message = "Dear Client,\n\n"
                    + "We hope you're doing well.\n\n"
                    + "This is to inform you that your invoice has been successfully generated. All the necessary details are available in the invoice.\n\n"
                    + "Kindly log in to your account and visit the 'Profile' section to view and download your invoice.\n\n"
                    + "We request you to complete the payment at your earliest convenience to avoid any service interruptions.\n\n"
                    + "Login here: https://fusion.ipaisa.co.in/login\n\n"
                    + "If you have any questions or need assistance, feel free to reach out to our support team.\n\n"
                    + "Thank you for choosing Fusion.\n\n"
                    + "Best regards,\n"
                    + "The Fusion Team";
            String wpmsg = "Hi, your invoice has been generated 📄\nPlease log in to your profile to view the details and complete the payment.\n\nLogin: https://fusion.ipaisa.co.in/login\n\n- Fusion Team";


            emailService.sendMail(toMail, subject,message);
            whatsappService.sendInvoiceGeneratedMessage(mobileNo);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice generated", HttpStatus.OK, Map.of("invoiceId", id)));
        } else if (dto.getClientType().equals(ClientType.BUSINESS)) {
            Optional<BusinessClient> checkClient = businessClientRepository.findById(dto.getId());
            if (checkClient.isEmpty()) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
            }
            BusinessClient client = checkClient.get();
            ClientInvoices invoice = new ClientInvoices();
            invoice.setInvoiceAmount(dto.getInvoiceAmount());
            invoice.setInvoiceType(dto.getInvoiceType());
            invoice.setBeneAccountNo(dto.getBeneAccountNo());
            invoice.setIfsc(dto.getIfsc());
            invoice.setBusinessClient(client);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
//            String timestamp = LocalDateTime.now().format(formatter);
//            String id = "INVOICE#" + dto.getClientType().toString().toUpperCase() + "-" +LocalDateTime.now().;

            toMail = client.getEmail();
            mobileNo = client.getClient().getMobile();

            String id = "INVOICE#" + System.currentTimeMillis();


            invoice.setInvoiceId(id);
            invoiceRepo.save(invoice);
            String subject = "Invoice Generated – Please Complete Your Payment";

            String message = "Dear Client,\n\n"
                    + "We hope you're doing well.\n\n"
                    + "This is to inform you that your invoice has been successfully generated. All the necessary details are available in the invoice.\n\n"
                    + "Kindly log in to your account and visit the 'Profile' section to view and download your invoice.\n\n"
                    + "We request you to complete the payment at your earliest convenience to avoid any service interruptions.\n\n"
                    + "Login here: https://fusion.ipaisa.co.in/login\n\n"
                    + "If you have any questions or need assistance, feel free to reach out to our support team.\n\n"
                    + "Thank you for choosing Fusion.\n\n"
                    + "Best regards,\n"
                    + "The Fusion Team";
            String wpmsg = "Hi, your invoice has been generated 📄\nPlease log in to your profile to view the details and complete the payment.\n\nLogin: https://fusion.ipaisa.co.in/login\n\n- Fusion Team";


            emailService.sendMail(toMail,subject,message);
            whatsappService.sendMessage(wpmsg,mobileNo);



            return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice generated", HttpStatus.OK, Map.of("invoiceId", id)));
        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Client Type not found", HttpStatus.NOT_FOUND, null));
    }


    // we can also calll this as submit to legal team...............
    @Transactional
    @Override
    public ResponseEntity<?> addIndividualClient(AddIndividualDTO addIndividualDTO, String mobile, MultipartFile[] files) throws IOException {

        Client baseClient = clientRepository.findByMobile(mobile).orElse(null);
        if (baseClient == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not verified or registered yet, Please verify first", HttpStatus.NOT_FOUND, null));
        }

        if (baseClient.getIndividualClient() != null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client already added try logging in or reset password if unknown", HttpStatus.BAD_REQUEST, null));


        Address address = new Address();
        address.setAddress(addIndividualDTO.getAddress());
        address.setCity(addIndividualDTO.getCity());
        address.setCountry(addIndividualDTO.getCountry());
        address.setDistrict(addIndividualDTO.getDistrict());
        address.setPincode(addIndividualDTO.getPincode());
        address.setState(addIndividualDTO.getState());


        // Create and populate one IndividualClient
        IndividualClient client = new IndividualClient();
        client.setFirstName(addIndividualDTO.getFirstName());
        client.setMiddleName(addIndividualDTO.getMiddleName());
        client.setLastName(addIndividualDTO.getLastName());
        client.setEmail(addIndividualDTO.getEmail());
        client.setDob(addIndividualDTO.getDob());
        client.setAadhar(addIndividualDTO.getAadhar());
        client.setBusinessVolume(addIndividualDTO.getBusinessVolume());
        client.setBusinessTurnover(addIndividualDTO.getBusinessTurnover());
        client.setUtilityBill(addIndividualDTO.getUtilityBill());
        client.setAccountNumber(addIndividualDTO.getAccountNumber());
        client.setIfsc(addIndividualDTO.getIfsc());
        client.setClientStatus(ClientStatus.PENDING_ONBOARDING_TEAM_VERIFICATION);
        client.setPan(addIndividualDTO.getPanNumber());
        client.setAddress(address);
        client.setClient(baseClient);
        client.setBusinessName(addIndividualDTO.getCompanyName());
        IndividualClient savedClient = individualClientRepository.save(client);
        //save indi client in client login credentials parat
        baseClient.setIndividualClient(savedClient);
        clientRepository.save(baseClient);
        Long clientId = savedClient.getId();
        // Process documents
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (filename == null) continue;
            Docs docs = new Docs();
            if (filename.contains("aadhar")) {
                docs.setFileType("Aadhar");
            } else if (filename.contains("passport")) {
                docs.setFileType("Passport");
            } else if (filename.contains("voterid")) {
                docs.setFileType("VoterId");
            } else if (filename.contains("driverlicense")) {
                docs.setFileType("DriverLicense");
            } else if (filename.contains("utilitybill")) {
                docs.setFileType("UtilityBill");
            } else if (filename.contains("bankstatement")) {
                docs.setFileType("Bank Statement");
            } else if (filename.contains("leaseagreement")) {
                docs.setFileType("Lease Agreement");
            } else if (filename.contains("pan")) {
                docs.setFileType("Pan Card");
            } else if (filename.contains("photograph")) {
                docs.setFileType("Photograph");
            } else if (filename.contains("bankdetails")) {
                docs.setFileType("Bank Details");
            } else if (filename.contains("kycform")) {
                docs.setFileType("KYC Form");
            } else if (filename.contains("Signature")){
                docs.setFileType("Signature");
            }

            docs.setFilePath(uploadFile(file, "INDIVIDUAL", clientId));
            docs.setIndividualClient(savedClient); // or docs.setIndividualClient(savedClient); if you have relation
//            docs.setIndividualClient(savedClient); // assuming Docs has this field

            docRepository.save(docs);
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Client added successfully!", HttpStatus.OK, Map.of("Client", savedClient)));
    }

    @Override
    public ResponseEntity<?> reuplodeIndividualDoc(String mobile, MultipartFile file, String filetype) throws IOException {

        Client client = clientRepository.findByMobile(mobile).orElse(null);
        IndividualClient individualClient = individualClientRepository.findById(client.getIndividualClient().getId()).orElse(null);
        System.out.println(individualClient.getId() + "...........................");
        if (individualClient == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Cliient not found", HttpStatus.NOT_FOUND, null));

//        Set<String> Documentlist = new HashSet<>(Arrays.asList(
//                "Passport", "Aadhar", "VoterId", "DriverLicense",
//                "UtilityBill", "Bank Details", "Lease Agreement",
//                "Pan Card", "Photograph", "Bank Statement",
//                "KYC Form", "Signature"
//        ));
//        if(!Documentlist.contains(filetype)){
//            return ResponseEntity.ok(ResponseUtil.buildResponse("Enter correct filetype",HttpStatus.BAD_REQUEST,null));
//        }

        Long clientId = individualClient.getId();
        Optional<Docs> docs = docRepository.findByIndividualClientIdAndFileType(clientId, filetype);
        String newPath = uploadFile(file, "INDIVIDUAL", clientId);

        if (docs.isPresent()) {
            Docs existingDoc = docs.get();
            // Optionally: delete old file from storage here
            existingDoc.setFilePath(newPath);
            existingDoc.setDocumentStatus(DocumentStatus.PENDING); //  reset status
            docRepository.save(existingDoc);
            individualClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
            individualClientRepository.save(individualClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Document re-upload successfully", HttpStatus.OK, null));
        }

        Docs newDoc = new Docs();
        newDoc.setFilePath(newPath);
        newDoc.setFileType(filetype);
        newDoc.setDocumentStatus(DocumentStatus.PENDING); // reset status
        docRepository.save(newDoc);
        individualClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
        individualClientRepository.save(individualClient);
        return ResponseEntity.ok(ResponseUtil.buildResponse("DOC uploaded successfully", HttpStatus.OK, null));
    }


    @Transactional
    @Override
    public ResponseEntity<?> addBusinessClient(AddBusinessDTO addBusinessDTO, String mobile, MultipartFile[] files) throws IOException {

//        Client baseClient = clientRepository.findByMobile(mobile).orElse(null);
//        if (baseClient == null) {
//            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not verified yet, Please verify first", HttpStatus.NOT_FOUND, null));
//        }
//
//        if (baseClient.getBusinessClient() != null) {
//            return ResponseEntity.ok(ResponseUtil.buildResponse("Client already added", HttpStatus.BAD_REQUEST, null));
//        }
//
//        Address address = new Address();
//        address.setAddress(addBusinessDTO.getAddress());
//        address.setCity(addBusinessDTO.getCity());
//        address.setCountry(addBusinessDTO.getCountry());
//        address.setDistrict(addBusinessDTO.getDistrict());
//        address.setPincode(addBusinessDTO.getPincode());
//        address.setState(addBusinessDTO.getState());
//
//        BusinessClient client1 = new BusinessClient();
//        client1.setCompanyName(addBusinessDTO.getCompanyName());
//        client1.setEmail(addBusinessDTO.getEmail());
//        client1.setDesignation(addBusinessDTO.getDesignation());
//        client1.setAadhar(addBusinessDTO.getAadhar());
//        client1.setAddress(address);
//        client1.setAgreementNum(addBusinessDTO.getAgreementNum());
//        client1.setIncorporationNumber(addBusinessDTO.getIncorporationNumber());
//        client1.setLicenceNumber(addBusinessDTO.getLicenceNumber());
//        client1.setCompanyNumber(addBusinessDTO.getCompanyNumber());
//        client1.setUtilitybills(addBusinessDTO.getUtilitybills());
//        client1.setTrcNumber(addBusinessDTO.getTrcNumber());
//        client1.setAccountNumber(addBusinessDTO.getAccountNumber());
//        client1.setIfsc(addBusinessDTO.getIfsc());
//        client1.setPan(addBusinessDTO.getPan());
//        client1.setDeclaration(addBusinessDTO.getDeclaration());
//        client1.setBusinessVolume(addBusinessDTO.getBusinessVolume());
//        client1.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
//        client1.setClient(baseClient);
//
//        BusinessClient savedClient = businessClientRepository.save(client1);
//        Long clientId = savedClient.getId();
//        Map<String, Boolean> documentChecklist = validateBusinessDocuments(files);
//        if (!isAllRequiredDocumentsPresent(documentChecklist)) {
//            return ResponseEntity.ok(
//                    ResponseUtil.buildResponse("Missing required documents", HttpStatus.BAD_REQUEST, Map.of("details", documentChecklist))
//            );
//        }

        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (filename == null) continue;

            Docs docs = new Docs();

            if (filename.contains("licencefile")) {
                docs.setFileType("licencefile");
            } else if (filename.contains("signature")) {
                docs.setFileType("signature");
            } else if (filename.contains("agreementfile")) {
                docs.setFileType("agreementfile");
            } else if (filename.contains("pancard")) {
                docs.setFileType("pancard");
            } else if (filename.contains("trcfile")) {
                docs.setFileType("trcfile");
            } else if (filename.contains("leaseagreement")) {
                docs.setFileType("leaseagreement");
            } else if (filename.contains("bankfile")) {
                docs.setFileType("bankfile");
            } else if (filename.contains("utilitybill")) {
                docs.setFileType("utilitybill");
            } else if (filename.contains("driverlicense")) {
                docs.setFileType("driverlicense");
            } else if (filename.contains("voterid")) {
                docs.setFileType("voterid");
            } else if (filename.contains("aadhar")) {
                docs.setFileType("aadhar");
            } else if (filename.contains("passport")) {
                docs.setFileType("passport");
            } else if (filename.contains("company")) {
                docs.setFileType("company");
            } else {
                docs.setFileType("incorporationfile");
            }

//            docs.setFilePath(uploadFile(file, "BUSINESS", clientId));
//            docs.setBusinessClient(savedClient); // or docs.setIndividualClient(savedClient); if you have relation
//            docs.setIndividualClient(savedClient); // assuming Docs has this field

            docRepository.save(docs);
        }


        return ResponseEntity.ok(ResponseUtil.buildResponse("Client added successfully!", HttpStatus.OK, Map.of("Client", null)));
    }

    @Override
    public ResponseEntity<?> reuplodeBusinessDoc(String mobile, MultipartFile file, String filetype) throws IOException {

        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);
//        System.out.println(businessClient.getId()+"...........................");
        if (businessClient == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Cliient not found", HttpStatus.NOT_FOUND, null));

//        Set<String> Documentlist = new HashSet<>(Arrays.asList(
//                "passport", "aadhar", "voterid", "driverlicense",
//                "utilitybill", "bankfile", "leaseagreement",
//                "pancard", "Photograph", "company","licencefile",
//                "KYC Form", "signature","agreementfile","trcfile","incorporationfile"
//        ));
//        if(!Documentlist.contains(filetype)){
//            return ResponseEntity.ok(ResponseUtil.buildResponse("Enter correct filetype",HttpStatus.BAD_REQUEST,null));
//        }

        Long clientId = businessClient.getId();
        Optional<Docs> docs = docRepository.findByBusinessClientIdAndFileType(clientId, filetype);
        String newPath = uploadDocumentFile(file, clientId);

        if (docs.isPresent()) {
            Docs existingDoc = docs.get();
            // Optionally: delete old file from storage here
            existingDoc.setFilePath(newPath);
            existingDoc.setDocumentStatus(DocumentStatus.PENDING); //  reset status
            docRepository.save(existingDoc);
            businessClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
            businessClientRepository.save(businessClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Document reuplode successfully", HttpStatus.OK, null));
        }

        Docs newDoc = new Docs();
        newDoc.setFilePath(newPath);
        newDoc.setFileType(filetype);
        newDoc.setDocumentStatus(DocumentStatus.PENDING); // reset status
        docRepository.save(newDoc);
        businessClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
        businessClientRepository.save(businessClient);

        return ResponseEntity.ok(ResponseUtil.buildResponse("Upload successfully", HttpStatus.OK, null));
    }

    protected String uploadFile(MultipartFile file, String clientType, Long clientId) throws IOException {


        String individualUploadDir = "uploads/individual/" + clientId + "/";
        String businessUploadDir = "uploads/business/" + clientId + "/";

        // Create filename with timestamp to avoid clashes
        String fileName = file.getOriginalFilename();

        Path filePath;

        if (clientType.equalsIgnoreCase("INDIVIDUAL")) {
            System.out.println(("in individual"));
            File directory = new File(individualUploadDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            filePath = Paths.get(individualUploadDir);  // ✅ CORRECTED
            System.out.println(filePath);
            Files.createDirectories(filePath);
            Path destination = filePath.resolve(fileName);
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
//            Files.write(filePath, file.getBytes());
            System.out.println(destination);
            return "/" + individualUploadDir + fileName;
        } else {
            System.out.println(("in business"));
//            File directory = new File(businessUploadDir);
//            if (!directory.exists()) {
//                directory.mkdirs();
//            }
            filePath = Paths.get(businessUploadDir);  // ✅ CORRECTED
            System.out.println(filePath);
            Files.createDirectories(filePath);
            Path destination = filePath.resolve(fileName);
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
//            Files.write(filePath, file.getBytes());
            System.out.println(destination);
            return "/" + businessUploadDir + fileName;
        }
    }


    public String uploadDocumentFile(MultipartFile file, Long clientId) throws IOException {

        String baseDir = "uploads/";

        String uploadDir = baseDir + "business" + "/" + clientId + "/";
        Path directoryPath = Paths.get(uploadDir);
        Files.createDirectories(directoryPath);

        String originalFilename = file.getOriginalFilename();

        Path destination = directoryPath.resolve(originalFilename);

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        return "/" + uploadDir + originalFilename;
    }

    @Override
    public ResponseEntity<?> getDocumentsByClient(String mobile) {

//        IndividualClient client = individualClientRepository.findByPhone()
        return null;
    }

    private Map<String, Boolean> validateDocuments(MultipartFile[] files) {
        // Define all required document types (case insensitive)
        Set<String> requiredDocuments = new HashSet<>(Arrays.asList(
                "passport", "aadhar", "voterid", "driverlicense",
                "utilitybill", "bankstatement", "leaseagreement",
                "pancard", "photograph", "bankdetails",
                "kycform", "signature"
        ));

        // Create a checklist with all required documents initially false
        Map<String, Boolean> documentChecklist = new LinkedHashMap<>();
        requiredDocuments.forEach(doc -> documentChecklist.put(doc, false));

        // Check each uploaded file against our requirements
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename().toLowerCase();

            if (filename.contains("passport")) {
                documentChecklist.put("passport", true);
            } else if (filename.contains("aadhar")) {
                documentChecklist.put("aadhar", true);
            } else if (filename.contains("voter") || filename.contains("voterid")) {
                documentChecklist.put("voterid", true);
            } else if (filename.contains("driver") || filename.contains("license")) {
                documentChecklist.put("driverlicense", true);
            } else if (filename.contains("utility") || filename.contains("electricity") || filename.contains("water")) {
                documentChecklist.put("utilitybill", true);
            } else if (filename.contains("bank") && filename.contains("statement")) {
                documentChecklist.put("bankstatement", true);
            } else if (filename.contains("lease") || filename.contains("rent")) {
                documentChecklist.put("leaseagreement", true);
            } else if (filename.contains("pan") || filename.contains("pancard")) {
                documentChecklist.put("pancard", true);
            } else if (filename.contains("photo") || filename.contains("photograph")) {
                documentChecklist.put("photograph", true);
            } else if (filename.contains("bank") && (filename.contains("detail") || filename.contains("cheque"))) {
                documentChecklist.put("bankdetails", true);
            } else if (filename.contains("kyc") || filename.contains("form")) {
                documentChecklist.put("kycform", true);
            } else if (filename.contains("signature")) {
                documentChecklist.put("signature", true);
            }
        }

        return documentChecklist;
    }

    private Map<String, Boolean> validateBusinessDocuments(MultipartFile[] files) {
        // Define all required document types (case insensitive)
        Set<String> requiredDocuments = new HashSet<>(Arrays.asList(
                "licencefile", "bankfile", "companyfile", "incorporationfile",
                "passport", "aadhar", "voterid", "driverlicense",
                "utilitybill", "leaseagreement",
                "trcfile", "pancard", "agreementfile", "signature"
        ));

        // Create a checklist with all required documents initially false
        Map<String, Boolean> documentChecklist = new LinkedHashMap<>();
        requiredDocuments.forEach(doc -> documentChecklist.put(doc, false));

        // Check each uploaded file against our requirements
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename().toLowerCase();

            if (filename.contains("licencefile")) {
                documentChecklist.put("licencefile", true);
            } else if (filename.contains("companyfile") || filename.contains("company")) {
                documentChecklist.put("companyfile", true);
            } else if (filename.contains("incorporationfile") || filename.contains("incorporation")) {
                documentChecklist.put("incorporationfile", true);
            } else if (filename.contains("passport") || filename.contains("passportfile") || filename.contains("water")) {
                documentChecklist.put("passport", true);
            } else if (filename.contains("aadhar")) {
                documentChecklist.put("aadhar", true);
            } else if (filename.contains("voterid") || filename.contains("voter")) {
                documentChecklist.put("voterid", true);
            } else if (filename.contains("pan") || filename.contains("pancard")) {
                documentChecklist.put("pancard", true);
            } else if (filename.contains("driverlicense")) {
                documentChecklist.put("driverlicense", true);
            } else if (filename.contains("bankfile") || (filename.contains("detail") || filename.contains("cheque"))) {
                documentChecklist.put("bankfile", true);
            } else if (filename.contains("utilitybill")) {
                documentChecklist.put("utilitybill", true);
            } else if (filename.contains("signature")) {
                documentChecklist.put("signature", true);
            } else if (filename.contains("agreementfile")) {
                documentChecklist.put("agreementfile", true);
            } else if (filename.contains("trcfile")) {
                documentChecklist.put("trcfile", true);
            } else if (filename.contains("leaseagreement")) {
                documentChecklist.put("leaseagreement", true);
            }
        }

        return documentChecklist;
    }


    private boolean isAllRequiredDocumentsPresent(Map<String, Boolean> documentChecklist) {
        return documentChecklist.values().stream().allMatch(present -> present);
    }


    // now into legal department vala phase


    @Override
    public ResponseEntity<?> getPendingApplications(int pageNo, int pageSize, Role role, ClientType clientType, ClientStatus clientStatus, String mobile) {


        Users user = userRepository.findByMobile(mobile).orElse(null);
        if (user == null) ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        Map<String, Object> productResponse = new HashMap<>();
        if (clientType == null){
            if (role == Role.ID_MEMBER) {
                PageRequest request = PageRequest.of(pageNo, pageSize);
//                Map<String, Object> productResponse = new HashMap<>();
                Page<ProductsInfo> productsInfos = productInfoRepository.findByAssignedTo(user, request);
                if (productsInfos == null)
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Application requests not assigned yet", HttpStatus.OK, null));
                productResponse.put("TotalElements", productsInfos.getTotalElements());
                productResponse.put("list", productsInfos.getContent());
                productResponse.put("hasNext", productsInfos.hasNext());
                return ResponseEntity.ok(ResponseUtil.buildResponse("Application request", HttpStatus.OK, productResponse));
            }

        }
        if (clientType == ClientType.INDIVIDUAL) {
            IndividualClientFilterRequest filterRequest = new IndividualClientFilterRequest();
//            filterRequest.setClientStatus(clientStatus);
            PageRequest request = PageRequest.of(pageNo, pageSize);
            Page<IndividualClient> individualClientPage = null;
            Map<String, Object> response = new HashMap<>();
            if (role == Role.LEGAL_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            } else if (role == Role.FINANCE_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            } else if (role == Role.FINANCE_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                filterRequest.setAssignedTo(user.getId());
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            } else if (role == Role.LEGAL_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
                filterRequest.setAssignedTo(user.getId());
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            } else if (role == Role.ID_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_ID_CREATION);
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            }  else if (role == Role.ONBOARDING_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_ONBOARDING_TEAM_VERIFICATION);
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                individualClientPage = individualClientRepository.findAll(allClients, request);
            } else if (role == Role.ADMIN) {
                Specification<IndividualClient> allClients = IndividualClientSpecification.getClients(filterRequest);
                filterRequest.setClientStatus(clientStatus);
                individualClientPage = individualClientRepository.findAll(allClients, request);

            }
            response.put("TotalElements", individualClientPage.getTotalElements());
            response.put("individualList", individualClientPage.getContent());
            response.put("hasNext", individualClientPage.hasNext());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Individual clients list:", HttpStatus.OK, response));
        } else if (clientType == ClientType.BUSINESS) {
            BusinessClientFilterRequest filterRequest = new BusinessClientFilterRequest();
            PageRequest request = PageRequest.of(pageNo, pageSize);
            Page<BusinessClient> businessClientPage = null;
            Map<String, Object> response = new HashMap<>();
            if (role == Role.LEGAL_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
                Specification<BusinessClient> allClient = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClient, request);
            } else if (role == Role.LEGAL_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
                filterRequest.setAssignedTo(user.getId()); // nntr to be added
                Specification<BusinessClient> allClients = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClients, request);

            } else if (role == Role.FINANCE_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                Specification<BusinessClient> allClients = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClients, request);
            } else if (role == Role.FINANCE_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                filterRequest.setAssignedTo(user.getId());
                Specification<BusinessClient> allClients = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClients, request);
            } else if (role == Role.ID_HEAD) {
                filterRequest.setClientStatus(ClientStatus.PENDING_ID_CREATION);
                Specification<BusinessClient> allClients = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClients, request);
            } else if (role == Role.ONBOARDING_MEMBER) {
                filterRequest.setClientStatus(ClientStatus.PENDING_ONBOARDING_TEAM_VERIFICATION);
                Specification<BusinessClient> allClients = BusinessClientSpecification.getClients(filterRequest);
                businessClientPage = businessClientRepository.findAll(allClients, request);
            } else if (role == Role.ADMIN) {
                Specification<BusinessClient> Clients = BusinessClientSpecification.getClients(filterRequest);
                filterRequest.setClientStatus(clientStatus);
                businessClientPage = businessClientRepository.findAll(Clients, request);

            }
            response.put("Total-elements", businessClientPage.getTotalElements());
            response.put("Businesslist", businessClientPage.getContent());
            response.put("has-Next", businessClientPage.hasNext());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Business clients list:", HttpStatus.OK, response));
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("List", HttpStatus.NOT_FOUND, null));
    }

    @Override
    public ResponseEntity<?> addPaymentDetails(String invoiceId, AddPaymentDTO dto, MultipartFile file) throws IOException {
        Optional<ClientInvoices> checkInvoice = invoiceRepo.findById(invoiceId);
        if (checkInvoice.isEmpty()) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice Not Found", HttpStatus.NOT_FOUND, null));
        }
        ClientInvoices invoice = checkInvoice.get();
        PaymentDetails paymentDetails1 = paymentDetailsRepository.findByInvoice(invoice);

        if (paymentDetails1 == null) {
            PaymentDetails paymentDetails = new PaymentDetails();
            paymentDetails.setAccountNumber(dto.getAccountNumber());
            if (invoice.getIndividualClient() != null) {
                paymentDetails.setName(invoice.getIndividualClient().getFirstName() + " " + invoice.getIndividualClient().getLastName());
                paymentDetails.setFilePath(uploadFile(file, "INDIVIDUAL", invoice.getIndividualClient().getId()));
                invoice.getIndividualClient().setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                invoice.getIndividualClient().setPaymentDone(true);
                individualClientRepository.save(invoice.getIndividualClient());
            }
            if (invoice.getBusinessClient() != null) {
                paymentDetails.setFilePath(uploadFile(file, "BUSINESS", invoice.getBusinessClient().getId()));
                paymentDetails.setName(invoice.getBusinessClient().getCompanyName() + " " + invoice.getBusinessClient().getCompanyName());
                invoice.getBusinessClient().setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
                invoice.getBusinessClient().setPaymentDone(true);
                businessClientRepository.save(invoice.getBusinessClient());
            }
            paymentDetails.setBankName(dto.getBankName());
            paymentDetails.setUtrNumber(dto.getUtrNumber());
            paymentDetails.setIfscCode(dto.getIfscCode());
            paymentDetails.setInvoice(invoice);

            System.out.println("Before Storing " + paymentDetails);
            paymentDetailsRepository.save(paymentDetails);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Payment Details added successfully", HttpStatus.OK, Map.of("paymentdetails", paymentDetails)));
        }
        paymentDetails1.setAccountNumber(dto.getAccountNumber());
        if (invoice.getIndividualClient() != null) {
            paymentDetails1.setName(invoice.getIndividualClient().getFirstName() + " " + invoice.getIndividualClient().getLastName());
            paymentDetails1.setFilePath(uploadFile(file, "INDIVIDUAL", invoice.getIndividualClient().getId()));
            paymentDetails1.setPaymentStatus(PaymentStatus.IN_PROGRESS);
            invoice.getIndividualClient().setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
            invoice.getIndividualClient().setPaymentDone(true);
            individualClientRepository.save(invoice.getIndividualClient());
        }
        if (invoice.getBusinessClient() != null) {
            paymentDetails1.setFilePath(uploadFile(file, "BUSINESS", invoice.getBusinessClient().getId()));
            paymentDetails1.setName(invoice.getBusinessClient().getCompanyName() + " " + invoice.getBusinessClient().getCompanyName());
            paymentDetails1.setPaymentStatus(PaymentStatus.IN_PROGRESS);
            invoice.getBusinessClient().setClientStatus(ClientStatus.PENDING_FINANCE_VERIFICATION);
            invoice.getBusinessClient().setPaymentDone(true);
            businessClientRepository.save(invoice.getBusinessClient());
        }
        paymentDetails1.setBankName(dto.getBankName());
        paymentDetails1.setUtrNumber(dto.getUtrNumber());
        paymentDetails1.setIfscCode(dto.getIfscCode());
        paymentDetails1.setInvoice(invoice);

        System.out.println("Before Storing " + paymentDetails1);
        paymentDetailsRepository.save(paymentDetails1);
        return ResponseEntity.ok(ResponseUtil.buildResponse("Payment Details updated successfully", HttpStatus.OK, Map.of("paymentdetails", paymentDetails1)));
    }

    @Override
    public ResponseEntity<?> getParticularClient(String mobile) {
        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
        }

        if (client.getIndividualClient() != null) {
            IndividualClient individualClient = individualClientRepository.findById(client.getIndividualClient().getId()).orElse(null);
            if (individualClient != null) {
                List<Docs> docsList = docRepository.findByIndividualClientId(individualClient.getId());
                if (docsList.isEmpty()) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Document not uploaded yet please upload", HttpStatus.OK, Map.of("details", individualClient)));
                } else {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Client details and documents:", HttpStatus.OK,
                            Map.of("details", individualClient, "documents", docsList)));
                }
            }
        }

        if (client.getBusinessClient() != null) {
            BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);
            if (businessClient != null) {
                List<Docs> docsList = docRepository.findByBusinessClientId(businessClient.getId());
                if (docsList.isEmpty()) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Document not uploaded yet please upload", HttpStatus.OK, Map.of("details", businessClient)));
                } else {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Client details and documents:", HttpStatus.OK,
                            Map.of("details", businessClient, "documents", docsList)));
                }
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Client type is unknown or not assigned", HttpStatus.NOT_FOUND, null));
    }


    @Override
    public ResponseEntity<?> getParticularClientToUser(String userMobile, String clientMobile) {
        Users user = userRepository.findByMobile(userMobile).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("User not found", HttpStatus.NOT_FOUND, null));
        }

        Client client = clientRepository.findByMobile(clientMobile).orElse(null);
        if (client == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
        }

        Long clientId = client.getId();
        ClientType clientType = client.getClientType();

        Role role = user.getRole().getRole();
        if (role.equals(Role.FINANCE_HEAD) || role.equals(Role.FINANCE_MEMBER)) {
            if (clientType.equals(ClientType.BUSINESS)) {
                BusinessClient businessClient = businessClientRepository.findByLoginCredentialId(clientId).orElse(null);
                if (businessClient == null) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
                }
                List<ClientInvoices> invoices = invoiceRepo.findByBusinessClient(businessClient);
                List<PaymentDetails> paymentDetailsList = new ArrayList<>();
                for (ClientInvoices invoice : invoices) {
                    PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                    if (paymentDetails != null) {
                        paymentDetailsList.add(paymentDetails);
                    }
                }
//                PaymentDetails paymentDetailsList = paymentDetailsRepository.findByClientTypeAndClientId(ClientType.BUSINESS, businessClient.getId());

                return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", businessClient, "documents", paymentDetailsList)));
            }
            IndividualClient individualClient = individualClientRepository.findByLoginCredentialId(clientId).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));
            }
            List<ClientInvoices> invoices = invoiceRepo.findByIndividualClient(individualClient);
            List<PaymentDetails> paymentDetailsList = new ArrayList<>();
            for (ClientInvoices invoice : invoices) {
                PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                if (paymentDetails != null) {
                    paymentDetailsList.add(paymentDetails);
                }
            }
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", individualClient, "documents", paymentDetailsList)));
        } else if (role.equals(Role.LEGAL_HEAD) || role.equals(Role.LEGAL_MEMBER) || role.equals(Role.ONBOARDING_HEAD) || role.equals(Role.ONBOARDING_MEMBER)) {
            if (clientType.equals(ClientType.BUSINESS)) {
                BusinessClient businessClient = businessClientRepository.findByLoginCredentialId(clientId).orElse(null);
                if (businessClient == null) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
                }
                List<Docs> docsList = docRepository.findByBusinessClientId(businessClient.getId());
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", businessClient, "documents", docsList)));
            }
            IndividualClient individualClient = individualClientRepository.findByLoginCredentialId(clientId).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));
            }
            List<Docs> docsList = docRepository.findByIndividualClientId(individualClient.getId());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", individualClient, "documents", docsList)));
        } else if (role.equals(Role.ID_HEAD) || role.equals(Role.ID_MEMBER)) {
            if (clientType.equals(ClientType.BUSINESS)) {
                BusinessClient businessClient = businessClientRepository.findByLoginCredentialId(clientId).orElse(null);
                if (businessClient == null) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
                }
                List<ProductsInfo> productsInfos = productInfoRepository.findByBusinessClientId(businessClient.getId());
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", businessClient, "documents", productsInfos)));
            }
            IndividualClient individualClient = individualClientRepository.findByLoginCredentialId(clientId).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));
            }
            List<ProductsInfo> productsInfos = productInfoRepository.findByIndividualClientId(individualClient.getId());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", individualClient, "documents", productsInfos)));
        } else if (role.equals(Role.ADMIN)) {
            if (clientType.equals(ClientType.BUSINESS)) {
                BusinessClient businessClient = businessClientRepository.findByLoginCredentialId(clientId).orElse(null);
                if (businessClient == null) {
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Business Client not found", HttpStatus.NOT_FOUND, null));
                }
                List<Docs> docsList = docRepository.findByBusinessClientId(businessClient.getId());
                List<ClientInvoices> invoices = invoiceRepo.findByBusinessClient(businessClient);
                List<PaymentDetails> paymentDetailsList = new ArrayList<>();
                for (ClientInvoices invoice : invoices) {
                    PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                    if (paymentDetails != null) {
                        paymentDetailsList.add(paymentDetails);
                    }
                }
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", businessClient, "documents", docsList, "PaymentDetails", paymentDetailsList)));
            }
            IndividualClient individualClient = individualClientRepository.findByLoginCredentialId(clientId).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client not found", HttpStatus.NOT_FOUND, null));
            }
            List<Docs> docsList = docRepository.findByIndividualClientId(individualClient.getId());
            List<ClientInvoices> invoices = invoiceRepo.findByIndividualClient(individualClient);
            List<PaymentDetails> paymentDetailsList = new ArrayList<>();
            for (ClientInvoices invoice : invoices) {
                PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                if (paymentDetails != null) {
                    paymentDetailsList.add(paymentDetails);
                }
            }            return ResponseEntity.ok(ResponseUtil.buildResponse("Client", HttpStatus.OK, Map.of("details", individualClient, "documents", docsList, "PaymentDetails", paymentDetailsList)));
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Wrong clienttype", HttpStatus.NOT_FOUND, null));

    }


    @Override
    public ResponseEntity<?> getdocumentStatus(String mobile) {

        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not present", HttpStatus.NOT_FOUND, null));
        }

        ClientType clientType = client.getClientType();
//        IndividualClient individualClient=individualClientRepository.findById(client.getIndividualClient().getId()).orElse(null);
//        BusinessClient businessClient=businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

//        Map<String,String> docStatus=new HashMap<>();
        if (clientType.equals(ClientType.INDIVIDUAL)) {
            Long clientId = client.getIndividualClient().getId();
            IndividualClient individualClient=individualClientRepository.findById(clientId).orElse(null);
            if(individualClient ==null)return  ResponseEntity.ok(ResponseUtil.buildResponse("Individual client not present",HttpStatus.NOT_FOUND,null));
            List<Docs> docs = docRepository.findByIndividualClientId(clientId);
            List<ClientInvoices> invoices = invoiceRepo.findByIndividualClient(individualClient);
            List<PaymentDetails> paymentDetailsList = new ArrayList<>();
            for (ClientInvoices invoice : invoices) {
                PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                if (paymentDetails != null) {
                    paymentDetailsList.add(paymentDetails);
                }
            }
            return ResponseEntity.ok(ResponseUtil.buildResponse("Documents", HttpStatus.OK, Map.of("doc", docs, "paymentdetails", paymentDetailsList)));
        } else if (clientType.equals(ClientType.BUSINESS)) {
            Long bClientId = client.getBusinessClient().getId();
            BusinessClient businessClient=businessClientRepository.findById(bClientId).orElse(null);
            if(businessClient ==null)return  ResponseEntity.ok(ResponseUtil.buildResponse("Business client not present",HttpStatus.NOT_FOUND,null));
            List<Docs> docs = docRepository.findByBusinessClientId(bClientId);
            List<ClientInvoices> invoices = invoiceRepo.findByBusinessClient(businessClient);
            List<PaymentDetails> paymentDetailsList = new ArrayList<>();
            for (ClientInvoices invoice : invoices) {
                PaymentDetails paymentDetails = paymentDetailsRepository.findByInvoice(invoice);
                if (paymentDetails != null) {
                    paymentDetailsList.add(paymentDetails);
                }
            }
            return ResponseEntity.ok(ResponseUtil.buildResponse("Documents", HttpStatus.OK, Map.of("doc", docs, "paymentdetails", paymentDetailsList)));
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("NO Document found for given Mobile number", HttpStatus.NOT_FOUND, null));

    }

    @Override
    public ResponseEntity<?> getIndividualClientsListByStatus(int pageNo, int pageSize, ClientStatus clientStatus) {
        Page<IndividualClient> individualClientList;
        PageRequest request = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        if (clientStatus == null) {
//            individualClientList = individualClientRepository.findAll(request);
            Page<IndividualClient> clientPage = individualClientRepository.findAll(request);
            Map<String, Object> response = new HashMap<>();
            response.put("List", clientPage.getContent());
            response.put("totalElements", clientPage.getTotalElements());
            response.put("hasNext", clientPage.getContent());
            return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client List", HttpStatus.OK, response));
        }
        Page<IndividualClient> clientPage = individualClientRepository.findByClientStatus(clientStatus, request);
        Map<String, Object> response = new HashMap<>();
        response.put("List", clientPage.getContent());
        response.put("totalElements", clientPage.getTotalElements());
        response.put("hasNext", clientPage.getContent());
        return ResponseEntity.ok(ResponseUtil.buildResponse("Individual Client List", HttpStatus.OK, response));

    }

    @Override
    public ResponseEntity<?> uploadDocument(
            String mobile,
            DocNumbersDTO numbersDTO,
            CompanyTypes companyTypes,
            MultipartFile moaFile,
            MultipartFile aoaFile,
            MultipartFile gstCertificate,
            MultipartFile officeAddressProof,
            MultipartFile boardResolution,
            MultipartFile bankAccountDetails,
            MultipartFile businessModelDoc,
            MultipartFile incorporationCertificate,
            MultipartFile cin,
            MultipartFile panFile,
            MultipartFile trustCertificate,
            MultipartFile fcraCertificate,
            MultipartFile registrationCertificate,
            MultipartFile bylaws,
            MultipartFile jointVenture,
            MultipartFile proprietorPan,
            MultipartFile proprietorIdProof,
            MultipartFile businessAddressProof,
            MultipartFile bankAccountProof,
            MultipartFile shopCertificate,
            MultipartFile udyamCertificate,
            MultipartFile msmeCertificate,
            MultipartFile websiteOrAppDetails,
            MultipartFile partnershipDeed,
            MultipartFile firmPanCard,
            MultipartFile firmAddressProof,
            MultipartFile llpAgreement,
            MultipartFile llpPanCard,
            MultipartFile registeredOfficeAddressProof
    ) throws IOException {


        Client baseClient = clientRepository.findByMobile(mobile).orElse(null);
        if (baseClient == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not verified yet, Please verify first", HttpStatus.NOT_FOUND, null));
        }

        if (baseClient.getBusinessClient() != null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client already added", HttpStatus.BAD_REQUEST, null));
        }

        Address address = new Address();
        address.setAddress(numbersDTO.getAddress());
        address.setCity(numbersDTO.getCity());
        address.setCountry(numbersDTO.getCountry());
        address.setDistrict(numbersDTO.getDistrict());
        address.setPincode(numbersDTO.getPincode());
        address.setState(numbersDTO.getState());

        BusinessClient client1 = new BusinessClient();
        client1.setCompanyName(numbersDTO.getCompanyName());
        client1.setEmail(numbersDTO.getEmail());
        client1.setAddress(address);
        client1.setAccountNumber(numbersDTO.getAccountNumber());
        client1.setIfsc(numbersDTO.getIfsc());
        client1.setBusinessVolume(numbersDTO.getBusinessVolume());
        client1.setBusinessTurnover(numbersDTO.getBusinessTurnover());
        client1.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
        client1.setClient(baseClient);
        BusinessClient savedClient = businessClientRepository.save(client1);
        baseClient.setBusinessClient(savedClient);
        clientRepository.save(baseClient);
        if (companyTypes == CompanyTypes.PRIVATE_LIMITED || companyTypes == CompanyTypes.PUBLIC_LIMITED) {
            return uploadPrivateLtdDocument(client1,
                    numbersDTO,
                    moaFile,
                    aoaFile,
                    gstCertificate,
                    officeAddressProof,
                    boardResolution,
                    bankAccountDetails,
                    businessModelDoc,
                    incorporationCertificate,
                    cin,
                    panFile);
        } else if (companyTypes == CompanyTypes.NON_PROFIT_ORGANIZATION) {
            return uploadNonProfitDocument(client1,
                    numbersDTO,
                    moaFile,
                    aoaFile,
                    trustCertificate,
                    officeAddressProof,
                    boardResolution,
                    bankAccountDetails,
                    businessModelDoc,
                    incorporationCertificate,
                    panFile,
                    registrationCertificate,
                    fcraCertificate);
        } else if (companyTypes == CompanyTypes.JOINT_VENTURE) {
            return jointVentureDocument(client1,
                    numbersDTO,
                    jointVenture,
                    gstCertificate,
                    officeAddressProof,
                    boardResolution,
                    bankAccountDetails,
                    businessModelDoc,
                    incorporationCertificate,
                    panFile);
        } else if (companyTypes == CompanyTypes.COOPERATIVE_SOCIETY) {
            return cooperativeSocietyDocument(client1,
                    numbersDTO,
                    registrationCertificate,
                    bylaws,
                    gstCertificate,
                    officeAddressProof,
                    boardResolution,
                    bankAccountDetails,
                    businessModelDoc,
                    panFile);
        } else if (companyTypes == CompanyTypes.ONE_PERSON_COMPANY) {
            return uploadOnePersonCompanyDocument(
                    client1,
                    numbersDTO,
                    incorporationCertificate,
                    panFile,
                    moaFile,
                    aoaFile,
                    officeAddressProof,
                    gstCertificate,
                    bankAccountDetails,
                    boardResolution,
                    businessModelDoc
            );
        } else if (companyTypes == CompanyTypes.SOLE_PROPRIETORSHIP) {
            return uploadProprietorDocuments(client1,
                    numbersDTO,
                    proprietorPan,
                    proprietorIdProof,
                    businessAddressProof,
                    bankAccountProof,
                    gstCertificate,
                    udyamCertificate,
                    msmeCertificate,
                    websiteOrAppDetails,
                    businessModelDoc,
                    shopCertificate);
        } else if (companyTypes == CompanyTypes.PARTNERSHIP_FIRM) {
            return uploadPartnershipDocuments(
                    client1,
                    numbersDTO,
                    partnershipDeed,
                    firmPanCard,
                    firmAddressProof,
                    registrationCertificate,
                    gstCertificate,
                    bankAccountProof,
                    businessModelDoc
            );
        } else if (companyTypes == CompanyTypes.LIMITED_LIABILITY_PARTNERSHIP) {
            return uploadLLPDocuments(
                    client1,
                    numbersDTO,
                    incorporationCertificate,
                    llpAgreement,
                    llpPanCard,
                    registeredOfficeAddressProof,
                    gstCertificate,
                    bankAccountProof,
                    businessModelDoc
            );
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Company type not-present", HttpStatus.NOT_FOUND, null));
    }


    public ResponseEntity<?> uploadOnePersonCompanyDocument(BusinessClient client1,
                                                            DocNumbersDTO numbersDTO,
                                                            MultipartFile incorporationCertificate,
                                                            MultipartFile panFile,
                                                            MultipartFile moaFile,
                                                            MultipartFile aoaFile,
                                                            MultipartFile officeAddressProof,
                                                            MultipartFile gstCertificate,
                                                            MultipartFile bankAccountDetails,
                                                            MultipartFile boardResolution,
                                                            MultipartFile businessModelDoc) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) {
//            System.out.println("nott founddddddddddddddddddddddddddddddddddddd");
//            return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not foundddddddddddddddddddddddd", HttpStatus.NOT_FOUND, null));
//        }
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);


        Long clientId = client1.getId();
        String clientType = "BUSINESS";

        Map<String, MultipartFile> fileMap = new LinkedHashMap<>();
        fileMap.put("incorporationCertificate", incorporationCertificate); // 1
        fileMap.put("pan", panFile); // 2
        fileMap.put("moa", moaFile); // 3
        fileMap.put("aoa", aoaFile); // 4
        fileMap.put("officeAddressProof", officeAddressProof); // 5
        fileMap.put("gstCertificate", gstCertificate); // 8
        fileMap.put("bankAccountDetails", bankAccountDetails); // 9
        fileMap.put("boardResolution", boardResolution); // 10
        fileMap.put("businessModel", businessModelDoc); // 12


        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            System.out.println(file);
            if (file != null) {

                String path = uploadDocumentFile(file, clientId);
                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());
                if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("pan")) {
                    doc.setDocumentNumber(numbersDTO.getPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("moa")) {
                    doc.setDocumentNumber(numbersDTO.getMoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("aoa")) {
                    doc.setDocumentNumber(numbersDTO.getAoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("officeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getOfficeAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountDetails")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("boardResolution")) {
                    doc.setDocumentNumber(numbersDTO.getBoardResolutionNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                }

                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);

            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> uploadProprietorDocuments(BusinessClient client1,
                                                       DocNumbersDTO numbersDTO,
                                                       MultipartFile proprietorPan,
                                                       MultipartFile proprietorIdProof,
                                                       MultipartFile businessAddressProof,
                                                       MultipartFile bankAccountProof,
                                                       MultipartFile gstCertificate,
                                                       MultipartFile shopCertificate,
                                                       MultipartFile udyamCertificate,
                                                       MultipartFile msmeCertificate,
                                                       MultipartFile websiteOrAppDetails,
                                                       MultipartFile businessModelDoc) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        Long clientId = client1.getId();
        String clientType = "BUSINESS";

        Map<String, MultipartFile> fileMap = new LinkedHashMap<>();
        fileMap.put("proprietorPan", proprietorPan);                         // 1
        fileMap.put("proprietorIdProof", proprietorIdProof);                 // 2
        fileMap.put("businessAddressProof", businessAddressProof);           // 3
        fileMap.put("bankAccountProof", bankAccountProof);                   // 4
        fileMap.put("gstCertificate", gstCertificate);// 5
        fileMap.put("shopCertificate", shopCertificate);
        fileMap.put("udyamCertificate", udyamCertificate);
        fileMap.put("msmeCertificate", msmeCertificate);                     // 6
        fileMap.put("websiteOrAppDetails", websiteOrAppDetails);             // 7
        fileMap.put("businessModel", businessModelDoc);                      // 8

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {

            MultipartFile file = entry.getValue();

            if (file != null) {

                String path = uploadDocumentFile(file, clientId);

                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());

                // Set document number based on key
                if (entry.getKey().equalsIgnoreCase("proprietorPan")) {
                    doc.setDocumentNumber(numbersDTO.getProprietorPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("proprietorIdProof")) {
                    doc.setDocumentNumber(numbersDTO.getProprietorIdProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountProof")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("shopCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getShopCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("udyamCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getUdyamNumber());
                } else if (entry.getKey().equalsIgnoreCase("msmeCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getMsmeCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("websiteOrAppDetails")) {
                    doc.setDocumentNumber(numbersDTO.getWebsiteOrAppDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                }

                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> uploadPartnershipDocuments(BusinessClient client1,
                                                        DocNumbersDTO numbersDTO,
                                                        MultipartFile partnershipDeed,
                                                        MultipartFile firmPanCard,
                                                        MultipartFile firmAddressProof,
                                                        MultipartFile registrationCertificate,
                                                        MultipartFile gstCertificate,
                                                        MultipartFile bankAccountProof,
                                                        MultipartFile businessModelDoc) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);


        Long clientId = client1.getId();
        String clientType = "BUSINESS";

        Map<String, MultipartFile> fileMap = new LinkedHashMap<>();
        fileMap.put("partnershipDeed", partnershipDeed);
        fileMap.put("firmPanCard", firmPanCard);
        fileMap.put("firmAddressProof", firmAddressProof);
        fileMap.put("registrationCertificate", registrationCertificate);
        fileMap.put("gstCertificate", gstCertificate);
        fileMap.put("bankAccountProof", bankAccountProof);
        fileMap.put("businessModel", businessModelDoc);

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            System.out.println("============================================");

            MultipartFile file = entry.getValue();
            if (file != null) {
                System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++");

                String path = uploadDocumentFile(file, clientId);

                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());

                if (entry.getKey().equalsIgnoreCase("partnershipDeed")) {
                    doc.setDocumentNumber(numbersDTO.getPartnershipDeedNumber());
                } else if (entry.getKey().equalsIgnoreCase("firmPanCard")) {
                    doc.setDocumentNumber(numbersDTO.getFirmPanCardNumber());
                } else if (entry.getKey().equalsIgnoreCase("firmAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getFirmAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("registrationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getRegistrationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountProof")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                }
                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    @Override
    public ResponseEntity<?> addCompanyEmployee(String mobile, AuthorityDto dto, MultipartFile adhaarFile, MultipartFile boardAuthFile) throws IOException {
        Optional<Client> client = clientRepository.findByMobile(mobile);
        if (client.isEmpty()) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
        }
        Client foundClient = client.get();
        Optional<BusinessClient> businessClient = businessClientRepository.findById(foundClient.getBusinessClient().getId());
        if (businessClient.isEmpty()) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
        }
        BusinessClient foundBusinessClient = businessClient.get();

        CompanyAuthorities newAuthority = new CompanyAuthorities();
        newAuthority.setBusinessClient(foundBusinessClient);
        newAuthority.setFirstName(dto.getFirstName());
        newAuthority.setMiddleName(dto.getMiddleName());
        newAuthority.setContactNumber(dto.getContactNumber());
        newAuthority.setLastName(dto.getLastName());
        newAuthority.setDesignation(dto.getDesignation());
        newAuthority.setAadharNumber(dto.getAdhaarNumber());
        newAuthority.setDob(dto.getDob());
        CompanyAuthorities addedAuthority = authorityRepo.save(newAuthority);
        Docs uploadAdhar = new Docs();
        uploadAdhar.setBusinessClient(foundBusinessClient);
        uploadAdhar.setAuthority(addedAuthority);
        uploadAdhar.setClientType("Authority");
        uploadAdhar.setDocumentNumber(dto.getAdhaarNumber());
        uploadAdhar.setFileType("adhaar");

        if (adhaarFile != null && !adhaarFile.isEmpty()) {
            String filePath = uploadDocumentFile(adhaarFile,
                    foundBusinessClient.getId());
            uploadAdhar.setFilePath(filePath);
        }
        docRepository.save(uploadAdhar);
        Docs uploadBoardAuth = new Docs();
        if (boardAuthFile != null && boardAuthFile.isEmpty()) {
            uploadBoardAuth.setBusinessClient(foundBusinessClient);
            uploadBoardAuth.setClientType("Authority");
            uploadBoardAuth.setFileType("boardAuth");
            String filePath = uploadDocumentFile(boardAuthFile, foundBusinessClient.getId());
            uploadBoardAuth.setFilePath(filePath);
            uploadBoardAuth.setAuthority(addedAuthority);
            docRepository.save(uploadBoardAuth);
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Authority added", HttpStatus.OK, null));
    }


    public ResponseEntity<?> uploadLLPDocuments(BusinessClient client1,
                                                DocNumbersDTO numbersDTO,
                                                MultipartFile incorporationCertificate,
                                                MultipartFile llpAgreement,
                                                MultipartFile llpPanCard,
                                                MultipartFile registeredOfficeAddressProof,
                                                MultipartFile gstCertificate,
                                                MultipartFile bankAccountProof,
                                                MultipartFile businessModelDoc) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        Long clientId = client1.getId();
        String clientType = "BUSINESS";

        Map<String, MultipartFile> fileMap = new LinkedHashMap<>();
        fileMap.put("incorporationCertificate", incorporationCertificate);
        fileMap.put("llpAgreement", llpAgreement);
        fileMap.put("llpPanCard", llpPanCard);
        fileMap.put("registeredOfficeAddressProof", registeredOfficeAddressProof);
        fileMap.put("gstCertificate", gstCertificate);
        fileMap.put("bankAccountProof", bankAccountProof);
        fileMap.put("businessModel", businessModelDoc);

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            if (file != null) {
                String path = uploadDocumentFile(file, clientId);

                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());

                if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("llpAgreement")) {
                    doc.setDocumentNumber(numbersDTO.getLlpAgreementNumber());
                } else if (entry.getKey().equalsIgnoreCase("llpPanCard")) {
                    doc.setDocumentNumber(numbersDTO.getLlpPanCardNumber());
                } else if (entry.getKey().equalsIgnoreCase("registeredOfficeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getRegisteredOfficeAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountProof")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("websiteOrAppDetails")) {
                    doc.setDocumentNumber(numbersDTO.getWebsiteOrAppDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                }

                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> uploadNonProfitDocument(BusinessClient client1,
                                                     DocNumbersDTO numbersDTO,
                                                     MultipartFile moaFile,
                                                     MultipartFile aoaFile,
                                                     MultipartFile trustCertificate,
                                                     MultipartFile officeAddressProof,
                                                     MultipartFile boardResolution,
                                                     MultipartFile bankAccountDetails,
                                                     MultipartFile businessModelDoc,
                                                     MultipartFile incorporationCertificate,
                                                     MultipartFile panFile,
                                                     MultipartFile registrationCertificate,
                                                     MultipartFile fcraCertificate) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        Long clientId = client1.getId();
        String clientType = "BUSINESS";


        Map<String, MultipartFile> fileMap = new HashMap<>();
        fileMap.put("moa", moaFile);
        fileMap.put("aoa", aoaFile);
        fileMap.put("trustCertificate", trustCertificate);
        fileMap.put("officeAddressProof", officeAddressProof);
        fileMap.put("boardResolution", boardResolution);
        fileMap.put("bankAccountDetails", bankAccountDetails);
        fileMap.put("businessModel", businessModelDoc);
        fileMap.put("incorporationCertificate", incorporationCertificate);
        fileMap.put("pan", panFile);
        fileMap.put("registrationCertificate", registrationCertificate);
        fileMap.put("fcraCertificate", fcraCertificate);

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            if (file != null) {
                String path = uploadDocumentFile(file, clientId);
                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());
                if (entry.getKey().equalsIgnoreCase("pan")) {
                    doc.setDocumentNumber(numbersDTO.getPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("trustCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getTrustCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("moa")) {
                    doc.setDocumentNumber(numbersDTO.getMoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("aoa")) {
                    doc.setDocumentNumber(numbersDTO.getAoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("boardResolution")) {
                    doc.setDocumentNumber(numbersDTO.getBoardResolutionNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryIdProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryIdProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountDetails")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("officeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getOfficeAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("registrationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getRegistrationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("fcraCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getFcraCertificateNumber());
                }
                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> cooperativeSocietyDocument(BusinessClient client1,
                                                        DocNumbersDTO numbersDTO,
                                                        MultipartFile registrationCertificate,
                                                        MultipartFile bylaws,
                                                        MultipartFile gstCertificate,
                                                        MultipartFile officeAddressProof,
                                                        MultipartFile boardResolution,
                                                        MultipartFile bankAccountDetails,
                                                        MultipartFile businessModelDoc,
                                                        MultipartFile panFile
    ) throws IOException {
//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);


        Long clientId = client1.getId();
        String clientType = "BUSINESS";


        Map<String, MultipartFile> fileMap = new HashMap<>();
        fileMap.put("registrationCertificate", registrationCertificate);
        fileMap.put("bylaws", bylaws);
        fileMap.put("gstCertificate", gstCertificate);
        fileMap.put("officeAddressProof", officeAddressProof);
        fileMap.put("boardResolution", boardResolution);
        fileMap.put("bankAccountDetails", bankAccountDetails);
        fileMap.put("businessModel", businessModelDoc);
        fileMap.put("pan", panFile);

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            if (file != null) {
                String path = uploadDocumentFile(file, clientId);
                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());
                if (entry.getKey().equalsIgnoreCase("pan")) {
                    doc.setDocumentNumber(numbersDTO.getPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("bylaws")) {
                    doc.setDocumentNumber(numbersDTO.getBylawsNumber());
                } else if (entry.getKey().equalsIgnoreCase("registrationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getRegistrationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("boardResolution")) {
                    doc.setDocumentNumber(numbersDTO.getBoardResolutionNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryIdProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryIdProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountDetails")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("officeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getOfficeAddressProofNumber());
                }
                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> jointVentureDocument(BusinessClient client1,
                                                  DocNumbersDTO numbersDTO,
                                                  MultipartFile jointventure,
                                                  MultipartFile gstCertificate,
                                                  MultipartFile officeAddressProof,
                                                  MultipartFile boardResolution,
                                                  MultipartFile bankAccountDetails,
                                                  MultipartFile businessModelDoc,
                                                  MultipartFile incorporationCertificate,
                                                  MultipartFile panFile) throws IOException {

//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        Long clientId = client1.getId();
        String clientType = "BUSINESS";


        Map<String, MultipartFile> fileMap = new HashMap<>();
        fileMap.put("jointventure", jointventure);
        fileMap.put("gstCertificate", gstCertificate);
        fileMap.put("officeAddressProof", officeAddressProof);
        fileMap.put("boardResolution", boardResolution);
        fileMap.put("bankAccountDetails", bankAccountDetails);
        fileMap.put("businessModel", businessModelDoc);
        fileMap.put("incorporationCertificate", incorporationCertificate);
        fileMap.put("pan", panFile);

        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            if (file != null) {
                String path = uploadDocumentFile(file, clientId);
                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());
                if (entry.getKey().equalsIgnoreCase("pan")) {
                    doc.setDocumentNumber(numbersDTO.getPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("jointventure")) {
                    doc.setDocumentNumber(numbersDTO.getJointVentureNumber());
                } else if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("boardResolution")) {
                    doc.setDocumentNumber(numbersDTO.getBoardResolutionNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryIdProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryIdProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("signatoryAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getSignatoryAddressProofNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountDetails")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("officeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getOfficeAddressProofNumber());
                }
                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    public ResponseEntity<?> uploadPrivateLtdDocument(BusinessClient client1,
                                                      DocNumbersDTO numbersDTO,
                                                      MultipartFile moaFile,
                                                      MultipartFile aoaFile,
                                                      MultipartFile gstCertificate,
                                                      MultipartFile officeAddressProof,
                                                      MultipartFile boardResolution,
                                                      MultipartFile bankAccountDetails,
                                                      MultipartFile businessModelDoc,
                                                      MultipartFile incorporationCertificate,
                                                      MultipartFile cin,
                                                      MultipartFile panFile) throws IOException {
//        Client client = clientRepository.findByMobile(mobile).orElse(null);
//        if (client == null) return ResponseEntity.ok(ResponseUtil.buildResponse("Client Not found", HttpStatus.NOT_FOUND, null));
//        BusinessClient businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);

        Long clientId = client1.getId();
        String clientType = "BUSINESS";


        Map<String, MultipartFile> fileMap = new HashMap<>();
        fileMap.put("moa", moaFile);
        fileMap.put("aoa", aoaFile);
        fileMap.put("gstCertificate", gstCertificate);
        fileMap.put("officeAddressProof", officeAddressProof);
        fileMap.put("boardResolution", boardResolution);
        fileMap.put("bankAccountDetails", bankAccountDetails);
        fileMap.put("businessModel", businessModelDoc);
        fileMap.put("incorporationCertificate", incorporationCertificate);
        fileMap.put("pan", panFile);
        fileMap.put("cin", cin);


        for (Map.Entry<String, MultipartFile> entry : fileMap.entrySet()) {
            MultipartFile file = entry.getValue();
            if (file != null) {
                String path = uploadDocumentFile(file, clientId);
                Docs doc = new Docs();
                doc.setFileType(entry.getKey().toLowerCase());
                if (entry.getKey().equalsIgnoreCase("pan")) {
                    doc.setDocumentNumber(numbersDTO.getPanNumber());
                } else if (entry.getKey().equalsIgnoreCase("gstCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getGstCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("moa")) {
                    doc.setDocumentNumber(numbersDTO.getMoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("aoa")) {
                    doc.setDocumentNumber(numbersDTO.getAoaNumber());
                } else if (entry.getKey().equalsIgnoreCase("incorporationCertificate")) {
                    doc.setDocumentNumber(numbersDTO.getIncorporationCertificateNumber());
                } else if (entry.getKey().equalsIgnoreCase("boardResolution")) {
                    doc.setDocumentNumber(numbersDTO.getBoardResolutionNumber());
                } else if (entry.getKey().equalsIgnoreCase("businessModel")) {
                    doc.setDocumentNumber(numbersDTO.getBusinessModelNumber());
                } else if (entry.getKey().equalsIgnoreCase("cin")) {
                    doc.setDocumentNumber(numbersDTO.getCinNumber());
                } else if (entry.getKey().equalsIgnoreCase("bankAccountDetails")) {
                    doc.setDocumentNumber(numbersDTO.getBankAccountDetailsNumber());
                } else if (entry.getKey().equalsIgnoreCase("officeAddressProof")) {
                    doc.setDocumentNumber(numbersDTO.getOfficeAddressProofNumber());
                }
                doc.setFilePath(path);
                doc.setClientType(clientType);
                doc.setBusinessClient(client1);
                doc.setDocumentStatus(DocumentStatus.PENDING);
                docRepository.save(doc);
            }
        }

        return ResponseEntity.ok(ResponseUtil.buildResponse("Documents uploaded successfully", HttpStatus.OK, null));
    }

    // into onboarding

    @Override
    public ResponseEntity<?> passFromOnboarding(Long clientId, ClientType clientType) {
        if (clientType == ClientType.INDIVIDUAL) {
            IndividualClient individualClient = individualClientRepository.findById(clientId).orElse(null);
            if (individualClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("client not found", HttpStatus.NOT_FOUND, null));
            individualClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
            individualClientRepository.save(individualClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client successfully passed on to Legal team", HttpStatus.OK, null));
        } else if (clientType == ClientType.BUSINESS) {
            BusinessClient businessClient = businessClientRepository.findById(clientId).orElse(null);
            if (businessClient == null)
                return ResponseEntity.ok(ResponseUtil.buildResponse("client not found", HttpStatus.NOT_FOUND, null));
            businessClient.setClientStatus(ClientStatus.PENDING_LEGAL_VERIFICATION);
            businessClientRepository.save(businessClient);
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client successfully passed on to Legal team", HttpStatus.OK, null));

        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Invalid client ID or Client Type", HttpStatus.BAD_REQUEST, null));
    }

    @Override
    public ResponseEntity<?> selectProductsToAdd(String mobile, List<EDProducts> edProducts) {
        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null)
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found", HttpStatus.NOT_FOUND, null));
        IndividualClient individualClient = null;
        BusinessClient businessClient = null;
        ProductsInfo ipaisaProduct;
        if (client.getIndividualClient() != null) {
            individualClient = individualClientRepository.findById(client.getIndividualClient().getId()).orElse(null);
//            productInfoRepository.findByIndividualClient_IdAndProductType()
        } else if (client.getBusinessClient() != null) {
            businessClient = businessClientRepository.findById(client.getBusinessClient().getId()).orElse(null);
        }


        for (EDProducts product : edProducts) {
            if (product == EDProducts.IPaisa) {
                ProductsInfo productsInfo = new ProductsInfo();
                productsInfo.setProductType(EDProducts.IPaisa);
                productsInfo.setIdStatus(IDStatus.PENDING);
                if (individualClient != null) productsInfo.setIndividualClient(individualClient);
                else if (businessClient != null) productsInfo.setBusinessClient(businessClient);
                else
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found!", HttpStatus.NOT_FOUND, null));
                productInfoRepository.save(productsInfo);

            } else if (product == EDProducts.IpaisaServices) {
                ProductsInfo productsInfo = new ProductsInfo();
                productsInfo.setProductType(EDProducts.IpaisaServices);
                productsInfo.setIdStatus(IDStatus.PENDING);
                if (individualClient != null) productsInfo.setIndividualClient(individualClient);
                else if (businessClient != null) productsInfo.setBusinessClient(businessClient);
                else
                    return ResponseEntity.ok(ResponseUtil.buildResponse("Client not found!", HttpStatus.NOT_FOUND, null));
                productInfoRepository.save(productsInfo);
            }
        }
        return ResponseEntity.ok(ResponseUtil.buildResponse("Application passed further:", HttpStatus.OK, null));
    }

    @Override
    public ResponseEntity<?> getClientProduct(String mobile) {
        if (mobile == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("MObile is null", HttpStatus.NOT_FOUND, null));
        }

        Client client = clientRepository.findByMobile(mobile).orElse(null);
        if (client == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not present", HttpStatus.NOT_FOUND, null));
        }

        ClientType clientType = client.getClientType();
        if (clientType.equals(ClientType.INDIVIDUAL)) {
            IndividualClient individualClient = individualClientRepository.findByLoginCredentialId(client.getId()).orElse(null);
            if (individualClient == null) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not present", HttpStatus.NOT_FOUND, null));
            }
            List<ProductsInfo> productsInfoList = productInfoRepository.findByIndividualClientId(individualClient.getId());
            if (productsInfoList.isEmpty()) {
                return ResponseEntity.ok(ResponseUtil.buildResponse("Client not applied for product", HttpStatus.NOT_FOUND, null));
            }

            List<ProductInfoDTO> dtoList = productsInfoList.stream()
                    .map(p -> new ProductInfoDTO(
                            p.getId(),
                            p.getProductType(),
                            p.getUserId(),
                            p.getIdStatus(),
                            p.getComment(),
                            p.getCreatedBy() != null ? p.getCreatedBy().getFirstName() : null,
                            p.getAssignedTo() != null ? p.getAssignedTo().getFirstName() : null
                    ))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ResponseUtil.buildResponse("product", HttpStatus.OK, Map.of("product", dtoList)));
        }
        BusinessClient businessClient = businessClientRepository.findByLoginCredentialId(client.getId()).orElse(null);
        if (businessClient == null) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not present", HttpStatus.NOT_FOUND, null));
        }
        List<ProductsInfo> productsInfoList = productInfoRepository.findByBusinessClientId(businessClient.getId());
        if (productsInfoList.isEmpty()) {
            return ResponseEntity.ok(ResponseUtil.buildResponse("Client not applied for product", HttpStatus.NOT_FOUND, null));
        }

        List<ProductInfoDTO> dtoList = productsInfoList.stream()
                .map(p -> new ProductInfoDTO(
                        p.getId(),
                        p.getProductType(),
                        p.getUserId(),
                        p.getIdStatus(),
                        p.getComment(),
                        p.getCreatedBy() != null ? p.getCreatedBy().getFirstName() : null,
                        p.getAssignedTo() != null ? p.getAssignedTo().getFirstName() : null
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(ResponseUtil.buildResponse("product", HttpStatus.OK, Map.of("product", dtoList)));

    }

}
