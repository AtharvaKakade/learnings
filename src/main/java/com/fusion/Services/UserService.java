package com.fusion.Services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.AddUserDTO;
import com.fusion.Dtos.IpaisaRegisterDTO;
import com.fusion.Entity.ProductsInfo;
import com.fusion.enums.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;

@Service
public interface UserService {

    ResponseEntity<?> sendOtpForUserRegistration(String mobile) throws JsonProcessingException;

    ResponseEntity<?> validateOtp(String otp, String mobileNo);

    ResponseEntity<?> addUser(AddUserDTO userDTO);
    ResponseEntity<?> getClientDetails(String mobile);
    ResponseEntity<?> documentCheck(String mobile, Long id, String comment, DocumentStatus documentStatus);

    ResponseEntity<?> changePaymentStatus(String mobile, Long id, String comment, PaymentStatus paymentStatus);
    ResponseEntity<?>getPaymentDetails(Long id);

    ResponseEntity<?> getExistingUsers(String role, String searchBy) throws IOException;

    ResponseEntity<?> ipaisaRegister(String mobile, IpaisaRegisterDTO dto,Long clientId, ClientType clientType) throws IOException;

    ResponseEntity<?> assignClient(Long userId, Long clientId, ClientType clientType,Long productRequestID);

    ResponseEntity<?> getMemberList(String mobile);

    ResponseEntity<?>getAllPayments(Long clientId,ClientType clientType );

    ResponseEntity<?> getPendingApplicationsCount(String mobile);

    ResponseEntity<?> servicesRegister(String mobile,String parentId, String payin, String payout, Long clientId, ClientType clientType) throws JsonProcessingException;

    public  ResponseEntity<?> getInvoice(String mobile);
}
