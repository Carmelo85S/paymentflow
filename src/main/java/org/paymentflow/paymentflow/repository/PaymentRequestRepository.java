package org.paymentflow.paymentflow.repository;

import org.paymentflow.paymentflow.model.PaymentRequest;
import org.paymentflow.paymentflow.model.PaymentRequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long> {
    List<PaymentRequest> findByCreatedById(Long adminId);

    List<PaymentRequest> findByReceiverId(Long receiverId);

    @Query("""
                SELECT pr
                FROM PaymentRequest pr
                JOIN FETCH pr.receiver
                WHERE pr.createdBy.id = :adminId
            """)
    List<PaymentRequest> findByCreatedByIdWithReceiver(
            @Param("adminId") Long adminId
    );

    @Query("""
            SELECT pr
            FROM PaymentRequest pr
            JOIN FETCH pr.receiver
            WHERE pr.id = :id
            """)
    Optional<PaymentRequest> findByIdWithReceiver(@Param("id") Long id);

    List<PaymentRequest> findByStatusAndDueDateLessThanEqual(
            PaymentRequestStatus status,
            LocalDate date
    );

    @Query("""
        SELECT pr
        FROM PaymentRequest pr
        JOIN FETCH pr.receiver
        JOIN FETCH pr.createdBy
        WHERE pr.receiver.id = :receiverId
        """)
    List<PaymentRequest> findByReceiverIdWithUsers(
            @Param("receiverId") Long receiverId
    );

}


