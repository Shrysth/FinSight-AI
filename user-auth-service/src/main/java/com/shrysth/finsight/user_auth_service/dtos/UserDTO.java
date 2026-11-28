package com.shrysth.finsight.user_auth_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor 
@AllArgsConstructor 
@Getter 
@Setter 
public class UserDTO {
    private String username;
    private String email;
    private String password;
    private String role;
}
