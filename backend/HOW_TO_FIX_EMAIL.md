# HOW TO FIX EMAIL - STEP BY STEP

## ⚠️ CURRENT PROBLEM

Your `application.properties` file has **placeholder values** that need to be replaced with your actual Gmail credentials.

## ✅ STEP-BY-STEP SOLUTION

### Step 1: Open the Configuration File

Open this file in your editor:
```
backend/src/main/resources/application.properties
```

### Step 2: Find These Lines (around line 29-30)

You'll see:
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### Step 3: Get Gmail App Password

1. **Go to:** https://myaccount.google.com/apppasswords
2. **Sign in** to your Google account
3. If you see "2-Step Verification is off", **enable it first**
4. Select **"Mail"** from the dropdown
5. Select **"Other (Custom name)"**
6. Type **"POS System"**
7. Click **"Generate"**
8. **Copy the 16-character password** (it looks like: `abcd efgh ijkl mnop`)

### Step 4: Update application.properties

**Change:**
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

**To:**
```properties
spring.mail.username=YOUR-ACTUAL-EMAIL@gmail.com
spring.mail.password=YOUR-APP-PASSWORD-HERE
```

**Example:**
```properties
spring.mail.username=john.doe@gmail.com
spring.mail.password=abcd efgh ijkl mnop
```

**IMPORTANT:**
- Remove spaces from the App Password when pasting
- Use your REAL Gmail address
- Use the App Password, NOT your regular password

### Step 5: Save the File

Save `application.properties` after making changes.

### Step 6: RESTART Backend Server

**This is critical!** You MUST restart your Spring Boot backend for changes to take effect.

1. Stop your backend server (Ctrl+C)
2. Start it again (`mvn spring-boot:run`)

### Step 7: Check Startup Messages

When the backend starts, you should see:
```
========================================
EMAIL CONFIGURATION CHECK
========================================
✓ Email host: smtp.gmail.com
✓ Email username: your-email@gmail.com
========================================
```

If you see ❌ instead of ✓, the configuration is still wrong.

### Step 8: Test Email

**Option A: Test via Transaction**
1. Complete a transaction in the POS system
2. Enter an email address in the payment modal
3. Check backend console for messages

**Option B: Test via API**
You can test email directly using:
```
GET http://localhost:8080/api/test/email-status
```

This will show you if email is configured.

### Step 9: Check Backend Console

After completing a transaction, check your backend console. You should see:

**If working:**
```
✓ Bill email sent successfully!
  To: customer@example.com
  Transaction #: TXN1234567890
```

**If not working:**
```
❌ EMAIL NOT PROPERLY CONFIGURED
Please update spring.mail.username in application.properties
```

### Step 10: Check Email Inbox

1. Check the recipient's **inbox**
2. Check **spam/junk folder** (emails often go there)
3. Check **promotions tab** (if using Gmail)

## 🔍 TROUBLESHOOTING

### "Authentication Failed" Error

**Problem:** Wrong password or not using App Password

**Solution:**
- Make sure you're using App Password, not regular password
- Verify 2-Step Verification is enabled
- Remove spaces from App Password
- Generate a new App Password if needed

### "Connection Timeout" Error

**Problem:** Network or firewall issue

**Solution:**
- Check internet connection
- Try port 465 with SSL:
  ```properties
  spring.mail.port=465
  spring.mail.properties.mail.smtp.ssl.enable=true
  ```

### Email Not Received

**Check:**
1. ✅ Backend console shows "sent successfully"
2. ✅ Check spam folder
3. ✅ Verify email address is correct
4. ✅ Try sending to your own email first

### Still Not Working?

1. **Check backend console** - it will tell you exactly what's wrong
2. **Verify App Password** - make sure it's correct
3. **Restart backend** - changes require restart
4. **Check email address** - make sure it's valid

## 📝 QUICK CHECKLIST

- [ ] Opened `application.properties`
- [ ] Got Gmail App Password from https://myaccount.google.com/apppasswords
- [ ] Updated `spring.mail.username` with real email
- [ ] Updated `spring.mail.password` with App Password (no spaces)
- [ ] Saved the file
- [ ] **RESTARTED backend server**
- [ ] Checked startup messages for ✓ marks
- [ ] Completed test transaction
- [ ] Checked backend console for success message
- [ ] Checked email inbox AND spam folder

## 🎯 MOST COMMON MISTAKE

**Using regular Gmail password instead of App Password**

❌ Wrong: `spring.mail.password=MyRegularPassword123`
✅ Right: `spring.mail.password=abcd efgh ijkl mnop` (App Password)

---

**After following these steps, check your backend console - it will show you exactly what's happening!**

