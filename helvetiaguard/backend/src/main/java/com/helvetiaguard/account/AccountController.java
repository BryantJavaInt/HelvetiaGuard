package com.helvetiaguard.account;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "List all accounts")
    public List<AccountDto.Response> findAll() {
        return accountService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID")
    public AccountDto.Response findById(@PathVariable Long id) {
        return accountService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new account")
    public AccountDto.Response create(@Valid @RequestBody AccountDto.CreateRequest request) {
        return accountService.create(request);
    }
}
