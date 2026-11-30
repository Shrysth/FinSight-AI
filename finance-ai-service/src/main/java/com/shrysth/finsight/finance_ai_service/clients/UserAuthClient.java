package com.shrysth.finsight.finance_ai_service.clients;

import com.shrysth.finsight.finance_ai_service.dtos.UserProfileDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "user-auth-service")
public interface UserAuthClient {

    @GetMapping("/api/users/profile")
    UserProfileDTO getCurrentUserProfile();
}