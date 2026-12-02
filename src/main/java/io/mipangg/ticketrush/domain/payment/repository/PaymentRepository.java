package io.mipangg.ticketrush.domain.payment.repository;

import io.mipangg.ticketrush.domain.payment.entity.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByTransactionId(String transactionId);

    @Query("select p from Payment p "
            + "join fetch p.reservation "
            + "where p.id = :id")
    Optional<Payment> findById(@Param("id") long id);
}
