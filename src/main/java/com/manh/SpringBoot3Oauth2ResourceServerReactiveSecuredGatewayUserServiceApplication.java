package com.manh;

import com.manh.config.MultiTenantIssuerProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MultiTenantIssuerProperties.class)
public class SpringBoot3Oauth2ResourceServerReactiveSecuredGatewayUserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBoot3Oauth2ResourceServerReactiveSecuredGatewayUserServiceApplication.class, args);
	}

}
