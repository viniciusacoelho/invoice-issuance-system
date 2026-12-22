package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Category;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record ProductResponseDto(

        Long id,

        String name,

        String description,

        BigDecimal price,

        Integer stock,

        Category category,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
