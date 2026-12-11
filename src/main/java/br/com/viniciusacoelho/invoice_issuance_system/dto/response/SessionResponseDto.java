package br.com.viniciusacoelho.invoice_issuance_system.dto.response;

import lombok.Builder;

@Builder
public record SessionResponseDto(String login, String token) {

}
