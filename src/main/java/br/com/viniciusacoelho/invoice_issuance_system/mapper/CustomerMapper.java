package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.CustomerResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class CustomerMapper {

    public Customer fromCustomerRequestDtoToEntity(CustomerRequestDto customerRequestDto) {
        return Customer.builder()
                .name(customerRequestDto.name())
                .email(customerRequestDto.email())
                .phone(customerRequestDto.phone())
                .cpf(customerRequestDto.cpf())
                .cnpj(customerRequestDto.cnpj())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public List<CustomerResponseDto> fromCustomerToCustomerResponseDto(List<Customer> customers) {
        return customers.stream()
                .map(this::fromCustomerToCustomerResponseDto)
                .toList();
    }

    private CustomerResponseDto fromCustomerToCustomerResponseDto(Customer customer) {
        return CustomerResponseDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .cpf(customer.getCpf())
                .cnpj(customer.getCnpj())
                .address(customer.getAddress())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    public Customer fromCustomerUpdateRequestDtoToEntity(CustomerUpdateRequestDto customerUpdateRequestDto, Customer customer) {
        customer.setName(customerUpdateRequestDto.name());
        customer.setEmail(customerUpdateRequestDto.email());
        customer.setPhone(customerUpdateRequestDto.phone());
        customer.setCpf(customerUpdateRequestDto.cpf());
        customer.setCnpj(customerUpdateRequestDto.cnpj());
        customer.setUpdatedAt(LocalDateTime.now());
        return customer;
    }

}
