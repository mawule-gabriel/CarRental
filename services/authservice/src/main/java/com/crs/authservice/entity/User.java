package com.crs.authservice.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Builder
@Table(name = "\"user\"")
public class User  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
     private  String password;
     private  String fullName;
     private String email;
     private boolean isEnabled;
     private boolean isVerified;
     private  LocalDate createdAt;
     private  LocalDateTime deletedAt;
     private LocalDateTime updatedAt;
     private boolean isPasswordResetRequired;
     @Column(name = "temporary_password_expires_at")
     private  LocalDateTime tempPasswordExpiresAt;

    private Long companyId;
    private Long outletId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id")
    private Role  role;

    public void enableUser() {
        this.isEnabled = true;
    }

    public void removePasswordResetFlag(){
        isPasswordResetRequired = false;
    }

}
