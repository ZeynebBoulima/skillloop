package com.skillloop.session_service.client;

import com.skillloop.session_service.client.dto.UtilisateurResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "user-service", url = "${skillloop.services.user.url}")
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UtilisateurResponse consulter(@RequestHeader("Authorization") String autorisation,
                                  @PathVariable("id") String id);
}