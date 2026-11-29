package com.shrysth.finsight.user_auth_service.transformers;

import org.springframework.stereotype.Component;

import com.shrysth.finsight.user_auth_service.dtos.RegisterRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UserResponseDTO;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.enums.Role;

@Component
public class UserTransformer {

    public User registerDTOToUser(RegisterRequestDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setRole(Role.USER); // Default role assigned safely on the backend
        return user;
    }

    public UserResponseDTO userToResponseDTO(User user) {
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(user.getId());
        responseDTO.setUsername(user.getUsername());
        responseDTO.setEmail(user.getEmail());
        responseDTO.setRole(user.getRole());
        return responseDTO;
    }
}