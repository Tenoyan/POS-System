# Email Troubleshooting Guide

## Why You're Not Receiving Bills

### Step 1: Check Backend Console

When you complete a transaction, check your **backend console** (where Spring Boot is running). You should see messages like:

```
========================================
BILL SERVICE - Sending Bill
========================================
Transaction #: TXN1234567890
Email: customer@example.com
Phone: NOT PROVIDED
========================================
Attempting to send email to: customer@example.com
```

### Step 2: Look for Error Messages

Common errors you might see:

#### ❌ "EMAIL NOT PROPERLY CONFIGURED"
```
========================================
EMAIL NOT PROPERLY CONFIGURED
========================================
Please update spring.mail.username in application.properties
Bill would be sent to: customer@example.com
========================================
```

**Solution:** Update `application.properties` with your real Gmail address.

#### ❌ "EMAIL AUTHENTICATION FAILED"
```
========================================
EMAIL AUTHENTICATION FAILED
========================================
Please check your email credentials in application.properties
For Gmail, you need to use an App Password, not your regular password
```

**Solution:** 
1. Get a Gmail App Password from https://myaccount.google.com/apppasswords
2. Update `spring.mail.password` in `application.properties`

#### ❌ "EMAIL SERVICE NOT CONFIGURED"
```
========================================
EMAIL SERVICE NOT CONFIGURED
========================================
```

**Solution:** Make sure `spring-boot-starter-mail` is in your `pom.xml` (it should be).

## Quick Fix Checklist

- [ ] Open `backend/src/main/resources/application.properties`
- [ ] Find `spring.mail.username=your-email@gmail.com`
- [ ] Replace `your-email@gmail.com` with YOUR actual Gmail address
- [ ] Find `spring.mail.password=your-app-password`
- [ ] Get App Password from https://myaccount.google.com/apppasswords
- [ ] Replace `your-app-password` with the App Password (remove spaces)
- [ ] Save the file
- [ ] **RESTART your backend server**
- [ ] Complete a test transaction
- [ ] Check backend console for success/error messages
- [ ] Check email inbox (and spam folder)

## Getting Gmail App Password

1. Go to: https://myaccount.google.com/apppasswords
2. Sign in if needed
3. If you see "2-Step Verification is off", enable it first
4. Select "Mail" from the dropdown
5. Select "Other (Custom name)"
6. Type "POS System"
7. Click "Generate"
8. Copy the 16-character password (like: `abcd efgh ijkl mnop`)
9. Remove spaces when pasting into `application.properties`

## Testing

After configuring:

1. **Restart backend** (important!)
2. Complete a transaction
3. Enter an email address
4. Check backend console - you should see:
   ```
   ✓ Bill email sent successfully!
     To: customer@example.com
     Transaction #: TXN1234567890
   ```
5. Check the recipient's email inbox
6. **Check spam/junk folder** - emails sometimes go there

## Still Not Working?

1. **Check backend console** - it will tell you exactly what's wrong
2. **Verify App Password** - make sure you're using App Password, not regular password
3. **Check email address** - make sure it's correct in the payment modal
4. **Check spam folder** - emails might be filtered
5. **Try a different email** - test with your own email first
6. **Check internet connection** - backend needs internet to send email

## Common Mistakes

❌ Using regular Gmail password instead of App Password
❌ Not restarting backend after changing configuration
❌ Having spaces in the App Password
❌ Using wrong email address format
❌ Not checking spam folder

## Need Help?

Check the backend console output - it will show you exactly what's happening and what needs to be fixed.

