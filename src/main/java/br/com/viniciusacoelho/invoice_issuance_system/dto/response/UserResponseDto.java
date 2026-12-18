package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record UserResponseDto(Long id, String name, String email, String username, LocalDate birthDate, LocalDateTime createdAt) {

}
