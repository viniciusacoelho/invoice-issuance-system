package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceItemRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class InvoiceItemMapper {

    public InvoiceItem fromInvoiceItemRequestDtoToEntity(InvoiceItemRequestDto invoiceItemRequestDto, Long invoiceId) {
        return InvoiceItem.builder()
                .invoiceId(invoiceId)
                .productId(invoiceItemRequestDto.productId())
                .productQuantity(invoiceItemRequestDto.productQuantity())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

}
