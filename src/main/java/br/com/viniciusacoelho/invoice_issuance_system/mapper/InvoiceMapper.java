package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class InvoiceMapper {

    @Autowired
    private InvoiceItemMapper invoiceItemMapper;

    public Invoice fromInvoiceRequestDtoToEntity(InvoiceRequestDto invoiceRequestDto, Customer customer, User user) {
        return Invoice.builder()
                .status(InvoiceStatus.OPEN)
                .customer(customer)
                .totalPrice(BigDecimal.ZERO)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();
    }

    public List<InvoiceResponseDto> fromInvoiceToInvoiceResponseDto(List<Invoice> invoices) {
        return invoices.stream()
                .map(this::fromInvoiceToInvoiceResponseDto)
                .toList();
    }

    public InvoiceResponseDto fromInvoiceToInvoiceResponseDto(Invoice invoice) {
        return InvoiceResponseDto.builder()
                .id(invoice.getId())
                .status(invoice.getStatus())
                .customerName(invoice.getCustomer().getName())
                .invoiceItems(invoiceItemMapper.fromInvoiceItemToInvoiceItemResponseDto(invoice.getInvoiceItems()))
                .totalPrice(invoice.getTotalPrice())
                .totalQuantity(invoice.getTotalQuantity())
                .userName(invoice.getUser().getName())
                .issuedAt(invoice.getIssuedAt())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }

}
