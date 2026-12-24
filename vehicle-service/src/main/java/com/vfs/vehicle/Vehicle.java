package com.vfs.vehicle;

import jakarta.persistence.*;

@Entity
public class Vehicle {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	public String make;
	public String model;
	public java.math.BigDecimal price;
	public Long dealerId;
	public boolean available = true;
	public long priceVersion = 1;
}
