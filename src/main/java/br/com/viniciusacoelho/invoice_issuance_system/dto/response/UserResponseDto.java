package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record UserResponseDto(

        Long id,

        String name,

        String email,

        String username,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate birthDate,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
