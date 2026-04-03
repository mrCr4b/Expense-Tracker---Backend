package com.expensetracker.api.security;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class SecurityConstants {
    public static final long JWT_EXPIRATION = 1000 * 60 * 180;
    public static final SecretKey JWT_SECRET =
        Keys.hmacShaKeyFor(
                System.getenv("JWT_SECRET").getBytes(StandardCharsets.UTF_8)
        );

}
