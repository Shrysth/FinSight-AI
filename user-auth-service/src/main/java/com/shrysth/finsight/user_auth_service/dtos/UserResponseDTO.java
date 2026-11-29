package com.shrysth.finsight.user_auth_service.dtos;

import com.shrysth.finsight.user_auth_service.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserResponseDTO {
    private String id;
    private String username;
    private String email;
    private Role role;
}