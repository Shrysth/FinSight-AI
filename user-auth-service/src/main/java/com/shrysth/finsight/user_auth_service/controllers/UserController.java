package com.shrysth.finsight.user_auth_service.controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shrysth.finsight.user_auth_service.dtos.LoginRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.RegisterRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UpdateProfileRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UserResponseDTO;
import com.shrysth.finsight.user_auth_service.services.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerDTO) {
        UserResponseDTO createdUser = userService.register(registerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String,String>> login(@Valid @RequestBody LoginRequestDTO loginDTO) {
        String token = userService.login(loginDTO);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>> logout(
            @RequestHeader("Authorization") String authHeader) {
        userService.logout(authHeader);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/validate")
    public ResponseEntity<Map<String,Object>> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> result = userService.validateToken(authHeader);
        boolean valid = (boolean) result.getOrDefault("valid", false);
        return valid ? ResponseEntity.ok(result) : ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserResponseDTO> getProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponseDTO> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequestDTO updateDTO) {
        return ResponseEntity.ok(userService.updateProfile(authentication.getName(), updateDTO));
    }
}