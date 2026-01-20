package com.user_management.userMangement.repo;


import com.user_management.userMangement.models.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<UserModel, Long> {
    UserModel findByEmail(String email);
}
