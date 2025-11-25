package com.crs.authservice.event;

import com.crs.authservice.entity.User;
import com.crs.authservice.request.CustomerRegistrationRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Getter
@Setter
public class CustomerAccountRegistrationCompleteEvent extends ApplicationEvent {


private   User user;
private  CustomerRegistrationRequest request;
private  final  String licenseFileUrl;
    public CustomerAccountRegistrationCompleteEvent(User user, CustomerRegistrationRequest request,String licenseFileUrl) {
        super(user);
        this.user= user;
        this.request=request;
        this.licenseFileUrl=licenseFileUrl;

    }



}
