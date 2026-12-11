package com.dke.retail.loyalty_program.repository;

import com.dke.retail.loyalty_program.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, String> {
}
