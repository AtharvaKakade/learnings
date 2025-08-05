package com.fusion.Services;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.*;
import com.fusion.enums.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public interface ClientService {

    ResponseEntity<?> generateInvoice(String mobile,InvoiceDTO dto) throws JsonProcessingException;

    ResponseEntity<?> addIndividualClient(AddIndividualDTO addIndividualDTO, String mobile, MultipartFile[] files) throws IOException;

    ResponseEntity<?> addBusinessClient(AddBusinessDTO addBusinessDTO, String mobile, MultipartFile[] files) throws IOException;

    ResponseEntity<?> getDocumentsByClient(String mobile);

//    ResponseEntity<Map<String, Object>> getApplicationsSubmittedToLegal();

    ResponseEntity<?> getPendingApplications(int pageNo, int pageSize, Role role, ClientType clientType, ClientStatus clientStatus, String mobile);

    ResponseEntity<?> addPaymentDetails(String mobile, AddPaymentDTO paymentDTO, MultipartFile file) throws IOException;

    ResponseEntity<?> getParticularClient(String mobile);


    ResponseEntity<?> getdocumentStatus(String mobile);

    ResponseEntity<?> reuplodeIndividualDoc(String mobile, MultipartFile file, String filetype) throws IOException;

    ResponseEntity<?> reuplodeBusinessDoc(String mobile, MultipartFile file, String filetype) throws IOException;

    ResponseEntity<?> getIndividualClientsListByStatus(int pageNo, int pageSize, ClientStatus clientStatus);


    ResponseEntity<?> uploadDocument(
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
            MultipartFile jointventure,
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
    ) throws IOException;

    ResponseEntity<?> addCompanyEmployee(String mobile, AuthorityDto dto, MultipartFile adhaarFile, MultipartFile boardAuthFile) throws IOException;

    ResponseEntity<?> getParticularClientToUser(String userMobile,String clientMobile);

    ResponseEntity<?> passFromOnboarding(Long cliendId, ClientType clientType);


    ResponseEntity<?> selectProductsToAdd(String mobile, List<EDProducts> edProducts);

    ResponseEntity<?> getClientProduct(String mobile);
}
