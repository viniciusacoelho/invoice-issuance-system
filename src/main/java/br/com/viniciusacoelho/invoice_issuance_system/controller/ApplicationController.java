package br.com.viniciusacoelho.invoice_issuance_system.controller;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.LoginRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.SessionResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Address;
import br.com.viniciusacoelho.invoice_issuance_system.service.AddressService;
import br.com.viniciusacoelho.invoice_issuance_system.service.LoginService;
import br.com.viniciusacoelho.invoice_issuance_system.util.validation.Cep;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private AddressService addressService;

    @GetMapping
    public ResponseEntity<String> init() {
        return ResponseEntity.ok("Seja Bem-vindo ao Sistema de Emissão de Notas Fiscais!");
    }

    @GetMapping("/home")
    public ResponseEntity<String> home() {
        return init();
    }

    @PostMapping("/login")
    public ResponseEntity<SessionResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.accepted().body(loginService.login(loginRequestDto));
    }

// TODO:
//    @PostMapping("/logout")
//    public ResponseEntity<User> logout(@Valid @RequestBody LogoutDto logoutDto) {
//        return ResponseEntity.accepted().body(userService.logout(logoutDto));
//    }

    @GetMapping("/addresses/{cep}")
    public ResponseEntity<Address> findByCep(@Cep @PathVariable("cep") String cep) {
        return ResponseEntity.ok(addressService.findByCep(cep));
    }

    @GetMapping("/termsOfService")
    public ResponseEntity<String> termsOfService() {
        return ResponseEntity.ok("Termos de Serviço do Sistema de Emissão de Notas Fiscais.");
    }

}
