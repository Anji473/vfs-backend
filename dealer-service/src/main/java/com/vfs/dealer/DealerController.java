package com.vfs.dealer;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.*;

@RestController
@RequestMapping("/api/dealers")
public class DealerController {
	private final DealerRepository repo;

	public DealerController(DealerRepository r) {
		repo = r;
	}

	@GetMapping
	public List<Dealer> list() {
		return repo.findAll();
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Dealer e, JwtAuthenticationToken auth) {
		if (!auth.getToken().getClaimAsString("role").equals("CUSTOMER"))
			return ResponseEntity.status(403).build();
		return ResponseEntity.status(201).body(repo.save(e));
	}
}
