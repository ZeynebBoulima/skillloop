package com.skillloop.session_service.event;

import com.skillloop.session_service.config.RabbitConfig;
import com.skillloop.session_service.service.SuspensionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class UtilisateurSuspenduListener {

    private static final Pattern UTILISATEUR_ID =
            Pattern.compile("\"utilisateurId\"\\s*:\\s*\"([^\"]+)\"");

    private final SuspensionService suspensionService;

    @RabbitListener(queues = RabbitConfig.QUEUE_UTILISATEUR_SUSPENDU)
    public void recevoir(Message message) {
        String json = new String(message.getBody(), StandardCharsets.UTF_8);
        Matcher m = UTILISATEUR_ID.matcher(json);
        if (!m.find()) {
            // Message mal formé : on l'ignore pour ne pas bloquer la file
            log.warn("UtilisateurSuspendu ignoré, utilisateurId manquant : {}", json);
            return;
        }
        String utilisateurId = m.group(1);
        int nombre = suspensionService.annulerSeancesAVenir(utilisateurId);
        log.info("UtilisateurSuspendu reçu : {} séance(s) annulée(s) pour {}", nombre, utilisateurId);
    }
}