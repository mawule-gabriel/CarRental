package com.crs.carrentalservice.service.email;


import com.crs.carrentalservice.requests.BookingEmailDetails;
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
public class EmailService {
    private final TemplateEngine templateEngine;
    private final JavaMailSender javaMailSender;

    private static Context getContext(BookingEmailDetails bookingEmailDetails) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("vehicleName", bookingEmailDetails.vehicle());
        properties.put("licensePlate", bookingEmailDetails.licensePlate());
        properties.put("pickupDate", bookingEmailDetails.pickupDate());
        properties.put("returnDate", bookingEmailDetails.returnDate());
        properties.put("pickupLocation", bookingEmailDetails.pickupLocation());
        properties.put("returnLocation", bookingEmailDetails.pickupLocation());
        properties.put("rentalDuration", bookingEmailDetails.totalDuration());
        properties.put("totalAmount", bookingEmailDetails.totalAmount());
        properties.put("bookingCode", bookingEmailDetails.bookingCode());
        Context context = new Context();
        context.setVariables(properties);
        return context;
    }

    @SneakyThrows
    public void sendEmail(BookingEmailDetails bookingEmailDetails) {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new
                MimeMessageHelper(mimeMessage, MimeMessageHelper.MULTIPART_MODE_MIXED,
                StandardCharsets.UTF_8.name());
        Context context = getContext(bookingEmailDetails);
        String mailTemplate = templateEngine.process((bookingEmailDetails.emailTemplate()), context);
        helper.setTo(bookingEmailDetails.recipient());
        helper.setSubject(bookingEmailDetails.subject());
        helper.setText(mailTemplate, true);
        javaMailSender.send(mimeMessage);
    }


}




