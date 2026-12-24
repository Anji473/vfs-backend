package com.vfs.customerkyc;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
	private final CustomerRepository repo;

	public CustomerController(CustomerRepository r) {
		repo = r;
	}

	@GetMapping
	public List<Customer> list() {
		return repo.findAll();
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Customer e, JwtAuthenticationToken auth) {
		if (!auth.getToken().getClaimAsString("role").equals("CUSTOMER"))
			return ResponseEntity.status(403).build();
		return ResponseEntity.status(201).body(repo.save(e));
	}
}
