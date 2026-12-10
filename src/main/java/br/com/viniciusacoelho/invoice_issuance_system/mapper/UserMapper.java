package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserUpdateRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Role;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class UserMapper {

    public User fromUserRequestDtoToEntity(UserRequestDTO userRequestDTO) {
        return User.builder()
                .name(userRequestDTO.name())
                .email(userRequestDTO.email().toLowerCase().trim())
                .username(userRequestDTO.username().toLowerCase().trim())
                .birthDate(userRequestDTO.birthDate())
                .createdAt(LocalDateTime.now())
                .roles(List.of(Role.USER))
//                .roles(List.of(Role.ADMIN))
                .build();
    }

    public User fromUserUpdateRequestDtoToEntity(UserUpdateRequestDTO userUpdateRequestDTO, User user) {
        user.setName(userUpdateRequestDTO.name());
        user.setEmail(userUpdateRequestDTO.email());
        user.setUsername(userUpdateRequestDTO.username());
        user.setBirthDate(userUpdateRequestDTO.birthDate());
        return user;
    }

}
