package com.skillloop.assessment_service.client;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SkillCatalogGateway {

    private final SkillCatalogClient client;

    @Value("${app.catalog.check-enabled:true}")
    private boolean checkEnabled;

    public void requireSkillExists(UUID skillId) {
        if (!checkEnabled) {
            return;
        }
        try {
            client.getSkill(skillId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compétence inconnue dans le catalogue");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Skill Catalog est indisponible, réessayez plus tard");
        }
    }
}