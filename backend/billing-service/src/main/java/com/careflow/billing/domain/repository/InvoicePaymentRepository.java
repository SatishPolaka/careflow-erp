package com.careflow.billing.domain.repository;

import com.careflow.billing.domain.entity.InvoicePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface InvoicePaymentRepository extends JpaRepository<InvoicePayment, Long> {
    List<InvoicePayment> findByInvoiceIdOrderByCreatedAtDesc(Long invoiceId);

    @Query(value = "SELECT billing_mgmt.next_payment_receipt()", nativeQuery = true)
    String nextPaymentReceiptNumber();
}