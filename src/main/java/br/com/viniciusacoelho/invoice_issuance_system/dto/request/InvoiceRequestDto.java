package br.com.viniciusacoelho.invoice_issuance_system.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record InvoiceRequestDto(

        @NotNull(message = "O usuário é obrigatório.")
        Long userId,

        @NotNull(message = "O cliente é obrigatório.")
        Long customerId,

        @Valid
        @NotEmpty(message = "O produto é obrigatório.")
        List<InvoiceItemRequestDto> invoiceItemsRequestDto

) {

}
