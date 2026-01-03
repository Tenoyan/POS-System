package com.pos.service;

import com.pos.model.Transaction;
import com.pos.model.TransactionItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class BillService {
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private SmsService smsService;

    public void sendBill(Transaction transaction, String email, String phone) {
        System.out.println("========================================");
        System.out.println("BILL SERVICE - Sending Bill");
        System.out.println("========================================");
        System.out.println("Transaction #: " + transaction.getTransactionNumber());
        System.out.println("Email: " + (email != null && !email.trim().isEmpty() ? email : "NOT PROVIDED"));
        System.out.println("Phone: " + (phone != null && !phone.trim().isEmpty() ? phone : "NOT PROVIDED"));
        System.out.println("========================================");
        
        String billContent = generateBillContent(transaction);
        String htmlContent = generateHtmlBill(transaction);
        
        if (email != null && !email.trim().isEmpty()) {
            System.out.println("Attempting to send email to: " + email);
            emailService.sendBillEmail(email, transaction, htmlContent);
        } else {
            System.out.println("No email provided - skipping email send");
        }
        
        if (phone != null && !phone.trim().isEmpty()) {
            System.out.println("Attempting to send SMS to: " + phone);
            smsService.sendBillSms(phone, transaction, billContent);
        } else {
            System.out.println("No phone provided - skipping SMS send");
        }
        
        System.out.println("========================================");
    }

    private String generateBillContent(Transaction transaction) {
        StringBuilder bill = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        bill.append("================================\n");
        bill.append("         RECEIPT / BILL         \n");
        bill.append("================================\n");
        bill.append("Transaction #: ").append(transaction.getTransactionNumber()).append("\n");
        bill.append("Date: ").append(dateFormat.format(new Date())).append("\n");
        bill.append("--------------------------------\n");
        
        if (transaction.getCustomer() != null) {
            bill.append("Customer: ").append(transaction.getCustomer().getFirstName());
            if (transaction.getCustomer().getLastName() != null) {
                bill.append(" ").append(transaction.getCustomer().getLastName());
            }
            bill.append("\n");
        }
        
        bill.append("Payment Method: ").append(transaction.getPaymentMethod()).append("\n");
        bill.append("--------------------------------\n");
        bill.append("Items:\n");
        bill.append("--------------------------------\n");
        
        for (TransactionItem item : transaction.getItems()) {
            bill.append(String.format("%-20s", item.getProduct().getName()));
            bill.append(String.format("%3d x $%7.2f", item.getQuantity(), item.getUnitPrice().doubleValue()));
            bill.append(String.format(" = $%8.2f", item.getSubtotal().doubleValue()));
            bill.append("\n");
        }
        
        bill.append("--------------------------------\n");
        bill.append(String.format("TOTAL: $%10.2f", transaction.getTotalAmount().doubleValue()));
        bill.append("\n");
        bill.append("================================\n");
        bill.append("Thank you for your purchase!\n");
        
        return bill.toString();
    }

    public String generateHtmlBill(Transaction transaction) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; }");
        html.append(".bill-container { max-width: 600px; margin: 0 auto; border: 1px solid #ddd; padding: 20px; }");
        html.append(".header { text-align: center; border-bottom: 2px solid #333; padding-bottom: 10px; margin-bottom: 20px; }");
        html.append(".info { margin-bottom: 15px; }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        html.append("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }");
        html.append("th { background-color: #f2f2f2; }");
        html.append(".total { text-align: right; font-size: 18px; font-weight: bold; margin-top: 20px; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #666; }");
        html.append("</style>");
        html.append("</head><body>");
        html.append("<div class='bill-container'>");
        html.append("<div class='header'>");
        html.append("<h1>RECEIPT / BILL</h1>");
        html.append("</div>");
        
        html.append("<div class='info'>");
        html.append("<p><strong>Transaction #:</strong> ").append(transaction.getTransactionNumber()).append("</p>");
        html.append("<p><strong>Date:</strong> ").append(dateFormat.format(new Date())).append("</p>");
        
        if (transaction.getCustomer() != null) {
            html.append("<p><strong>Customer:</strong> ");
            html.append(transaction.getCustomer().getFirstName());
            if (transaction.getCustomer().getLastName() != null) {
                html.append(" ").append(transaction.getCustomer().getLastName());
            }
            html.append("</p>");
        }
        
        html.append("<p><strong>Payment Method:</strong> ").append(transaction.getPaymentMethod()).append("</p>");
        html.append("</div>");
        
        html.append("<table>");
        html.append("<thead><tr><th>Item</th><th>Quantity</th><th>Unit Price</th><th>Subtotal</th></tr></thead>");
        html.append("<tbody>");
        
        for (TransactionItem item : transaction.getItems()) {
            html.append("<tr>");
            html.append("<td>").append(item.getProduct().getName()).append("</td>");
            html.append("<td>").append(item.getQuantity()).append("</td>");
            html.append("<td>$").append(String.format("%.2f", item.getUnitPrice().doubleValue())).append("</td>");
            html.append("<td>$").append(String.format("%.2f", item.getSubtotal().doubleValue())).append("</td>");
            html.append("</tr>");
        }
        
        html.append("</tbody>");
        html.append("</table>");
        
        html.append("<div class='total'>");
        html.append("TOTAL: $").append(String.format("%.2f", transaction.getTotalAmount().doubleValue()));
        html.append("</div>");
        
        html.append("<div class='footer'>");
        html.append("<p>Thank you for your purchase!</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body></html>");
        
        return html.toString();
    }
}

