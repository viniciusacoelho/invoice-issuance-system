package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class InvoiceMapper {

    public Invoice fromInvoiceRequestDtoToEntity(InvoiceRequestDto invoiceRequestDto) {
        return Invoice.builder()
                .status(InvoiceStatus.OPEN)
                .customerId(invoiceRequestDto.customerId())
                .totalPrice(BigDecimal.ZERO)
                .userId(invoiceRequestDto.userId())
                .createdAt(LocalDateTime.now())
                .build();
    }

}
