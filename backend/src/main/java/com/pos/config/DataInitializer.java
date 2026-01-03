package com.pos.config;

import com.pos.model.User;
import com.pos.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize owner user
        if (!userRepository.existsByUsername("owner")) {
            User owner = new User();
            owner.setUsername("owner");
            owner.setPassword(passwordEncoder.encode("owner123"));
            owner.setRole(User.Role.OWNER);
            owner.setEmail("owner@pos.com");
            userRepository.save(owner);
            System.out.println("Owner user created: owner/owner123");
        } else {
            // Update existing owner password to ensure it's correct
            User owner = userRepository.findByUsername("owner").orElse(null);
            if (owner != null) {
                owner.setPassword(passwordEncoder.encode("owner123"));
                userRepository.save(owner);
                System.out.println("Owner password updated");
            }
        }

        // Initialize cashier user
        if (!userRepository.existsByUsername("cashier")) {
            User cashier = new User();
            cashier.setUsername("cashier");
            cashier.setPassword(passwordEncoder.encode("cashier123"));
            cashier.setRole(User.Role.CASHIER);
            cashier.setEmail("cashier@pos.com");
            userRepository.save(cashier);
            System.out.println("Cashier user created: cashier/cashier123");
        } else {
            // Update existing cashier password to ensure it's correct
            User cashier = userRepository.findByUsername("cashier").orElse(null);
            if (cashier != null) {
                cashier.setPassword(passwordEncoder.encode("cashier123"));
                userRepository.save(cashier);
                System.out.println("Cashier password updated");
            }
        }
    }
}

