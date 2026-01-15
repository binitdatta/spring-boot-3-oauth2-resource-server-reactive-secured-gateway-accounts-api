package com.manh.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

//@Configuration
@ConfigurationProperties(prefix = "security.oauth2.multi-tenant")
public class MultiTenantIssuerProperties {
    private List<String> issuers;

    public List<String> getIssuers() {
        return issuers;
    }

    public void setIssuers(List<String> issuers) {
        this.issuers = issuers;
    }
}

