package com.fusion.ServiceImpls;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fusion.Global.ResponseUtil;
import com.fusion.Repository.OtpDataRepository;
import com.fusion.Services.OTPMessageServiceInterface;
import com.fusion.Services.WhatsappService;
import io.jsonwebtoken.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import java.util.*;

import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Service
public class WhatsappServiceImpl implements WhatsappService {

    @Autowired
    private OtpDataRepository otpDataRepository;

    private final OkHttpClient client = new OkHttpClient();
    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://app.getgabs.com/whatsappbusiness/send-templated-message";

    Logger logger = LoggerFactory.getLogger(WhatsappServiceImpl.class);

    @Value("${whatsapp.api_key}")
    private String apikey;

    @Override
    public ResponseEntity<?> sendMessage(String message, String mobileNo) throws JsonProcessingException {

        System.out.println("alaalalalalalalallalalalalllllllllllllllllllllllllll");
        Map<String, Object> templateDTO = constructOTPMessage(message, mobileNo);
        String data = new ObjectMapper().writeValueAsString(templateDTO);
        logger.info(data);


        MediaType mediaType = MediaType.parse("application/hal+json");
        RequestBody body = RequestBody.create(mediaType, data);

        Request request = new Request.Builder()
                .url("https://app.getgabs.com/whatsappbusiness/send-templated-message")
                .post(body)
                .addHeader("accept", "application/json")

                .addHeader("content-type", "application/hal+json")
                .build();

        // Execute the request
        try (Response response = client.newCall(request).execute()) {
            System.out.println(response);
            String responseContentType = response.header("Content-Type");
            logger.info(responseContentType);

            Headers headers = response.headers();
            for (int i = 0, size = headers.size(); i < size; i++) {
                String headerName = headers.name(i);
                String headerValue = headers.value(i);
                logger.warn(headerName);
                logger.info(headerValue);
            }

            String responseBody = response.body().string();
            System.out.println("Response " + responseBody);
            logger.info(responseBody);


        } catch (Exception e) {
            logger.error("Error during HTTP request", e);
            return null;
        }


        return ResponseEntity.ok(ResponseUtil.buildResponse("Request successful", HttpStatus.OK, null));
    }

    private Map<String, Object> constructRegisterMessage(String message, String mobileNo) {
        Map<String, Object> data = new HashMap<>();
        data.put("to", mobileNo);
        data.put("type", "template");
        data.put("sender", OTPMessageServiceInterface.sender);
        data.put("api_key", apikey);

        Map<String, Object> template = new HashMap<>();
        template.put("name", "registration_successfully");

        Map<String, Object> language = new HashMap<>();
        language.put("code", OTPMessageServiceInterface.code);
        template.put("language", language);

        data.put("template", template);
        data.put("campaign_id", OTPMessageServiceInterface.campaign_id);
        data.put("recipient_type", OTPMessageServiceInterface.recipient_type);
        data.put("messaging_product", OTPMessageServiceInterface.messaging_product);

        return data;
    }

    private Map<String, Object> constructOTPMessage(String otp, String mobileNo) {
        Map<String, Object> data = new HashMap<>();
        data.put("to", mobileNo);
        data.put("type", "template");
        data.put("sender", OTPMessageServiceInterface.sender);
        data.put("api_key", apikey);
        data.put("campaign_id", OTPMessageServiceInterface.campaign_id);
        data.put("recipient_type", OTPMessageServiceInterface.recipient_type);
        data.put("messaging_product", OTPMessageServiceInterface.messaging_product);

        // Language
        Map<String, Object> language = new HashMap<>();
        language.put("code", OTPMessageServiceInterface.code); // e.g., "en_US"

        // Body Component
        Map<String, Object> bodyParam = new HashMap<>();
        bodyParam.put("type", "text");
        bodyParam.put("text", otp);

        Map<String, Object> bodyComponent = new HashMap<>();
        bodyComponent.put("type", "BODY");
        bodyComponent.put("parameters", List.of(bodyParam));

        // Button Component
        Map<String, Object> buttonParam = new HashMap<>();
        buttonParam.put("type", "text");
        buttonParam.put("text", otp);

        Map<String, Object> buttonComponent = new HashMap<>();
        buttonComponent.put("type", "button");
        buttonComponent.put("sub_type", "URL");
        buttonComponent.put("index", 0);
        buttonComponent.put("parameters", List.of(buttonParam));

        // Template
        Map<String, Object> template = new HashMap<>();
        template.put("name", "otp_verifcation");
        template.put("language", language);
        template.put("components", List.of(bodyComponent, buttonComponent));

        data.put("template", template);

        return data;
    }


    @Override
    public String generateOtp(String mobileNo) {
        Random random = new Random();
        String otp = String.valueOf(random.nextInt(9000) + 100000);

//        mobilemap.put(mobileno, new OTPTime(otp, LocalDateTime.now()));
        return otp;
    }

    private Map<Object, Object> createParameterMap(Integer text, String type) {
        Map<Object, Object> parameter = new HashMap<>();
        parameter.put("text", text);

        parameter.put("type", type);
        return parameter;
    }

    @Override
    public ResponseEntity<?> sendInvoiceGeneratedMessage(String mobile) throws JsonProcessingException {
        OkHttpClient okHttpClient = new OkHttpClient();
        Map<String, Object> body = new HashMap<>();
        body.put("type", "text");
        body.put("text", "https://fusion.ipaisa.co.in/login");

        Map<String, Object> bodyComponent = new HashMap<>();
        bodyComponent.put("type", "BODY");
        bodyComponent.put("parameters", List.of(body));
        Map<String, Object> language = new HashMap<>();
        language.put("code", "en_US");

        Map<String, Object> template = new HashMap<>();
        template.put("name", "generateinvoice");
        template.put("language", language);
        template.put("components", List.of(bodyComponent));

        Map<String, Object> payload = new HashMap<>();
        payload.put("api_key", "OHZB49z9SiGFCSSLSy35bTcXNwk1vEp91MbzK8kY75ilJsZXzDdskzXO");
        payload.put("sender", OTPMessageServiceInterface.sender);
        payload.put("campaign_id", OTPMessageServiceInterface.campaign_id);
        payload.put("messaging_product", OTPMessageServiceInterface.messaging_product);
        payload.put("recipient_type", OTPMessageServiceInterface.recipient_type);
        payload.put("to", mobile);
        payload.put("type", "template");
        payload.put("template", template);

        String json = new ObjectMapper().writeValueAsString(payload);
        logger.info("Sending WhatsApp invoice notification: " + json);

        RequestBody requestBody = RequestBody.create(
                json, MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url("https://app.getgabs.com/whatsappbusiness/send-templated-message")
                .post(requestBody)
                .addHeader("accept", "application/json")
                .addHeader("content-type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            logger.info("WhatsApp API Response: " + responseBody);

            if (!response.isSuccessful()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseUtil.buildResponse("WhatsApp message failed", HttpStatus.BAD_REQUEST, Map.of("response", responseBody)));
            }

            return ResponseEntity.ok(ResponseUtil.buildResponse("Invoice message sent", HttpStatus.OK, null));
        } catch (IOException | java.io.IOException e) {
            logger.error("Error sending WhatsApp message", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseUtil.buildResponse("WhatsApp request failed", HttpStatus.INTERNAL_SERVER_ERROR, Map.of("exception", e.getMessage())));
        }
    }

    @Override
    public Map<String, Object> constructIdCreatedPayload(String name, String loginLink, String mobileNo) {
        Map<String, Object> data = new HashMap<>();
        data.put("to", mobileNo);
        data.put("type", OTPMessageServiceInterface.type1);
        data.put("sender", OTPMessageServiceInterface.sender);
        data.put("api_key", "OHZB49z9SiGFCSSLSy35bTcXNwk1vEp91MbzK8kY75ilJsZXzDdskzXO");
        data.put("campaign_id", OTPMessageServiceInterface.campaign_id);
        data.put("recipient_type", OTPMessageServiceInterface.recipient_type);
        data.put("messaging_product", OTPMessageServiceInterface.messaging_product);
        // Language block
        Map<String, Object> language = Map.of("code", "en_US");

        // Body parameters
        List<Map<String, Object>> parameters = List.of(
                Map.of("type", "text", "text", name),
                Map.of("type", "text", "text", loginLink)
        );

        // Body component
        Map<String, Object> bodyComponent = Map.of(
                "type", "BODY",
                "parameters", parameters
        );

        // Template block
        Map<String, Object> template = Map.of(
                "name", "idcreate2",
                "language", language,
                "components", List.of(bodyComponent)
        );

        data.put("template", template);

        return data;
    }

}
