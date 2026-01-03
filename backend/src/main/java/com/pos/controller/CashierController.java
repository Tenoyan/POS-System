package com.pos.controller;

import com.pos.model.*;
import com.pos.repository.UserRepository;
import com.pos.service.CustomerService;
import com.pos.service.ProductService;
import com.pos.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cashier")
@CrossOrigin(origins = "http://localhost:3000")
public class CashierController {
    @Autowired
    private ProductService productService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getActiveProducts() {
        return ResponseEntity.ok(productService.getActiveProducts());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/products/barcode/{barcode}")
    public ResponseEntity<Product> getProductByBarcode(@PathVariable String barcode) {
        return productService.getProductByBarcode(barcode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/customers")
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.createCustomer(customer));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @PostMapping("/transactions")
    public ResponseEntity<Transaction> createTransaction(
            @RequestBody TransactionRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        User cashier = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Cashier not found"));
        
        Transaction transaction = request.getTransaction();
        transaction.setCashier(cashier);
        List<TransactionItem> items = request.getItems();
        String email = request.getEmail();
        String phone = request.getPhone();
        
        return ResponseEntity.ok(transactionService.createTransaction(transaction, items, email, phone));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(Authentication authentication) {
        // In a real app, get cashier ID from authentication
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    public static class TransactionRequest {
        private Transaction transaction;
        private List<TransactionItem> items;
        private String email;
        private String phone;

        public Transaction getTransaction() { return transaction; }
        public void setTransaction(Transaction transaction) { this.transaction = transaction; }
        public List<TransactionItem> getItems() { return items; }
        public void setItems(List<TransactionItem> items) { this.items = items; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }
}

