package com.edsom.vastralok.service;

import com.edsom.vastralok.dto.RefundTransactionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;

public abstract class AbstractReturnService {

    private final OkHttpClient client = new OkHttpClient();
    @Value("${services.clientid}")
    String serviceClientId;
    @Value("${services.api}")
    String serviceApi;
    ObjectMapper objectMapper = new ObjectMapper();

    protected RefundTransactionDto initiateTransactionReturn(String orderId, BigDecimal amount) {
        String url = "https://testapiservices.ipaisa.co.in/auth/initiateRefund";

        // Build JSON body
        String json = "{" + "\"orderId\":\"" + orderId + "\"," + "\"amount\":" + amount + "}";

        // Create request
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

        Request request = new Request.Builder().url(url).post(body).addHeader("Content-Type", "application/json").build();
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            System.out.println("initiate response   "+responseBody);
            if (response.isSuccessful() && response.body() != null) {
                // Deserialize JSON to DTO
                return objectMapper.readValue(responseBody, RefundTransactionDto.class);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}

