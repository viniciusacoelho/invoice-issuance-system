package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.UserUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.UserResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.UserMapper;
import br.com.viniciusacoelho.invoice_issuance_system.exception.AlreadyExistsException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder encoder;

    public UserResponseDto create(UserRequestDto userRequestDto) {
        existsByEmail(userRequestDto.email());
        existsByUsername(userRequestDto.username());
        User user = userMapper.fromUserRequestDtoToEntity(userRequestDto);
        user.setPassword(encrypt(userRequestDto.password().trim()));
        return userMapper.fromUserToUserResponseDto(userRepository.save(user));
    }

    public List<UserResponseDto> read() {
        hasUsers();
        return userMapper.fromUserToUserResponseDto(userRepository.findAll());
    }

    public UserResponseDto update(Long id, UserUpdateRequestDto userUpdateRequestDto) {
        User user = findById(id);
        if (!userUpdateRequestDto.email().equalsIgnoreCase(user.getEmail())) {
            existsByEmail(userUpdateRequestDto.email());
        }
        if (!userUpdateRequestDto.username().equalsIgnoreCase(user.getUsername())) {
            existsByUsername(userUpdateRequestDto.username());
        }
        User userUpdated = userMapper.fromUserUpdateRequestDtoToEntity(userUpdateRequestDto, user);
        return userMapper.fromUserToUserResponseDto(userRepository.save(userUpdated));
    }

    public void delete(Long id) {
        hasUser(id);
        userRepository.deleteById(id);
    }

    protected User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuário"));
    }

    public List<UserResponseDto> findByName(String name) {
        return userMapper.fromUserToUserResponseDto(userRepository.findByNameContaining(name)
                .orElseThrow(() -> new NotFoundException("Usuário")));
    }

    public UserResponseDto findByEmail(String email) {
        return userMapper.fromUserToUserResponseDto(userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("E-mail")));
    }

    public UserResponseDto findByUsername(String username) {
        return userMapper.fromUserToUserResponseDto(userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Usuário")));
    }

    public Optional<User> findByUsernameLogin(String username) {
        return userRepository.findByUsername(username);
    }

    private void existsByEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new AlreadyExistsException("E-mail");
        }
    }

    private void existsByUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new AlreadyExistsException("Usuário");
        }
    }

    private void hasUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Usuário");
        }
    }

    private void hasUsers() {
        if (userRepository.count() == 0) {
            throw new NotFoundException("Usuários");
        }
    }

    private String encrypt(String password) {
        return encoder.encode(password);
    }

}
