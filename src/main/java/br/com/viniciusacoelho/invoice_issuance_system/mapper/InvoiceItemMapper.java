package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceItemRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceItemResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InvoiceItemMapper {

    public InvoiceItem fromInvoiceItemRequestDtoToEntity(InvoiceItemRequestDto invoiceItemRequestDto, Invoice invoice, Product product) {
        return InvoiceItem.builder()
                .invoice(invoice)
                .product(product)
                .productQuantity(invoiceItemRequestDto.productQuantity())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public List<InvoiceItemResponseDto> fromInvoiceItemToInvoiceItemResponseDto(List<InvoiceItem> invoiceItems) {
        return invoiceItems.stream()
                .map(this::fromInvoiceItemToInvoiceItemResponseDto)
                .toList();
    }

    private InvoiceItemResponseDto fromInvoiceItemToInvoiceItemResponseDto(InvoiceItem invoiceItem) {
        return InvoiceItemResponseDto.builder()
                .id(invoiceItem.getId())
                .name(invoiceItem.getProduct().getName())
                .price(invoiceItem.getProduct().getPrice())
                .quantity(invoiceItem.getProductQuantity())
                .createdAt(invoiceItem.getCreatedAt())
                .updatedAt(invoiceItem.getUpdatedAt())
                .build();
    }

}
