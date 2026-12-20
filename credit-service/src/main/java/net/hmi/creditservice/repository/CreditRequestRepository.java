package net.hmi.creditservice.repository;

import net.hmi.creditservice.entities.CreditRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, Long> {
    Optional<CreditRequest> findByReference(String reference);
    List<CreditRequest> findByCustomerSubOrderByCreatedAtDesc(String customerSub);
    List<CreditRequest> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant from, Instant to);
}
