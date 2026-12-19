package com.skillloop.session_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JitsiService {

    private final String baseUrl;

    public JitsiService(@Value("${skillloop.jitsi.base-url}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    // Une salle unique par séance, avec un nom impossible à deviner
    public String creerLien() {
        return baseUrl + "/skillloop-" + UUID.randomUUID();
    }
}