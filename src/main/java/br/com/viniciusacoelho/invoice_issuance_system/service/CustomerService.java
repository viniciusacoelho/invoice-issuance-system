package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.CustomerUpdateRequestDTO;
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

    public Customer create(CustomerRequestDTO customerRequestDTO) {
        existsByEmail(customerRequestDTO.email());
        existsByCpf(customerRequestDTO.cpf());
        existsByCnpj(customerRequestDTO.cnpj());
        Customer customer = customerMapper.fromCustomerRequestDTOtoEntity(customerRequestDTO);
        customer.setAddress(addressService.findByCep(customerRequestDTO.cep()));
        return customerRepository.save(customer);
    }

    public List<Customer> read() {
        hasCustomers();
        return customerRepository.findAll();
    }

    public Customer update(Long id, CustomerUpdateRequestDTO customerUpdateRequestDTO) {
        Customer customer = findById(id);
        if (!customer.getEmail().equalsIgnoreCase(customerUpdateRequestDTO.email())) {
            existsByEmail(customerUpdateRequestDTO.email());
        }
        if (!customer.getCpf().equalsIgnoreCase(customerUpdateRequestDTO.cpf())) {
            existsByCpf(customerUpdateRequestDTO.cpf());
        }
        if (!customer.getCnpj().equals(customerUpdateRequestDTO.cnpj())) {
            existsByCnpj(customerUpdateRequestDTO.cnpj());
        }
        Customer customerUpdated = customerMapper.fromCustomerUpdateRequestDTOtoEntity(customerUpdateRequestDTO, customer);
        customerUpdated.setAddress(addressService.findByCep(customerUpdateRequestDTO.cep()));
        return customerRepository.save(customer);
    }

    public Customer delete(Long id) {
        hasCustomer(id);
        customerRepository.deleteById(id);
        return null;
    }

    private Customer findById(Long id) {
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
