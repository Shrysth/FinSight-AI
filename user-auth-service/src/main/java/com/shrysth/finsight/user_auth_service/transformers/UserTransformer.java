package com.shrysth.finsight.user_auth_service.transformers;

import java.time.LocalDateTime;

import com.shrysth.finsight.user_auth_service.dtos.UserDTO;
import com.shrysth.finsight.user_auth_service.entities.User;

public class UserTransformer {

    public User userDTOToUser(UserDTO userDTO) {
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword());
        user.setEmail(userDTO.getEmail());
        user.setCreatedAt(LocalDateTime.now());
        user.setRole("USER");
        return user;
    }
}
