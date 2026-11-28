package com.shrysth.finsight.user_auth_service.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shrysth.finsight.user_auth_service.dtos.UserDTO;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.services.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping("/api/users")
public class UserController {

    @Autowired 
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserDTO user) {
        return userService.register(user);
    }
    
    
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserDTO user) {
        return userService.login(user);
    }
    
}
