package com.vfs.loan;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
	private final LoanRepository repo;
	private final VehicleClient vehicles;

	LoanController(LoanRepository r, VehicleClient v) {
		repo = r;
		vehicles = v;
	}

	public record CreateLoan(Long vehicleId, BigDecimal downPayment, int tenureMonths, long priceVersion) {
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody CreateLoan req, JwtAuthenticationToken auth) {
		if (req.vehicleId() == null || req.downPayment() == null || req.downPayment().signum() < 0
				|| req.tenureMonths() < 6 || req.tenureMonths() > 84)
			return ResponseEntity.badRequest().body("Invalid terms");
		VehicleClient.VehicleDto v = vehicles.get(req.vehicleId());
		if (!v.available() || v.priceVersion() != req.priceVersion())
			return ResponseEntity.status(409).body("Vehicle unavailable or price changed");
		BigDecimal amount = v.price().subtract(req.downPayment());
		if (amount.signum() <= 0)
			return ResponseEntity.badRequest().body("Down payment must be less than price");
		Loan loan = new Loan();
		loan.customerUserId = Long.valueOf(auth.getToken().getSubject());
		loan.vehicleId = v.id();
		loan.vehiclePriceVersion = v.priceVersion();
		loan.amount = amount;
		loan.downPayment = req.downPayment();
		loan.tenureMonths = req.tenureMonths();
		return ResponseEntity.status(201).body(repo.save(loan));
	}

	@GetMapping
	public List<Loan> mine(JwtAuthenticationToken auth) {
		return repo.findByCustomerUserId(Long.valueOf(auth.getToken().getSubject()));
	}

	@PostMapping("/{id}/submit")
	public ResponseEntity<?> submit(@PathVariable Long id, JwtAuthenticationToken auth) {
		Loan l = repo.findById(id).orElse(null);
		if (l == null)
			return ResponseEntity.notFound().build();
		if (!l.customerUserId.equals(Long.valueOf(auth.getToken().getSubject())))
			return ResponseEntity.status(403).build();
		if (!"DRAFT".equals(l.status))
			return ResponseEntity.status(409).body("Invalid state");
		var v = vehicles.get(l.vehicleId);
		if (!v.available() || v.priceVersion() != l.vehiclePriceVersion)
			return ResponseEntity.status(409).body("Vehicle changed");
		l.status = "KYC_PENDING";
		return ResponseEntity.accepted().body(repo.save(l));
	}
}
