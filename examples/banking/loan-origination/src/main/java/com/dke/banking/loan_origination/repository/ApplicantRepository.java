package com.dke.banking.loan_origination.repository;

import com.dke.banking.loan_origination.domain.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantRepository extends JpaRepository<Applicant, String> {
}
