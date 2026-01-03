# How to Get Gmail App Password for possystem788@gmail.com

## ⚠️ IMPORTANT: You Cannot Use Your Regular Password

You're currently using: `Amma@2000` (your regular password)

**This will NOT work!** Gmail requires an **App Password** for third-party applications.

## ✅ Step-by-Step: Get Gmail App Password

### Step 1: Enable 2-Step Verification (if not already enabled)

1. Go to: https://myaccount.google.com/security
2. Sign in with: `possystem788@gmail.com` and password `Amma@2000`
3. Look for "2-Step Verification"
4. If it says "Off", click it and enable it
5. Follow the setup process (you'll need your phone)

### Step 2: Generate App Password

1. Go to: https://myaccount.google.com/apppasswords
2. Sign in with: `possystem788@gmail.com` and password `Amma@2000`
3. You might be asked to verify your identity (enter password again)
4. Under "Select app", choose **"Mail"**
5. Under "Select device", choose **"Other (Custom name)"**
6. Type: **"POS System"**
7. Click **"Generate"**

### Step 3: Copy the App Password

You'll see a 16-character password that looks like:
```
abcd efgh ijkl mnop
```

**Copy this password** - you'll need it in the next step.

### Step 4: Update application.properties

Open: `backend/src/main/resources/application.properties`

Find line 30:
```properties
spring.mail.password=YOUR-APP-PASSWORD-HERE
```

Replace `YOUR-APP-PASSWORD-HERE` with the App Password you just copied.

**IMPORTANT:** Remove all spaces from the App Password!

**Example:**
If your App Password is: `abcd efgh ijkl mnop`

Change to:
```properties
spring.mail.password=abcdefghijklmnop
```

### Step 5: Save and Restart

1. **Save** the `application.properties` file
2. **Stop** your backend server (Ctrl+C)
3. **Start** it again (`mvn spring-boot:run`)

### Step 6: Test

1. Complete a transaction
2. Enter an email address
3. Check backend console - you should see:
   ```
   ✓ Bill email sent successfully!
   ```

## 🔍 Troubleshooting

### "Can't find App Passwords option"

If you don't see the App Passwords option:
- Make sure 2-Step Verification is enabled
- Try this direct link: https://myaccount.google.com/apppasswords
- You might need to use a different Google account

### "Authentication Failed" Error

If you still get authentication errors:
- Make sure you removed spaces from the App Password
- Make sure you're using the App Password, not `Amma@2000`
- Try generating a new App Password

### Still Not Working?

1. Check backend console for error messages
2. Verify the App Password is correct (no spaces)
3. Make sure you restarted the backend after changing the password
4. Try generating a new App Password

## 📝 Quick Checklist

- [ ] Enabled 2-Step Verification
- [ ] Generated App Password from https://myaccount.google.com/apppasswords
- [ ] Copied the 16-character App Password
- [ ] Updated `application.properties` with App Password (no spaces)
- [ ] Saved the file
- [ ] **RESTARTED backend server**
- [ ] Tested with a transaction
- [ ] Checked backend console for success message

---

**Remember:** Use the App Password, NOT `Amma@2000`!

