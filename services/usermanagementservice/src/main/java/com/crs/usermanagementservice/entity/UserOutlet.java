package com.crs.usermanagementservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_outlet")
public class UserOutlet {

    @EmbeddedId
    private UserOutletId id;

    public UserOutlet(Long userid, Long outletid) {
        this.id = new UserOutletId(userid, outletid);
    }

    public UserOutlet() {
        this.id = new UserOutletId();
    }


    public Long getUserid() {
        return id != null ? id.getUserid() : null;
    }

    public Long getOutletid() {
        return id != null ? id.getOutletid() : null;
    }

    public void setUserid(Long userid) {
        if (this.id == null) {
            this.id = new UserOutletId();
        }
        this.id.setUserid(userid);
    }

    public void setOutletid(Long outletid) {
        if (this.id == null) {
            this.id = new UserOutletId();
        }
        this.id.setOutletid(outletid);
    }
}