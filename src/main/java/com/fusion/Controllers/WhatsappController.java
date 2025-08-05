package com.fusion.Controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fusion.Dtos.TemplateDTO;
import com.fusion.Services.WhatsappService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
//@RequestMapping("/wtsp")
public class WhatsappController {

    @Autowired
    WhatsappService whatsappService;

    @PostMapping("/auth/send")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String,String> body) throws JsonProcessingException {
        return whatsappService.sendMessage(body.get("message"),body.get("mobileNo"));
    }
}
