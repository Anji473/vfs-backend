package com.vfs.dealer;

import jakarta.persistence.*;

@Entity
public class Dealer {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	public String legalName;
	public String status = "PENDING";
}
