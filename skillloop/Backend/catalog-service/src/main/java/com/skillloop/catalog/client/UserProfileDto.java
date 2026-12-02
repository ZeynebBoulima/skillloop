package com.skillloop.catalog.client;


public record UserProfileDto(String status) {

    public boolean active() {
        return status == null || "ACTIVE".equalsIgnoreCase(status);
    }
}
