package com.loanproject.global.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jwt")
public record JwtProperties(String secret, String issuer, Duration accessTokenExpiration) {

    @Override
    public String toString() {
        return "JwtProperties[secret=****, issuer=" + issuer
                + ", accessTokenExpiration=" + accessTokenExpiration + "]";
    }
}
