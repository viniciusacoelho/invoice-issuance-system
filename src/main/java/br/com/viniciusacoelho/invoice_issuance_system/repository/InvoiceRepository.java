package br.com.viniciusacoelho.invoice_issuance_system.repository;

import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("""
            SELECT i.id, i.status, c.name, i.totalPrice, i.totalQuantity, i.issuedAt, i.createdAt, u.name
                FROM Invoice i, Customer c, User u
                WHERE c.id = i.customerId AND u.id = i.userId
                ORDER BY i.id ASC
            """)
    List<InvoiceResponseDto> findAllInvoices();

    @Query("""
            SELECT i.id, i.status, c.name, i.totalPrice, i.totalQuantity, i.issuedAt, i.createdAt, u.name
                FROM Invoice i, Customer c, User u
                WHERE c.id = i.customerId AND u.id = i.userId AND i.id = :id
                ORDER BY i.id ASC
            """)
    InvoiceResponseDto findInvoiceById(Long id);

}
