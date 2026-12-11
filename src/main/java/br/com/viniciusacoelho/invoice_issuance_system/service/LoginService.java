package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.config.JwtConfig;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.LoginRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.SessionResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Role;
import br.com.viniciusacoelho.invoice_issuance_system.exception.InvalidCredentialsException;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.security.JwtCreator;
import br.com.viniciusacoelho.invoice_issuance_system.security.JwtObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class LoginService {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtConfig jwtConfig;

    // TODO: Consume control (how many times the user can make login in the system)
    public SessionResponseDto login(LoginRequestDto loginRequestDto) {
        Optional<User> user = Optional.ofNullable(userService.findByUsername(loginRequestDto.username()));
        if (user.isPresent() && isPasswordMatches(loginRequestDto.password(), user.get().getPassword())) {
            return session(user.get());
        }
        throw new InvalidCredentialsException();
    }

    private boolean isPasswordMatches(String loginPassword, String userPassword) {
        return encoder.matches(loginPassword, userPassword);
    }

    private SessionResponseDto session(User user) {
        return SessionResponseDto.builder()
                .login(user.getUsername())
                .token(JwtCreator.create(jwtConfig.getPrefix(), jwtConfig.getKey(), jwtObject(user)))
                .build();
    }

    private JwtObject jwtObject(User user) {
        return JwtObject.builder()
                .subject(user.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtConfig.getExpiration()))
                .roles(convertRole(user.getRoles()))
                .build();
    }

    private static List<String> convertRole(List<Role> roles) {
        return roles.stream()
                .map(Enum::name)
                .toList();
    }

}
