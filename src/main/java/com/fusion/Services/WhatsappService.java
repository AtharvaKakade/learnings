package com.fusion.Services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fusion.Dtos.TemplateDTO;
import com.fusion.Global.ResponseUtil;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;


@Service
public interface WhatsappService {

    public ResponseEntity<?> sendMessage(String message, String mobileNo) throws JsonProcessingException ;
    public String generateOtp(String mobileNo);

    ResponseEntity<?> sendInvoiceGeneratedMessage(String mobile) throws JsonProcessingException;

    Map<String, Object> constructIdCreatedPayload(String name, String loginLink, String mobileNo);
}
