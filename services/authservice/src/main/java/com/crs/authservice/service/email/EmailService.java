package com.crs.authservice.service.email;
import com.crs.authservice.Enum.EmailTemplate;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
@Service
@RequiredArgsConstructor
public class EmailService  {
    private  final TemplateEngine templateEngine;
    private  final  JavaMailSender javaMailSender;

    @SneakyThrows
    public void sendEmail(String recipient, String subject, EmailTemplate emailTemplate, String userName, String url) {


        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper= new
                    MimeMessageHelper(mimeMessage,MimeMessageHelper.MULTIPART_MODE_MIXED,
                    StandardCharsets.UTF_8.name());

            Map<String,Object> properties=   new HashMap<>();
            properties.put("username",userName);
        properties.put("full_name",userName);
            properties.put("verificationUrl",url);
        properties.put("resetUrl", url);
        properties.put("temporary_password", url);
            properties.put("resendToken_url",url);
            Context context = new Context();
            context.setVariables(properties);
            String mailTemplate= templateEngine.process((emailTemplate.name()),context);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(mailTemplate,true);
            javaMailSender.send(mimeMessage);
        }


    }




