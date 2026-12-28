package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record InvoiceItemResponseDto(

        Long id,

        String name,

        BigDecimal price,

        int quantity,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
