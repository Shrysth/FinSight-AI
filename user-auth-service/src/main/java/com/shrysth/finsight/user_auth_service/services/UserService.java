package com.shrysth.finsight.user_auth_service.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shrysth.finsight.user_auth_service.dtos.LoginRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.RegisterRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UserResponseDTO;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.exceptions.InvalidCredentialsException;
import com.shrysth.finsight.user_auth_service.exceptions.UserAlreadyExistsException;
import com.shrysth.finsight.user_auth_service.repositories.UserRepository;
import com.shrysth.finsight.user_auth_service.transformers.UserTransformer;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserTransformer userTransformer;
    private final UserRepository userRepository;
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
}