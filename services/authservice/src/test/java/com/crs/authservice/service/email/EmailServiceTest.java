package com.crs.authservice.service.email;

import com.crs.authservice.Enum.EmailTemplate;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {


    @Mock
    private TemplateEngine templateEngine;

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private MimeMessage mimeMessage;


    @InjectMocks
    private EmailService emailService;


    @Captor
    private ArgumentCaptor<Context> contextArgumentCaptor;

    @BeforeEach
    void setUp() {

        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    @DisplayName("Should send email successfully")
    void sendEmail_Success() {
        String recipient = "test@example.com";
        String subject = "Test Subject";
        EmailTemplate emailTemplate = EmailTemplate.CONFIRM_ACCOUNT;
        String userName = "TestUser";
        String secret = "123456";
        String processedHtml = "<html><body>Hello TestUser</body></html>";


        when(templateEngine.process(anyString(), any(Context.class))).thenReturn(processedHtml);


        emailService.sendEmail(recipient, subject, emailTemplate, userName, secret);


        verify(templateEngine).process(eq(emailTemplate.name()), contextArgumentCaptor.capture());


        Context capturedContext = contextArgumentCaptor.getValue();
        assertEquals(userName, capturedContext.getVariable("username"));
        assertEquals(userName, capturedContext.getVariable("full_name"));
        assertEquals(secret, capturedContext.getVariable("temporary_password"));


        verify(javaMailSender, times(1)).send(mimeMessage);
    }

    @Test
    @DisplayName("Should handle exceptions from mail sender gracefully")
    void sendEmail_WhenMailSenderThrowsException_ShouldThrowRuntimeException() {

        String recipient = "test@example.com";
        String subject = "Test Subject";
        EmailTemplate emailTemplate = EmailTemplate.CONFIRM_ACCOUNT;
        String userName = "TestUser";
        String secret = "123456";


        when(templateEngine.process(anyString(), any(Context.class))).thenReturn("some html");


        doThrow(new RuntimeException("Failed to send email")).when(javaMailSender).send(mimeMessage);


        assertThrows(RuntimeException.class, () -> {
            emailService.sendEmail(recipient, subject, emailTemplate, userName, secret);
        });
    }
}