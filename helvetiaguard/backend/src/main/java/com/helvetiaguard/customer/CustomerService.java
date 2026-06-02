package com.helvetiaguard.customer;

import com.helvetiaguard.exception.ConflictException;
import com.helvetiaguard.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public List<CustomerDto.Response> findAll() {
        return customerRepository.findAll().stream().map(CustomerDto.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerDto.Response findById(Long id) {
        return CustomerDto.Response.from(getOrThrow(id));
    }

    @Transactional
    public CustomerDto.Response create(CustomerDto.CreateRequest req) {
        if (customerRepository.existsByExternalReference(req.externalReference())) {
            throw new ConflictException("Customer with reference '" + req.externalReference() + "' already exists");
        }
        Customer customer = Customer.builder()
            .externalReference(req.externalReference())
            .fullName(req.fullName())
            .country(req.country().toUpperCase())
            .riskProfile(req.riskProfile())
            .build();
        return CustomerDto.Response.from(customerRepository.save(customer));
    }

    public Customer getOrThrow(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }
}
