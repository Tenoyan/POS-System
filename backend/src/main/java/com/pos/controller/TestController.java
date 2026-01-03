package com.pos.controller;

import com.pos.model.Transaction;
import com.pos.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:3000")
public class TestController {
    
    @Autowired(required = false)
    private EmailService emailService;
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:}")
    private String mailUsername;
    
    @Value("${spring.mail.host:}")
    private String mailHost;

    @GetMapping("/email-status")
    public ResponseEntity<Map<String, Object>> getEmailStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("mailSenderAvailable", mailSender != null);
        status.put("emailServiceAvailable", emailService != null);
        status.put("mailHost", mailHost != null && !mailHost.isEmpty() ? mailHost : "NOT CONFIGURED");
        status.put("mailUsername", mailUsername != null && !mailUsername.isEmpty() && !mailUsername.equals("your-email@gmail.com") 
            ? mailUsername : "NOT CONFIGURED");
        status.put("configured", mailSender != null && mailUsername != null && !mailUsername.isEmpty() 
            && !mailUsername.equals("your-email@gmail.com"));
        
        if (!status.get("configured").equals(true)) {
            status.put("message", "Email not configured. Update application.properties with your Gmail credentials.");
            status.put("instructions", "1. Get Gmail App Password from https://myaccount.google.com/apppasswords\n" +
                "2. Update spring.mail.username and spring.mail.password in application.properties\n" +
                "3. Restart the backend server");
        } else {
            status.put("message", "Email appears to be configured. Try sending a test email.");
        }
        
        return ResponseEntity.ok(status);
    }

    @PostMapping("/send-test-email")
    public ResponseEntity<Map<String, Object>> sendTestEmail(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        Map<String, Object> response = new HashMap<>();
        
        if (email == null || email.trim().isEmpty()) {
            response.put("success", false);
            response.put("error", "Email address is required");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (mailSender == null) {
            response.put("success", false);
            response.put("error", "Email service not available. Check that spring-boot-starter-mail is in pom.xml");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (mailUsername == null || mailUsername.isEmpty() || mailUsername.equals("your-email@gmail.com")) {
            response.put("success", false);
            response.put("error", "Email not configured. Update spring.mail.username in application.properties");
            response.put("currentValue", mailUsername);
            return ResponseEntity.badRequest().body(response);
        }
        
        try {
            // Create a simple test transaction for email
            Transaction testTransaction = new Transaction();
            testTransaction.setTransactionNumber("TEST-" + System.currentTimeMillis());
            testTransaction.setPaymentMethod(Transaction.PaymentMethod.CASH);
            
            String htmlContent = "<html><body>" +
                "<h2>Test Email from POS System</h2>" +
                "<p>If you received this email, your email configuration is working correctly!</p>" +
                "<p>Transaction #: " + testTransaction.getTransactionNumber() + "</p>" +
                "<p>This is a test email to verify email functionality.</p>" +
                "</body></html>";
            
            emailService.sendBillEmail(email, testTransaction, htmlContent);
            
            response.put("success", true);
            response.put("message", "Test email sent! Check your inbox (and spam folder).");
            response.put("email", email);
            response.put("note", "Check backend console for detailed logs");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error sending test email: " + e.getMessage());
            response.put("details", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}

