package com.skillloop.assessment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "SKILL-CATALOG", path = "/skills")
public interface SkillCatalogClient {

    @GetMapping("/{id}")
    SkillDto getSkill(@PathVariable("id") UUID id);
}