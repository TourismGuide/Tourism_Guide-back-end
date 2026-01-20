package com.user_management.userMangement.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private Long userid;
    private String email;
    private String name;
    private String token;
}