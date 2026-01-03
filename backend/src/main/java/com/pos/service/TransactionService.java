package com.pos.service;

import com.pos.model.*;
import com.pos.repository.ProductRepository;
import com.pos.repository.TransactionRepository;
import com.pos.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private BillService billService;

    @Transactional
    public Transaction createTransaction(Transaction transaction, List<TransactionItem> items, String email, String phone) {
        // Calculate total
        BigDecimal total = items.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        transaction.setTotalAmount(total);
        
        // Update product stock
        for (TransactionItem item : items) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
            
            item.setUnitPrice(product.getPrice());
            item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            item.setTransaction(transaction);
        }
        
        transaction.setItems(items);
        Transaction savedTransaction = transactionRepository.save(transaction);
        // Flush to ensure everything is persisted before returning
        entityManager.flush();
        // Fetch again to ensure all relationships are loaded
        Transaction finalTransaction = transactionRepository.findById(savedTransaction.getId())
                .orElse(savedTransaction);
        
        // Send bill via email or SMS if provided
        System.out.println("========================================");
        System.out.println("TRANSACTION SERVICE - Checking for bill sending");
        System.out.println("Email provided: " + (email != null && !email.trim().isEmpty() ? email : "NO"));
        System.out.println("Phone provided: " + (phone != null && !phone.trim().isEmpty() ? phone : "NO"));
        System.out.println("========================================");
        
        if ((email != null && !email.trim().isEmpty()) || (phone != null && !phone.trim().isEmpty())) {
            try {
                System.out.println("Calling billService.sendBill()...");
                billService.sendBill(finalTransaction, email, phone);
                System.out.println("billService.sendBill() completed");
            } catch (Exception e) {
                // Log error but don't fail the transaction
                System.err.println("========================================");
                System.err.println("ERROR SENDING BILL");
                System.err.println("========================================");
                System.err.println("Error: " + e.getMessage());
                System.err.println("Error Type: " + e.getClass().getName());
                e.printStackTrace();
                System.err.println("========================================");
            }
        } else {
            System.out.println("No email or phone provided - skipping bill send");
        }
        
        return finalTransaction;
    }
    
    // Overloaded method for backward compatibility
    @Transactional
    public Transaction createTransaction(Transaction transaction, List<TransactionItem> items) {
        return createTransaction(transaction, items, null, null);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByCashier(Long cashierId) {
        return transactionRepository.findByCashierId(cashierId);
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }
}

