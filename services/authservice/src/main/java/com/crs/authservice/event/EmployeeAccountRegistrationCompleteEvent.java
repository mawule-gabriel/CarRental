package com.crs.authservice.event;

import com.crs.authservice.entity.User;
import com.crs.authservice.request.EmployeeRegistrationRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Getter
@Setter
public class EmployeeAccountRegistrationCompleteEvent  extends ApplicationEvent {
    private transient User user;
    private  String password;
    private transient EmployeeRegistrationRequest request;

    public EmployeeAccountRegistrationCompleteEvent(User user, String password, EmployeeRegistrationRequest request) {
        super(user);
        this.user=user;
       this.password=password;
        this.request = request;
    }
}
