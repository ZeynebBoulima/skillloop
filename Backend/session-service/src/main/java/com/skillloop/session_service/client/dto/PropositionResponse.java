package com.skillloop.session_service.client.dto;

public record PropositionResponse(String id, String demandeurId, String mentorId,
                                  String competence, Double score, String statut) {}