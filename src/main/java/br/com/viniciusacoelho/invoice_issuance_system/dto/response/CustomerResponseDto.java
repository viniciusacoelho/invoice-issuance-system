package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import br.com.viniciusacoelho.invoice_issuance_system.model.Address;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CustomerResponseDto(

        Long id,

        String name,

        String email,

        String phone,

        String cpf,

        String cnpj,

        Address address,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime createdAt,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime updatedAt

) {

}
