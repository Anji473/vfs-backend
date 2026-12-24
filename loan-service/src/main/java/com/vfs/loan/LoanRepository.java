package com.vfs.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

interface LoanRepository extends JpaRepository<Loan, Long> {
	List<Loan> findByCustomerUserId(Long id);
}
