package com.dke.retail.loyalty_program.repository;

import com.dke.retail.loyalty_program.domain.LedgerEntry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, String> {

    Optional<LedgerEntry> findByIdempotencyKey(String idempotencyKey);

    List<LedgerEntry> findByMemberIdOrderByCreatedAtAsc(String memberId);
}
