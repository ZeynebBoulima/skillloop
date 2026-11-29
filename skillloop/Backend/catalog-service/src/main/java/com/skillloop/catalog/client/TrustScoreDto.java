package com.skillloop.catalog.client;

import com.fasterxml.jackson.annotation.JsonAlias;


public record TrustScoreDto(@JsonAlias({"value", "trustScore"}) Double score) {
}
