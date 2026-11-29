package com.shrysth.finsight.user_auth_service.services;

import java.time.Instant;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shrysth.finsight.user_auth_service.dtos.LoginRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.RegisterRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UpdateProfileRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UserResponseDTO;
import com.shrysth.finsight.user_auth_service.entities.RevokedToken;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.exceptions.InvalidCredentialsException;
import com.shrysth.finsight.user_auth_service.exceptions.UserAlreadyExistsException;
import com.shrysth.finsight.user_auth_service.repositories.RevokedTokenRepository;
import com.shrysth.finsight.user_auth_service.repositories.UserRepository;
import com.shrysth.finsight.user_auth_service.transformers.UserTransformer;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserTransformer userTransformer;
    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserResponseDTO register(RegisterRequestDTO registerDTO) {
        if (userRepository.existsByUsername(registerDTO.getUsername())) {
            throw new UserAlreadyExistsException("Username is already taken");
        }
        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new UserAlreadyExistsException("Email is already registered");
        }

        User user = userTransformer.registerDTOToUser(registerDTO);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));

        User savedUser = userRepository.save(user);
        return userTransformer.userToResponseDTO(savedUser);
    }

    public String login(LoginRequestDTO loginDTO) {
        User dbUser = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(loginDTO.getPassword(), dbUser.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return jwtService.generateToken(dbUser);
    }

    public void logout(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String jti = jwtService.extractJti(token);
            Instant expiresAt = jwtService.extractExpirationInstant(token);

            if (jti != null && !revokedTokenRepository.existsByJti(jti)) {
                revokedTokenRepository.save(new RevokedToken(jti, expiresAt));
            }
        }
    }

    public Map<String, Object> validateToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Map.of("valid", false);
        }
        try {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            String jti = jwtService.extractJti(token);
            String userId = jwtService.extractUserId(token);
            String role = jwtService.extractRole(token);

            boolean isRevoked = (jti != null && revokedTokenRepository.existsByJti(jti));
            boolean isValid = !isRevoked && jwtService.isTokenValid(token, username);

            if (!isValid) {
                return Map.of("valid", false);
            }
            return Map.of(
                    "valid", true,
                    "userId", userId,
                    "username", username,
                    "role", role
            );
        } catch (Exception e) {
            return Map.of("valid", false);
        }
    }

    public UserResponseDTO getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        return userTransformer.userToResponseDTO(user);
    }

    public UserResponseDTO updateProfile(String username, UpdateProfileRequestDTO updateDTO) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        if (updateDTO.getFullName() != null && !updateDTO.getFullName().isBlank()) {
            user.setFullName(updateDTO.getFullName());
        }
        if (updateDTO.getAnnualSalary() != null) {
            user.setAnnualSalary(updateDTO.getAnnualSalary());
        }
        if (updateDTO.getPreferredTaxRegime() != null) {
            user.setPreferredTaxRegime(updateDTO.getPreferredTaxRegime());
        }
        if (updateDTO.getAgeGroup() != null) {
            user.setAgeGroup(updateDTO.getAgeGroup());
        }

        User updatedUser = userRepository.save(user);
        return userTransformer.userToResponseDTO(updatedUser);
    }
}