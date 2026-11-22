package com.vertyll.snaptale.security;

import jakarta.validation.constraints.NotBlank;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("application.security")
record SnaptaleSecurityProperties(@NotBlank String frontendUrl) {
}
