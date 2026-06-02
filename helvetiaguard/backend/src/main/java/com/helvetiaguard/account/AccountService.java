package com.helvetiaguard.account;

import com.helvetiaguard.customer.Customer;
import com.helvetiaguard.customer.CustomerService;
import com.helvetiaguard.exception.ConflictException;
import com.helvetiaguard.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    @Transactional(readOnly = true)
    public List<AccountDto.Response> findAll() {
        return accountRepository.findAll().stream().map(AccountDto.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public AccountDto.Response findById(Long id) {
        return AccountDto.Response.from(getOrThrow(id));
    }

    @Transactional
    public AccountDto.Response create(AccountDto.CreateRequest req) {
        if (accountRepository.existsByIbanLikeReference(req.ibanLikeReference())) {
            throw new ConflictException("Account with IBAN '" + req.ibanLikeReference() + "' already exists");
        }
        Customer customer = customerService.getOrThrow(req.customerId());
        BigDecimal balance = req.initialBalance() != null ? req.initialBalance() : BigDecimal.ZERO;
        Account account = Account.builder()
            .customer(customer)
            .ibanLikeReference(req.ibanLikeReference().toUpperCase())
            .currency(req.currency())
            .balance(balance)
            .status(Account.Status.ACTIVE)
            .build();
        return AccountDto.Response.from(accountRepository.save(account));
    }

    public Account getOrThrow(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Account not found: " + id));
    }
}
