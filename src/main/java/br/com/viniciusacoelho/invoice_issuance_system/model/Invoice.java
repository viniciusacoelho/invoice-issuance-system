package br.com.viniciusacoelho.invoice_issuance_system.model;

import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "invoices")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private long sequentialNumber;

    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private InvoiceStatus status;

    @Column(nullable = false)
    private Long userId;

    // TODO: Check why it isn't working (it is adding the product_id to the products, not to the invoices).
//    @OneToMany(cascade = CascadeType.ALL)
//    @JoinColumn(name = "product_id")
    @Column(nullable = false)
    @ManyToMany
    private List<InvoiceItem> invoiceItems;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private Long customerId;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime issuedAt;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime updatedAt;

}
