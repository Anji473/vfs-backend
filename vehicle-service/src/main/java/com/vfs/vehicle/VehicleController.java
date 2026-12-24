package com.vfs.vehicle;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.*;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
	private final VehicleRepository repo;

	public VehicleController(VehicleRepository r) {
		repo = r;
	}

	@GetMapping
	public List<Vehicle> list() {
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<Vehicle> get(@PathVariable Long id) {
		return repo.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Vehicle e, JwtAuthenticationToken auth) {
		if (!auth.getToken().getClaimAsString("role").equals("CUSTOMER"))
			return ResponseEntity.status(403).build();
		return ResponseEntity.status(201).body(repo.save(e));
	}
}
