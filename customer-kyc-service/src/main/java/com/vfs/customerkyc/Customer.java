package com.vfs.customerkyc;

import jakarta.persistence.*;

@Entity
public class Customer {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	public String fullName;
	public String kycStatus = "PENDING";
}
