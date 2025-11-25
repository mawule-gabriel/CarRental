package com.crs.usermanagementservice.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private TemplateEngine templateEngine;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {

        ReflectionTestUtils.setField(emailService, "from", "no-reply@test.com");
    }

    @Test
    void sendEmail_ConstructsAndSendsMessageCorrectly() {
        String to = "recipient@example.com";
        String subject = "Test Subject";
        String text = "This is a test email body.";

        emailService.sendEmail(to, subject, text);

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage capturedMessage = messageCaptor.getValue();

        assertEquals("no-reply@test.com", capturedMessage.getFrom());
        Assertions.assertNotNull(capturedMessage.getTo());
        assertEquals(to, capturedMessage.getTo()[0]);
        assertEquals(subject, capturedMessage.getSubject());
        assertEquals(text, capturedMessage.getText());
    }

    @Test
    void sendHtmlEmail_ConstructsAndSendsHtmlMessageCorrectly() throws Exception {
        String to = "recipient@example.com";
        String subject = "Test HTML Subject";
        String templateName = "test-template";
        Map<String, Object> variables = new HashMap<>();
        variables.put("companyName", "Test Company");

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq(templateName), any(Context.class))).thenReturn("<html><body>Test HTML</body></html>");

        emailService.sendHtmlEmail(to, subject, templateName, variables);

        verify(templateEngine).process(eq(templateName), any(Context.class));
        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_WithSingleVariable_ConstructsAndSendsHtmlMessageCorrectly() throws Exception {
        String to = "recipient@example.com";
        String subject = "Test HTML Subject";
        String templateName = "test-template";
        String key = "companyName";
        String value = "Test Company";

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateEngine.process(eq(templateName), any(Context.class))).thenReturn("<html><body>Test HTML</body></html>");

        emailService.sendHtmlEmail(to, subject, templateName, key, value);

        verify(templateEngine).process(eq(templateName), any(Context.class));
        verify(mailSender).send(mimeMessage);
    }
}
