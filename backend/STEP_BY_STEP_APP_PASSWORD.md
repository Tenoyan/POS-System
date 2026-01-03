# Step-by-Step: How to Get Gmail App Password

## Complete Walkthrough for possystem788@gmail.com

### Step 1: Go to App Passwords Page

1. Open your web browser
2. Go to: **https://myaccount.google.com/apppasswords**
3. Sign in with:
   - Email: `possystem788@gmail.com`
   - Password: `Amma@2000`

### Step 2: Enable 2-Step Verification (If Needed)

If you see a message saying "2-Step Verification is off":
1. Click on "2-Step Verification" or the "Turn on" button
2. Follow the setup process:
   - Enter your phone number
   - Verify with a code sent to your phone
   - Complete the setup
3. Go back to: https://myaccount.google.com/apppasswords

### Step 3: Generate App Password

Once you're on the App Passwords page, you'll see:

**At the top, you'll see:**
- "Select app" dropdown
- "Select device" dropdown
- "Generate" button

**Here's what to do:**

1. **Click on "Select app" dropdown** (it might say "Mail" or "Select app")
   - A list will appear
   - Look for and click on **"Mail"**

2. **Click on "Select device" dropdown** (it might say "Other" or "Select device")
   - A list will appear
   - Look for and click on **"Other (Custom name)"**
   - A text box will appear

3. **Type in the text box:**
   - Type: **POS System**
   - (or any name you want, like "My POS App")

4. **Click the "Generate" button**
   - A popup or new section will appear
   - You'll see a 16-character password

### Step 4: Copy the App Password

You'll see something like:
```
Your app password
abcd efgh ijkl mnop
```

**Copy this password** - you'll need it!

**IMPORTANT:** The password will have spaces like `abcd efgh ijkl mnop`
When you paste it in application.properties, **remove the spaces** so it becomes: `abcdefghijklmnop`

### Step 5: Update application.properties

1. Open: `backend/src/main/resources/application.properties`
2. Find line 30:
   ```properties
   spring.mail.password=YOUR-APP-PASSWORD-HERE
   ```
3. Replace `YOUR-APP-PASSWORD-HERE` with your App Password (without spaces)
4. Example:
   ```properties
   spring.mail.password=abcdefghijklmnop
   ```
5. Save the file

### Step 6: Restart Backend

1. Stop your backend server (press Ctrl+C in the terminal)
2. Start it again: `mvn spring-boot:run`

### Step 7: Test

1. Complete a transaction in your POS system
2. Enter an email address
3. Check backend console for success message

---

## Visual Guide (What You'll See)

```
┌─────────────────────────────────────┐
│  Google Account > App Passwords     │
├─────────────────────────────────────┤
│                                     │
│  Select app: [Mail ▼]              │
│  Select device: [Other ▼]           │
│  Custom name: [POS System    ]      │
│                                     │
│  [Generate] button                  │
│                                     │
└─────────────────────────────────────┘
```

After clicking Generate:
```
┌─────────────────────────────────────┐
│  Your app password                   │
│                                     │
│  abcd efgh ijkl mnop                │
│                                     │
│  [Done]                             │
└─────────────────────────────────────┘
```

## Troubleshooting

### "I don't see 'Mail' option"
- Make sure you're on the App Passwords page
- Try refreshing the page
- Make sure 2-Step Verification is enabled

### "I don't see 'Other (Custom name)' option"
- It might be listed as just "Other"
- Or it might be at the bottom of the device list
- Scroll down if needed

### "Generate button is grayed out"
- Make sure you selected both "Mail" and a device
- Make sure you typed something in the custom name field

### "I can't find the App Passwords page"
- Direct link: https://myaccount.google.com/apppasswords
- Or go to: Google Account → Security → 2-Step Verification → App Passwords

---

**Need more help?** Check your backend console after trying to send an email - it will show you exactly what's wrong!

