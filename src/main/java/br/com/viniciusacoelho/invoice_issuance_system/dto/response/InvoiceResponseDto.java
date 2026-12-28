package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record InvoiceResponseDto(

        Long id,

        InvoiceStatus status,

        String customerName,

        String userName,

        List<InvoiceItemResponseDto> invoiceItems,

        BigDecimal totalPrice,

        int totalQuantity,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime issuedAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
