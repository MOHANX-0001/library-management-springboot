package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.model.Transaction;
import com.library.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * GET /api/transactions
     * STUDENT → their own transactions only
     * ADMIN   → all transactions
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactions(
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<Transaction> transactions = isAdmin
                ? transactionService.getAllTransactions()
                : transactionService.getMyTransactions(userDetails.getUsername());

        return ResponseEntity.ok(ApiResponse.ok("Transactions fetched", transactions));
    }

    /**
     * GET /api/transactions/all
     * ADMIN only — explicit all-transactions endpoint
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Transaction>>> getAllTransactions() {
        return ResponseEntity.ok(
                ApiResponse.ok("All transactions", transactionService.getAllTransactions()));
    }
}
