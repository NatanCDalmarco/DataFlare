package com.dataflare.identity.application;

import java.time.Instant;

public record JwtAccessToken(String value, Instant expiresAt) {
}
