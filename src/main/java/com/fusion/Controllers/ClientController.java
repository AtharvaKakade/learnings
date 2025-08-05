package com.fusion.Controllers;

import com.fusion.Dtos.AddIndividualDTO;
import com.fusion.Dtos.AddPaymentDTO;
import com.fusion.Dtos.AuthorityDto;
import com.fusion.Dtos.DocNumbersDTO;
import com.fusion.Entity.BusinessClient;
import com.fusion.Entity.IndividualClient;
import com.fusion.Repository.BusinessClientRepository;
import com.fusion.Repository.DocRepository;
import com.fusion.Repository.IndividualClientRepository;
import com.fusion.Security.JwtUtils;
import com.fusion.Services.ClientService;
import com.fusion.enums.ClientType;
import com.fusion.enums.CompanyTypes;
import com.fusion.enums.EDProducts;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ClientService clientService;

//    @Autowired
//    private BusinessDocRepository businessDocRepository;

    @Autowired
    private BusinessClientRepository businessClientRepository;

    @Autowired
    private IndividualClientRepository individualClientRepository;

    @Autowired
    private DocRepository docRepository;

    @PostMapping(value = "/add", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> addIndividualClient(@RequestHeader("Authorization") String token,
//                                                 @RequestPart("client") String clientJson,
                                                 @ModelAttribute @Valid AddIndividualDTO indDto,
                                                 @RequestPart(value = "files", required = true) MultipartFile[] files) throws IOException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);

//        ObjectMapper objectMapper = new ObjectMapper();
//        AddIndividualDTO dto;
//        try {
//            dto = objectMapper.readValue(clientJson, AddIndividualDTO.class);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body("Invalid employee JSON data: " + e.getMessage());
//        }
        return clientService.addIndividualClient(indDto, mobile, files);
    }


//    @PostMapping(value = "/add/bb", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
//    public ResponseEntity<?> addBusinessClient(@RequestHeader("Authorization") String token,
//                                               @ModelAttribute @Valid AddBusinessDTO dto,
//                                               @RequestPart(value = "files", required = true) MultipartFile[] files)throws IOException{
//        token = token.substring(7);
//        String mobile = jwtUtils.extractMobile(token);
//        return clientService.addBusinessClient(dto, mobile,files);
//    }

    @PostMapping(value = "/add/b", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> addBusinessClientN(
            @RequestHeader("Authorization") String token,
            @ModelAttribute DocNumbersDTO numbersDTO,
            @RequestParam CompanyTypes companyTypes,
            @RequestPart(value = "moaFile", required = false) MultipartFile moaFile,
            @RequestPart(value = "aoaFile", required = false) MultipartFile aoaFile,
            @RequestPart(value = "gstCertificate", required = false) MultipartFile gstCertificate,
            @RequestPart(value = "officeAddressProof", required = false) MultipartFile officeAddressProof,
            @RequestPart(value = "boardResolution", required = false) MultipartFile boardResolution,
            @RequestPart(value = "bankAccountDetails", required = false) MultipartFile bankAccountDetails,
            @RequestPart(value = "businessModelDoc", required = false) MultipartFile businessModelDoc,
            @RequestPart(value = "incorporationCertificate", required = false) MultipartFile incorporationCertificate,
            @RequestPart(value = "cin", required = false) MultipartFile cin,
            @RequestPart(value = "panFile", required = false) MultipartFile panFile,
            @RequestPart(value = "trustCertificate", required = false) MultipartFile trustCertificate,
            @RequestPart(value = "fcraCertificate", required = false) MultipartFile fcraCertificate,
            @RequestPart(value = "registrationCertificate", required = false) MultipartFile registrationCertificate,
            @RequestPart(value = "bylaws", required = false) MultipartFile bylaws,
            @RequestPart(value = "jointventure", required = false) MultipartFile jointventure,
            @RequestPart(value = "proprietorPan", required = false) MultipartFile proprietorPan,
            @RequestPart(value = "proprietorIdProof", required = false) MultipartFile proprietorIdProof,
            @RequestPart(value = "businessAddressProof", required = false) MultipartFile businessAddressProof,
            @RequestPart(value = "bankAccountProof", required = false) MultipartFile bankAccountProof,
            @RequestPart(value = "shopCertificate", required = false) MultipartFile shopCertificate,
            @RequestPart(value = "udyamCertificate", required = false) MultipartFile udyamCertificate,
            @RequestPart(value = "msmeCertificate", required = false) MultipartFile msmeCertificate,
            @RequestPart(value = "websiteOrAppDetails", required = false) MultipartFile websiteOrAppDetails,
            @RequestPart(value = "partnershipDeed", required = false) MultipartFile partnershipDeed,
            @RequestPart(value = "firmPanCard", required = false) MultipartFile firmPanCard,
            @RequestPart(value = "firmAddressProof", required = false) MultipartFile firmAddressProof,
            @RequestPart(value = "llpAgreement", required = false) MultipartFile llpAgreement,
            @RequestPart(value = "llpPanCard", required = false) MultipartFile llpPanCard,
            @RequestPart(value = "registeredOfficeAddressProof", required = false) MultipartFile registeredOfficeAddressProof
    ) throws IOException {

        token = token.substring(7); // Strip "Bearer " from token
        String mobile = jwtUtils.extractMobile(token);

        return clientService.uploadDocument(
                mobile,
                numbersDTO,
                companyTypes,
                moaFile,
                aoaFile,
                gstCertificate,
                officeAddressProof,
                boardResolution,
                bankAccountDetails,
                businessModelDoc,
                incorporationCertificate,
                cin,
                panFile,
                trustCertificate,
                fcraCertificate,
                registrationCertificate,
                bylaws,
                jointventure,
                proprietorPan,
                proprietorIdProof,
                businessAddressProof,
                bankAccountProof,
                shopCertificate,
                udyamCertificate,
                msmeCertificate,
                websiteOrAppDetails,
                partnershipDeed,
                firmPanCard,
                firmAddressProof,
                llpAgreement,
                llpPanCard,
                registeredOfficeAddressProof
        );
    }


    @PostMapping(value = "/add/payment-details", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> addPaymentDetails(@RequestHeader("Authorization") String token,
                                               @RequestParam String invoiceId,
                                               @ModelAttribute @Valid AddPaymentDTO dto,
                                               @RequestPart(value = "file", required = true) MultipartFile file) throws IOException {
        return clientService.addPaymentDetails(invoiceId, dto, file);
    }


    @GetMapping("/document-status")
    public ResponseEntity<?> getdocumentStatus(@RequestHeader("Authorization") String token) {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.getdocumentStatus(mobile);
    }

    @PostMapping(value = "/re-upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> reuplodeIndividualDoc(@RequestHeader("Authorization") String token,
                                                   @RequestParam String filetype,
                                                   @RequestPart(value = "files", required = true) MultipartFile files) throws IOException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.reuplodeIndividualDoc(mobile, files, filetype);
    }

    @PostMapping(value = "/re-upload-business", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> reUploadBusinessDoc(@RequestHeader("Authorization") String token,
                                                 @RequestParam String filetype,
                                                 @RequestPart(value = "files", required = true) MultipartFile files) throws IOException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.reuplodeBusinessDoc(mobile, files, filetype);
    }

    // add authority/ director for business client

    @PostMapping("/add/businessAuthority")
    public ResponseEntity<?> addBusinessAuthority(@RequestHeader("Authorization") String token,
                                                  @ModelAttribute AuthorityDto dto,
                                                  @RequestPart(name = "aadhar") MultipartFile aadharFile,
                                                  @RequestPart(name = "boardAuthFile") MultipartFile boardAuthFile) throws IOException {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.addCompanyEmployee(mobile, dto, aadharFile, boardAuthFile);
    }

    @GetMapping("/client-info")
    public ResponseEntity<?> getSingleClient(@RequestHeader("Authorization") String token) {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.getParticularClient(mobile);
    }

    @PostMapping("/apply")
    public ResponseEntity<?> applyForProducts(@RequestHeader("Authorization") String token,
                                              @RequestParam List<EDProducts> edProducts) {
        token = token.substring(7);
        String mobile = jwtUtils.extractMobile(token);
        return clientService.selectProductsToAdd(mobile, edProducts);
    }


    @GetMapping("/getClientProduct")
    public ResponseEntity<?> getClientProduct(@RequestHeader("Authorization") String token,
                                              @RequestParam(required = false) Long clientid,
                                              @RequestParam(required = false) ClientType clientType) {

        String mobile = null;
        if (clientid == null || clientType == null) {
            token = token.substring(7);
            mobile = jwtUtils.extractMobile(token);
        } else if (clientType.equals(ClientType.BUSINESS)) {
            BusinessClient businessClient = businessClientRepository.findById(clientid).orElse(null);
            mobile = businessClient.getClient().getMobile();
        } else {
            IndividualClient individualClient = individualClientRepository.findById(clientid).orElse(null);
            mobile = individualClient.getClient().getMobile();
        }

        return clientService.getClientProduct(mobile);
    }

}
