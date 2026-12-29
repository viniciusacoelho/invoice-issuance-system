package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.CustomerResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.exception.AlreadyExistsException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.CustomerMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;
import br.com.viniciusacoelho.invoice_issuance_system.repository.CustomerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private AddressService addressService;

    public CustomerResponseDto create(CustomerRequestDto customerRequestDto) {
        existsByEmail(customerRequestDto.email());
        existsByCpf(customerRequestDto.cpf());
        existsByCnpj(customerRequestDto.cnpj());
        Customer customer = customerMapper.fromCustomerRequestDtoToEntity(customerRequestDto);
        customer.setAddress(addressService.findByCep(customerRequestDto.cep()));
        return customerMapper.fromCustomerToCustomerResponseDto(customerRepository.save(customer));
    }

    public List<CustomerResponseDto> read() {
        hasCustomers();
        return customerMapper.fromCustomerToCustomerResponseDto(customerRepository.findAll());
    }

    public CustomerResponseDto update(Long id, CustomerUpdateRequestDto customerUpdateRequestDto) {
        Customer customer = findById(id);
        if (!customer.getEmail().equalsIgnoreCase(customerUpdateRequestDto.email())) {
            existsByEmail(customerUpdateRequestDto.email());
        }
        if (!customer.getCpf().equalsIgnoreCase(customerUpdateRequestDto.cpf())) {
            existsByCpf(customerUpdateRequestDto.cpf());
        }
        if (!customer.getCnpj().equals(customerUpdateRequestDto.cnpj())) {
            existsByCnpj(customerUpdateRequestDto.cnpj());
        }
        Customer customerUpdated = customerMapper.fromCustomerUpdateRequestDtoToEntity(customerUpdateRequestDto, customer);
        customerUpdated.setAddress(addressService.findByCep(customerUpdateRequestDto.cep()));
        return customerMapper.fromCustomerToCustomerResponseDto(customerRepository.save(customer));
    }

    public void delete(Long id) {
        hasCustomer(id);
        customerRepository.deleteById(id);
    }

    protected Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente"));
    }

    private void existsByEmail(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new AlreadyExistsException("E-mail");
        }
    }

    private void existsByCpf(String cpf) {
        if (customerRepository.existsByCpf(cpf)) {
            throw new AlreadyExistsException("CPF");
        }
    }

    private void existsByCnpj(String cnpj) {
        if (customerRepository.existsByCnpj(cnpj)) {
            throw new AlreadyExistsException("CNPJ");
        }
    }

    private void hasCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new NotFoundException("Cliente");
        }
    }

    private void hasCustomers() {
        if (customerRepository.count() != 0) {
            throw new NotFoundException("Clientes");
        }
    }

}
