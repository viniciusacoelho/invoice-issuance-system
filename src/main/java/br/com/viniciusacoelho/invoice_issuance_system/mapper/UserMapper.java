package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.UserResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Role;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class UserMapper {

    public User fromUserRequestDtoToEntity(UserRequestDto userRequestDto) {
        return User.builder()
                .name(userRequestDto.name())
                .email(userRequestDto.email().toLowerCase().trim())
                .username(userRequestDto.username().toLowerCase().trim())
                .birthDate(userRequestDto.birthDate())
                .createdAt(LocalDateTime.now())
//                .roles(List.of(Role.USER))
                .roles(List.of(Role.ADMIN))
                .build();
    }

    public List<UserResponseDto> fromUserToUserResponseDto(List<User> users) {
        return users.stream()
                .map(this::fromUserToUserResponseDto)
                .toList();
    }

    private UserResponseDto fromUserToUserResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .username(user.getUsername())
                .roles(user.getRoles())
                .birthDate(user.getBirthDate())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public User fromUserUpdateRequestDtoToEntity(UserUpdateRequestDto userUpdateRequestDto, User user) {
        user.setName(userUpdateRequestDto.name());
        user.setEmail(userUpdateRequestDto.email());
        user.setUsername(userUpdateRequestDto.username());
        user.setBirthDate(userUpdateRequestDto.birthDate());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }

}
