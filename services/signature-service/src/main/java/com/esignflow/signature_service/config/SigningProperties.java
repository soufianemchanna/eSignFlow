package com.esignflow.signature_service.config;


import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "esignflow.signing")
public record SigningProperties(
        @NotNull Duration tokenTtl,
        @NotNull String baseUrl
        ) {
}
