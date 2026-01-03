# Email Setup Guide for Bill Receipts

## Quick Setup for Gmail

### Step 1: Enable 2-Step Verification
1. Go to https://myaccount.google.com/security
2. Enable 2-Step Verification if not already enabled

### Step 2: Generate App Password
1. Go to https://myaccount.google.com/apppasswords
2. Select "Mail" and "Other (Custom name)"
3. Enter "POS System" as the name
4. Click "Generate"
5. Copy the 16-character password (it will look like: `abcd efgh ijkl mnop`)

### Step 3: Update application.properties
Open `backend/src/main/resources/application.properties` and update:

```properties
# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-actual-email@gmail.com
spring.mail.password=abcd efgh ijkl mnop
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

**Important:** 
- Use your actual Gmail address for `spring.mail.username`
- Use the App Password (remove spaces) for `spring.mail.password`
- Do NOT use your regular Gmail password

### Step 4: Restart Backend
Restart your Spring Boot application for changes to take effect.

## Testing

1. Complete a transaction in the POS system
2. Enter an email address in the payment modal
3. Check the backend console for success/error messages
4. Check the recipient's email inbox (and spam folder)

## Troubleshooting

### "Authentication Failed" Error
- Make sure you're using an App Password, not your regular password
- Ensure 2-Step Verification is enabled
- Remove any spaces from the App Password

### "Connection Timeout" Error
- Check your internet connection
- Verify firewall isn't blocking port 587
- Try using port 465 with SSL instead:
  ```properties
  spring.mail.port=465
  spring.mail.properties.mail.smtp.ssl.enable=true
  ```

### Email Not Received
- Check spam/junk folder
- Verify the email address is correct
- Check backend console for error messages
- Make sure the backend server is running

## Other Email Providers

### Outlook/Hotmail
```properties
spring.mail.host=smtp-mail.outlook.com
spring.mail.port=587
spring.mail.username=your-email@outlook.com
spring.mail.password=your-password
```

### Yahoo
```properties
spring.mail.host=smtp.mail.yahoo.com
spring.mail.port=587
spring.mail.username=your-email@yahoo.com
spring.mail.password=your-app-password
```

### Custom SMTP Server
```properties
spring.mail.host=your-smtp-server.com
spring.mail.port=587
spring.mail.username=your-username
spring.mail.password=your-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

