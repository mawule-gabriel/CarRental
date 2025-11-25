package com.crs.authservice.service.Interface;

import com.crs.authservice.Enum.EmailTemplate;

public interface Email  {

    <T> void sendEmail (String  recipient, String  subject, EmailTemplate emailTemplate,T emailData);


}
