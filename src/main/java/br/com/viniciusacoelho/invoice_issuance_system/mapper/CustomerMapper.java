package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CustomerMapper {

    public Customer fromCustomerRequestDTOtoEntity(CustomerRequestDto customerRequestDto) {
        return Customer.builder()
                .name(customerRequestDto.name())
                .email(customerRequestDto.email())
                .phone(customerRequestDto.phone())
                .cpf(customerRequestDto.cpf())
                .cnpj(customerRequestDto.cnpj())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public Customer fromCustomerUpdateRequestDTOtoEntity(CustomerUpdateRequestDto customerUpdateRequestDto, Customer customer) {
        customer.setName(customerUpdateRequestDto.name());
        customer.setEmail(customerUpdateRequestDto.email());
        customer.setPhone(customerUpdateRequestDto.phone());
        customer.setCpf(customerUpdateRequestDto.cpf());
        customer.setCnpj(customerUpdateRequestDto.cnpj());
        return customer;
    }

}
