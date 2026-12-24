package br.com.viniciusacoelho.invoice_issuance_system.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserRequestDto(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 3, max = 50, message = "O nome deve ter entre {min} e {max} caracteres.")
        String name,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Size(min = 3, max = 50, message = "O e-mail deve ter entre {min} e {max} caracteres.")
        @Email(message = "O e-mail deve ser válido.")
        String email,

        @NotBlank(message = "O usuário é obrigatório.")
        @Size(min = 3, max = 50, message = "O usuário deve ter entre {min} e {max} caracteres.")
        String username,

        @NotNull(message = "A data de nascimento é obrigatória.")
        @PastOrPresent(message = "A data deve estar no passado ou presente.")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate birthDate,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 50, message = "A senha deve ter entre {min} e {max} caracteres.")
        String password

) {

}
