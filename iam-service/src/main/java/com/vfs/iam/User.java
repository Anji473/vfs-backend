package com.vfs.iam;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	@Column(unique = true, nullable = false)
	public String email;
	@Column(nullable = false)
	public String passwordHash;
	@Column(nullable = false)
	public String role = "CUSTOMER";
}
