package com.crs.authservice.event;

import com.crs.authservice.entity.User;
import com.crs.authservice.request.BusinessRegistrationRequest;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class BusinessAccountRegistrationCompleteEvent  extends ApplicationEvent {


    private final BusinessRegistrationRequest request;
    private  final User user;
    private  final String registrationDocUrl;
    private  final String businessLogoUrl;

    public BusinessAccountRegistrationCompleteEvent(User user, BusinessRegistrationRequest request,String registrationDocUrl ,String businessLogoUrl ) {
        super(user);
        this.user=user;
        this.businessLogoUrl=businessLogoUrl;
        this.registrationDocUrl=registrationDocUrl;
        this.request=request;
    }
}
