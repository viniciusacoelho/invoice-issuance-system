package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class InvoiceMapper {

    public Invoice fromInvoiceRequestDtoToEntity(InvoiceRequestDTO invoiceRequestDTO) {
        return Invoice.builder()
                .status(InvoiceStatus.OPEN)
                .customerId(invoiceRequestDTO.customerId())
                .totalPrice(BigDecimal.ZERO)
                .userId(invoiceRequestDTO.userId())
                .createdAt(LocalDateTime.now())
                .build();
    }

}
