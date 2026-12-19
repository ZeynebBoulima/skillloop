package com.skillloop.session_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "skillloop.events";
    public static final String QUEUE_UTILISATEUR_SUSPENDU = "session.utilisateur-suspendu";
    public static final String CLE_UTILISATEUR_SUSPENDU = "utilisateur.suspendu";

    @Bean
    public TopicExchange evenementsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // La « boîte aux lettres » de Session pour les suspensions
    @Bean
    public Queue fileUtilisateurSuspendu() {
        return QueueBuilder.durable(QUEUE_UTILISATEUR_SUSPENDU).build();
    }

    @Bean
    public Binding liaisonUtilisateurSuspendu(Queue fileUtilisateurSuspendu,
                                              TopicExchange evenementsExchange) {
        return BindingBuilder.bind(fileUtilisateurSuspendu)
                .to(evenementsExchange)
                .with(CLE_UTILISATEUR_SUSPENDU);
    }
}