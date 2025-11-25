package com.crs.authservice.event;
import com.crs.authservice.entity.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;
@Getter
@Setter
public class AccountVerificationTokenExpiredEvent extends ApplicationEvent {
    private User user;
    public AccountVerificationTokenExpiredEvent(User user) {
        super(user);
        this.user= user;
    }


}
