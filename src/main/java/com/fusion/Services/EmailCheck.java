package com.fusion.Services;

import com.fusion.Global.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class EmailCheck {

    @Autowired
    private SendEmailService emailService;
    public ResponseEntity<?> sendmail(){
        String clientmail="harshjarare123@gmail.com";
        String body="Registration successful";
        emailService.sendMail(clientmail, "REGISTERED!", body);
        return ResponseEntity.ok(ResponseUtil.buildResponse("Mail send", HttpStatus.OK,null));
    }
}
