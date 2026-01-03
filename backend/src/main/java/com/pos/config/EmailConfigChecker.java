package com.pos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class EmailConfigChecker implements CommandLineRunner {
    
    @Value("${spring.mail.username:}")
    private String mailUsername;
    
    @Value("${spring.mail.host:}")
    private String mailHost;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n========================================");
        System.out.println("EMAIL CONFIGURATION CHECK");
        System.out.println("========================================");
        
        if (mailHost == null || mailHost.isEmpty()) {
            System.out.println("❌ Email host not configured");
            System.out.println("   Set spring.mail.host in application.properties");
        } else {
            System.out.println("✓ Email host: " + mailHost);
        }
        
        if (mailUsername == null || mailUsername.isEmpty() || 
            mailUsername.equals("your-email@gmail.com")) {
            System.out.println("❌ Email username not configured");
            System.out.println("   Current value: " + (mailUsername.isEmpty() ? "(empty)" : mailUsername));
            System.out.println("   Update spring.mail.username in application.properties");
            System.out.println("   Use your actual Gmail address");
        } else {
            System.out.println("✓ Email username: " + mailUsername);
        }
        
        System.out.println("========================================");
        System.out.println("To configure email:");
        System.out.println("1. Get Gmail App Password from:");
        System.out.println("   https://myaccount.google.com/apppasswords");
        System.out.println("2. Update application.properties:");
        System.out.println("   spring.mail.username=your-email@gmail.com");
        System.out.println("   spring.mail.password=your-app-password");
        System.out.println("3. Restart the application");
        System.out.println("========================================");
        System.out.println();
    }
}

