package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Role;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record UserResponseDto(

        Long id,

        String name,

        String email,

        String username,

        List<Role> roles,

        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate birthDate,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
