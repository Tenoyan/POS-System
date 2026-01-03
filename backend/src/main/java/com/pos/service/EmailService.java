package com.pos.service;

import com.pos.model.Transaction;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:}")
    private String fromEmail;

    public void sendBillEmail(String toEmail, Transaction transaction, String htmlContent) {
        if (mailSender == null) {
            System.err.println("========================================");
            System.err.println("EMAIL SERVICE NOT CONFIGURED");
            System.err.println("========================================");
            System.err.println("To enable email, update application.properties with:");
            System.err.println("  spring.mail.host=smtp.gmail.com");
            System.err.println("  spring.mail.port=587");
            System.err.println("  spring.mail.username=your-email@gmail.com");
            System.err.println("  spring.mail.password=your-app-password");
            System.err.println("========================================");
            System.err.println("Bill would be sent to: " + toEmail);
            System.err.println("Transaction #: " + transaction.getTransactionNumber());
            System.err.println("========================================");
            return;
        }
        
        // Check if email is properly configured
        if (fromEmail == null || fromEmail.isEmpty() || fromEmail.equals("your-email@gmail.com")) {
            System.err.println("========================================");
            System.err.println("EMAIL NOT PROPERLY CONFIGURED");
            System.err.println("========================================");
            System.err.println("Please update spring.mail.username in application.properties");
            System.err.println("Bill would be sent to: " + toEmail);
            System.err.println("========================================");
            return;
        }
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Your Receipt - Transaction #" + transaction.getTransactionNumber());
            
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("========================================");
            System.out.println("✓ Bill email sent successfully!");
            System.out.println("  To: " + toEmail);
            System.out.println("  Transaction #: " + transaction.getTransactionNumber());
            System.out.println("========================================");
        } catch (jakarta.mail.AuthenticationFailedException e) {
            System.err.println("========================================");
            System.err.println("EMAIL AUTHENTICATION FAILED");
            System.err.println("========================================");
            System.err.println("Please check your email credentials in application.properties");
            System.err.println("For Gmail, you need to use an App Password, not your regular password");
            System.err.println("Error: " + e.getMessage());
            System.err.println("========================================");
        } catch (MessagingException e) {
            System.err.println("========================================");
            System.err.println("ERROR SENDING EMAIL");
            System.err.println("========================================");
            System.err.println("Error: " + e.getMessage());
            System.err.println("To: " + toEmail);
            System.err.println("========================================");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("UNEXPECTED ERROR SENDING EMAIL");
            System.err.println("========================================");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================");
        }
    }
}

