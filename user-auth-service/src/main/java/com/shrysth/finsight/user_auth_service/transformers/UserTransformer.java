package com.shrysth.finsight.user_auth_service.transformers;

import org.springframework.stereotype.Component;

import com.shrysth.finsight.user_auth_service.dtos.RegisterRequestDTO;
import com.shrysth.finsight.user_auth_service.dtos.UserResponseDTO;
import com.shrysth.finsight.user_auth_service.entities.User;
import com.shrysth.finsight.user_auth_service.enums.AgeGroup;
import com.shrysth.finsight.user_auth_service.enums.Role;
import com.shrysth.finsight.user_auth_service.enums.TaxRegime;

@Component
public class UserTransformer {

    public User registerDTOToUser(RegisterRequestDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setRole(Role.USER);
        user.setAnnualSalary(dto.getAnnualSalary());
        user.setPreferredTaxRegime(
                dto.getPreferredTaxRegime() != null ? dto.getPreferredTaxRegime() : TaxRegime.NEW
        );
        user.setAgeGroup(
                dto.getAgeGroup() != null ? dto.getAgeGroup() : AgeGroup.BELOW_60
        );
        return user;
    }

    public UserResponseDTO userToResponseDTO(User user) {
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setId(user.getId());
        responseDTO.setUsername(user.getUsername());
        responseDTO.setFullName(user.getFullName());
        responseDTO.setEmail(user.getEmail());
        responseDTO.setRole(user.getRole());
        responseDTO.setAnnualSalary(user.getAnnualSalary());
        responseDTO.setPreferredTaxRegime(user.getPreferredTaxRegime());
        responseDTO.setAgeGroup(user.getAgeGroup());
        return responseDTO;
    }
}