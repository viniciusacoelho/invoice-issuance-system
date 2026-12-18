package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import br.com.viniciusacoelho.invoice_issuance_system.model.Address;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CustomerResponseDto(Long id, String name, String email, String phone, String cpf, String cnpj, Address address, LocalDateTime createdAt) {

}
