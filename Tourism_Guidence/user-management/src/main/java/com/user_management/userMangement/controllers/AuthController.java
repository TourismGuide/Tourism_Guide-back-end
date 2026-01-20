package com.user_management.userMangement.controllers;

import com.user_management.userMangement.DTO.AuthResponse;
import com.user_management.userMangement.DTO.GoogleUserDTO;
import com.user_management.userMangement.DTO.LoginRequest;
import com.user_management.userMangement.exception.NotFoundException;
import com.user_management.userMangement.services.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return authService.loginWithEmail(req);
    }

    @PostMapping("/google")
    public AuthResponse google(@RequestBody GoogleUserDTO dto) {
        return authService.googleLogin(dto);
    }

    @PutMapping("/resetPassword")
    public String reset_password(@RequestBody LoginRequest req) {
        return authService.resetPassword(req);
    }

    @PostMapping("/forgetPassword")
    public ResponseEntity<?> forgetPassword(@RequestParam String email) {
        try {
            String msg = authService.forgetPassword(email);
            return ResponseEntity.ok(msg);

        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong: " + e.getMessage());
        }
    }

    @DeleteMapping("/removeUser")
    public AuthResponse RemoveUsers(@RequestParam Long user_id) {
        try{
            return authService.removeUser(user_id);
        }catch(Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

}
