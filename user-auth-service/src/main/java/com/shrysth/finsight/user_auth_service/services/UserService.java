package com.shrysth.finsight.user_auth_service.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shrysth.finsight.user_auth_service.dtos.UserDTO;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.repositories.UserRepository;
import com.shrysth.finsight.user_auth_service.transformers.UserTransformer;

@Service 
public class UserService {

    @Autowired 
    private UserTransformer userTransformer;

    @Autowired 
    private UserRepository userRepository;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    public ResponseEntity<String> login(UserDTO user) {
        
        User userDTO = userTransformer.userDTOToUser(user);
        Optional<User> existingUser = userRepository.findByUsername(userDTO.getUsername());
        if(existingUser.isEmpty()){
            return new ResponseEntity<>("User Not Found",HttpStatus.NOT_FOUND);
        }

        User dbUser = existingUser.get();

        if (!passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            return new ResponseEntity<>("Invalid Password", HttpStatus.UNAUTHORIZED);
        }

        return new ResponseEntity<>("Login Successful", HttpStatus.OK);

    }

    public ResponseEntity<String> register(UserDTO userDTO) {
        User user=userTransformer.userDTOToUser(userDTO);

        return new ResponseEntity<>("User Registered Successfully",HttpStatus.CREATED);
    }
    
}
