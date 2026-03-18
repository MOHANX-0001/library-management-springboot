package com.library.service;

import com.library.model.Transaction;
import com.library.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    // Admin: all transactions
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc();
    }

    // Student: only their own transactions
    public List<Transaction> getMyTransactions(String username) {
        return transactionRepository.findByUsernameOrderByTransactionDateDesc(username);
    }
}
