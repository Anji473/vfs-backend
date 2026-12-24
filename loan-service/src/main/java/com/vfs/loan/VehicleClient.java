package com.vfs.loan;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@FeignClient(name = "vehicle-service")
interface VehicleClient {
	@GetMapping("/api/vehicles/{id}")
	VehicleDto get(@PathVariable("id") Long id);

	record VehicleDto(Long id, BigDecimal price, boolean available, long priceVersion) {
	}
}
