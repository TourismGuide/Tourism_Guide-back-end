package com.user_management.userMangement.services;

import com.user_management.userMangement.DTO.AuthResponse;
import com.user_management.userMangement.DTO.GoogleUserDTO;
import com.user_management.userMangement.DTO.LoginRequest;
import com.user_management.userMangement.EmailSerives.EmailDTO;
import com.user_management.userMangement.EmailSerives.EmailServices;
import com.user_management.userMangement.exception.BadRequestException;
import com.user_management.userMangement.exception.NotFoundException;
import com.user_management.userMangement.exception.UnauthorizedException;
import com.user_management.userMangement.models.UserModel;
import com.user_management.userMangement.repo.UserRepo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EmailServices  emailServices;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthResponse loginWithEmail(LoginRequest req) {
        UserModel user = userRepo.findByEmail(req.getEmail());
        if (user == null) {
            throw new NotFoundException("User not found with email");
        }
        if (user.getPasswordHash() == null) {
            throw new BadRequestException("User registered with social login");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        String token = jwtService.generate(user);
        return new AuthResponse(
                user.getUserid(),
                user.getEmail(),
                user.getName(),
                token
        );
    }


    public AuthResponse googleLogin(GoogleUserDTO dto) {
        UserModel user = userRepo.findByEmail(dto.getEmail());
        if (user == null) {
            user = new UserModel();
            user.setEmail(dto.getEmail());
            user.setName(dto.getName());
            user.setProvider("GOOGLE");
            user.setRole("USER");
            userRepo.save(user);
        }
        String token = jwtService.generate(user);
        return new AuthResponse(
                user.getUserid(),
                user.getEmail(),
                user.getName(),
                token
        );
    }

    public String forgetPassword(String email) {
        UserModel user = userRepo.findByEmail(email);
        System.out.println(email);
        if (user == null) {
            throw new NotFoundException("User not found with email");
        }

        String resetLink = "http://localhost:3000/forgetpassword?email=" + email;

        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setReceiver(email);
        emailDTO.setSubject("Forget Password");

        String textBody =
                "Welcome to Forget Password\n\n" +
                        "Click the link below to reset your password:\n" +
                        resetLink;

        String htmlBody =
                "<h2>Welcome to Forget Password</h2>" +
                        "<p>Click the link below to reset your password:</p>" +
                        "<a href=\"" + resetLink + "\">Reset Password</a>";

        emailDTO.setBody(textBody);
        emailDTO.setHtmlBody(htmlBody);
        emailServices.sendEmail(emailDTO);

        return "Password reset email sent successfully";
    }


    public String resetPassword(LoginRequest req) {
        UserModel user = userRepo.findByEmail(req.getEmail());
        if (user == null) {
            throw new NotFoundException("Email not found");
        }
        String hashedPassword = passwordEncoder.encode(req.getPassword());
        user.setPasswordHash(hashedPassword);
        userRepo.save(user);
        return "Password reset successful";
    }

    public AuthResponse removeUser(Long userid) {
        UserModel user = userRepo.findById(userid).orElse(null);
        if (user == null) {
            throw new NotFoundException("User not found with id: " + userid);
        }
        userRepo.delete(user);

        EmailDTO emailDTO = new EmailDTO();
        emailDTO.setReceiver(user.getEmail());
        emailDTO.setSubject("Remove alert");
        emailDTO.setBody("Dear' " + user.getName() + ", you have been removed from system");

        emailServices.sendEmail(emailDTO);

        return (modelMapper.map(user, AuthResponse.class));

    }
}
