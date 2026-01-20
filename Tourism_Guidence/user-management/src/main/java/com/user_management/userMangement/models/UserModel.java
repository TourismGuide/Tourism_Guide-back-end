package com.user_management.userMangement.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userid;
    @Column(unique = true, nullable = false)
    private String email;
    private String name;
    private String role = "USER";
    private String passwordHash;
    private String provider;
}