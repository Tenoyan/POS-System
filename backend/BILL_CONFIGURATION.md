# Bill/Receipt Email and SMS Configuration

## Email Configuration

To enable email sending, update `application.properties` with your SMTP settings:

### Gmail Configuration
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**Note for Gmail:**
- You need to use an "App Password" instead of your regular password
- Enable 2-Step Verification in your Google Account
- Generate an App Password: https://myaccount.google.com/apppasswords

### Other Email Providers

**Outlook/Hotmail:**
```properties
spring.mail.host=smtp-mail.outlook.com
spring.mail.port=587
```

**Yahoo:**
```properties
spring.mail.host=smtp.mail.yahoo.com
spring.mail.port=587
```

**Custom SMTP:**
```properties
spring.mail.host=your-smtp-server.com
spring.mail.port=587
spring.mail.username=your-username
spring.mail.password=your-password
```

## SMS Configuration

Currently, SMS is set to console mode (prints to console for development).

### To Enable SMS:

1. **Option 1: Twilio Integration**
   - Sign up at https://www.twilio.com
   - Get your Account SID and Auth Token
   - Update `SmsService.java` with Twilio SDK
   - Add Twilio dependency to `pom.xml`:
     ```xml
     <dependency>
         <groupId>com.twilio.sdk</groupId>
         <artifactId>twilio</artifactId>
         <version>9.0.0</version>
     </dependency>
     ```
   - Update `application.properties`:
     ```properties
     sms.enabled=true
     sms.provider=twilio
     twilio.account.sid=your-account-sid
     twilio.auth.token=your-auth-token
     twilio.phone.number=your-twilio-number
     ```

2. **Option 2: AWS SNS**
   - Set up AWS SNS
   - Add AWS SDK dependency
   - Update `SmsService.java` with AWS SNS integration
   - Update `application.properties`:
     ```properties
     sms.enabled=true
     sms.provider=aws
     aws.access.key=your-access-key
     aws.secret.key=your-secret-key
     aws.region=us-east-1
     ```

## Testing

1. **Email Testing:**
   - Complete a transaction
   - Enter an email address in the payment modal
   - Check the email inbox for the receipt

2. **SMS Testing (Console Mode):**
   - Complete a transaction
   - Enter a phone number in the payment modal
   - Check the backend console for the bill content

## Features

- **HTML Email Receipts**: Beautifully formatted HTML emails with transaction details
- **SMS Receipts**: Text-based receipts sent via SMS
- **Automatic Bill Generation**: Bills are automatically generated and sent after transaction completion
- **Customer Information**: Uses customer email/phone if provided, or allows manual entry during payment

## Bill Content Includes:

- Transaction number
- Date and time
- Customer information (if provided)
- Payment method
- Itemized list of products
- Quantities and prices
- Total amount
- Thank you message

