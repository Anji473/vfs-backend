package com.vfs.gateway;

import javax.crypto.spec.SecretKeySpec;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Configuration
class GatewaySecurity {
	@Bean
	ReactiveJwtDecoder decoder(@Value("${security.jwt-secret}") String s) {
		return NimbusReactiveJwtDecoder
				.withSecretKey(new SecretKeySpec(s.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"))
				.macAlgorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	SecurityWebFilterChain chain(ServerHttpSecurity http) {
		return http.csrf(c -> c.disable()).authorizeExchange(
				a -> a.pathMatchers("/api/auth/register", "/api/auth/login").permitAll().anyExchange().authenticated())
				.oauth2ResourceServer(o -> o.jwt(j -> {
				})).build();
	}
}
