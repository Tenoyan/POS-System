package com.pos.service;

import com.pos.model.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsService {
    
    @Value("${sms.enabled:false}")
    private boolean smsEnabled;
    
    @Value("${sms.provider:console}")
    private String smsProvider;

    public void sendBillSms(String phoneNumber, Transaction transaction, String billContent) {
        if (!smsEnabled) {
            // For development: print to console
            System.out.println("========================================");
            System.out.println("SMS SERVICE (Console Mode)");
            System.out.println("========================================");
            System.out.println("Phone: " + phoneNumber);
            System.out.println("Transaction #: " + transaction.getTransactionNumber());
            System.out.println("----------------------------------------");
            System.out.println(billContent);
            System.out.println("========================================");
            System.out.println("To enable real SMS, update application.properties:");
            System.out.println("  sms.enabled=true");
            System.out.println("  sms.provider=twilio (or aws)");
            System.out.println("Then configure Twilio/AWS credentials");
            System.out.println("========================================");
            return;
        }
        
        // For production, integrate with SMS provider (Twilio, AWS SNS, etc.)
        switch (smsProvider.toLowerCase()) {
            case "twilio":
                sendViaTwilio(phoneNumber, billContent);
                break;
            case "aws":
                sendViaAwsSns(phoneNumber, billContent);
                break;
            default:
                System.out.println("========================================");
                System.out.println("SMS PROVIDER NOT CONFIGURED");
                System.out.println("========================================");
                System.out.println("Bill content:\n" + billContent);
                System.out.println("========================================");
        }
    }
    
    private void sendViaTwilio(String phoneNumber, String message) {
        // TODO: Integrate with Twilio
        // Example:
        // Twilio.init(accountSid, authToken);
        // Message.creator(new PhoneNumber(phoneNumber), new PhoneNumber(twilioNumber), message).create();
        System.out.println("Twilio SMS to " + phoneNumber + ": " + message);
    }
    
    private void sendViaAwsSns(String phoneNumber, String message) {
        // TODO: Integrate with AWS SNS
        System.out.println("AWS SNS SMS to " + phoneNumber + ": " + message);
    }
}

