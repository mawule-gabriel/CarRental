package com.crs.authservice.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Setter
@Getter
@Entity
@NoArgsConstructor
@Table(name="\"role\"")
public class Role {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    private String  name;

    @JsonIgnore
    @OneToMany(mappedBy = "role")
    private final Set<User> users= new HashSet<>();


    public Role(String name) {
        this.name = name;
    }
}
