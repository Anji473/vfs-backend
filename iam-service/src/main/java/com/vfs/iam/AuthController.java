package com.vfs.iam;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserRepository users;
	private final String secret;
	private final int tokenTtlSeconds;
	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	AuthController(UserRepository users, @Value("${security.jwt-secret}") String secret,
			@Value("${security.jwt-ttl-seconds}") int tokenTtlSeconds) {
		if (tokenTtlSeconds <= 0 || tokenTtlSeconds > Integer.MAX_VALUE / 1000)
			throw new IllegalArgumentException("security.jwt-ttl-seconds must fit a positive browser timer in milliseconds");
		this.users = users;
		this.secret = secret;
		this.tokenTtlSeconds = tokenTtlSeconds;
	}

	public record Credentials(String email, String password) {
	}

	@PostMapping("/register")
	ResponseEntity<?> register(@RequestBody Credentials c) {
		if (c.email() == null || c.password() == null || c.password().length() < 8)
			return ResponseEntity.badRequest().body("Email and password >=8 required");
		if (users.findByEmail(c.email().toLowerCase()).isPresent())
			return ResponseEntity.status(409).body("Email exists");
		User u = new User();
		u.email = c.email().toLowerCase();
		u.passwordHash = encoder.encode(c.password());
		users.save(u);
		return ResponseEntity.status(201).body(Map.of("userId", u.id, "role", u.role));
	}

	@PostMapping("/login")
	ResponseEntity<?> login(@RequestBody Credentials c) {
		User u = users.findByEmail(c.email() == null ? "" : c.email().toLowerCase()).orElse(null);
		if (u == null || c.password() == null || !encoder.matches(c.password(), u.passwordHash))
			return ResponseEntity.status(401).body("Invalid credentials");
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder().issuer("vfs-iam").subject(u.id.toString()).issuedAt(now)
				.expiresAt(now.plusSeconds(tokenTtlSeconds)).claim("role", u.role).build();
		NimbusJwtEncoder jwt = new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(
				secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
		String token = jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
		return ResponseEntity.ok(Map.of("accessToken", token, "tokenType", "Bearer", "expiresIn", tokenTtlSeconds));
	}
}
