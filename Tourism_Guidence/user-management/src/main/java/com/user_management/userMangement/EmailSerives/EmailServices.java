package com.user_management.userMangement.EmailSerives;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServices{

    @Autowired
    private JavaMailSender mailSender;


    public void sendEmail(EmailDTO emailDTO) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(emailDTO.getReceiver());
            mailMessage.setSubject(emailDTO.getSubject());
            mailMessage.setText(emailDTO.getBody());
            mailSender.send(mailMessage);
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }
}
