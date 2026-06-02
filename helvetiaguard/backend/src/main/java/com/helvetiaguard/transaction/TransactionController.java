package com.helvetiaguard.transaction;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "List all transactions")
    public List<TransactionDto.Response> findAll() {
        return transactionService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public TransactionDto.Response findById(@PathVariable Long id) {
        return transactionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit a new transaction (triggers risk evaluation)")
    public TransactionDto.Response create(@Valid @RequestBody TransactionDto.CreateRequest request) {
        return transactionService.create(request);
    }
}
