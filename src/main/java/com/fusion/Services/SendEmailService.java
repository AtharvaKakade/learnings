package com.fusion.Services;

import org.aspectj.bridge.IMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class SendEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String frommail;
    private Logger logger= LoggerFactory.getLogger(SendEmailService.class);

    public void sendMail(String to,String subject,String body){
        SimpleMailMessage message=new SimpleMailMessage();
        logger.info(to);
        message.setFrom(frommail);
        logger.info(frommail);
        message.setTo(to);
        message.setSubject(subject);
        logger.info(subject);
        message.setText(body);
        logger.info(body);
        logger.info(message.getText());
        mailSender.send(message);
    }
}
