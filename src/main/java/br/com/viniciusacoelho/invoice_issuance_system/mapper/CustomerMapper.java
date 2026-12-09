package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerUpdateRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CustomerMapper {

    public Customer fromCustomerRequestDTOtoEntity(CustomerRequestDTO customerRequestDTO) {
        return Customer.builder()
                .name(customerRequestDTO.name())
                .email(customerRequestDTO.email())
                .phone(customerRequestDTO.phone())
                .cpf(customerRequestDTO.cpf())
                .cnpj(customerRequestDTO.cnpj())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public Customer fromCustomerUpdateRequestDTOtoEntity(CustomerUpdateRequestDTO customerUpdateRequestDTO, Customer customer) {
        customer.setName(customerUpdateRequestDTO.name());
        customer.setEmail(customerUpdateRequestDTO.email());
        customer.setPhone(customerUpdateRequestDTO.phone());
        customer.setCpf(customerUpdateRequestDTO.cpf());
        customer.setCnpj(customerUpdateRequestDTO.cnpj());
        return customer;
    }

}
