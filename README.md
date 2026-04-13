# 🔐 PassVault — Java Password Manager

A fully functional, intermediate-level Java password manager with a dark Swing GUI.
Built from scratch — no third-party libraries required.

---

## 📁 Project Structure

```
PasswordManager/
├── src/
│   └── com/passwordmanager/
│       ├── Main.java                    ← Entry point
│       ├── core/
│       │   ├── PasswordEntry.java       ← Data model (JavaBean + Serializable)
│       │   └── PasswordVault.java       ← Business logic + File I/O
│       ├── util/
│       │   └── CryptoUtil.java          ← AES-256 + SHA-256 + PBKDF2
│       └── ui/
│           ├── LoginFrame.java          ← Master password screen
│           ├── DashboardFrame.java      ← Main vault view
│           └── EntryDialog.java         ← Add / Edit entry dialog
├── PassVault.jar                        ← Runnable JAR
└── README.md
```

---

## ▶️ How to Run

**Option 1 — Run the JAR directly (requires Java 17+):**
```bash
java -jar PassVault.jar
```

**Option 2 — Compile & run from source:**
```bash
# Compile
find src -name "*.java" | xargs javac -d out

# Run
java -cp out com.passwordmanager.Main
```

**Option 3 — IntelliJ IDEA / Eclipse:**
1. Open the `PasswordManager/` folder as a new project
2. Mark `src/` as Sources Root
3. Run `Main.java`

---

## 🎮 Features

| Feature | Description |
|---|---|
| 🔒 Master Password | SHA-256 hashed, never stored in plain text |
| 🔑 AES-256 Encryption | Every password encrypted before writing to disk |
| 🔑 PBKDF2 Key Derivation | Master password → AES key (65,536 iterations) |
| ➕ Add Entry | Site, username, password, category, notes |
| ✏️ Edit Entry | Update any field, re-encrypts on save |
| 🗑 Delete Entry | Secure removal with confirmation |
| 🔍 Live Search | Instant filter by site, username, or category |
| ⚡ Password Generator | Cryptographically secure (SecureRandom), 16 chars |
| 📊 Strength Meter | Real-time indicator: Weak → Very Strong |
| 📋 Copy to Clipboard | Double-click any row to copy password |
| 💾 Persistent Storage | Java serialization (vault.dat + master.cfg) |

---

## 🧠 Java Concepts Practiced

### 1. Cryptography (`CryptoUtil.java`)
- **AES-256-CBC** — industry-standard symmetric encryption
- **SHA-256** — one-way hash for master password verification
- **PBKDF2WithHmacSHA256** — derives a strong AES key from a human-readable password
- **SecureRandom** — cryptographically random password generation
- **Base64** — safe text encoding of binary cipher data

### 2. Object-Oriented Design
- **Encapsulation** — `PasswordEntry` as a clean JavaBean with getters/setters
- **Separation of concerns** — `CryptoUtil` (crypto), `PasswordVault` (logic), UI (presentation)
- **Serializable** — `PasswordEntry` implements `Serializable` for file persistence

### 3. File I/O
- `ObjectOutputStream` / `ObjectInputStream` — binary serialization of the vault
- `PrintWriter` / `BufferedReader` — text file for master password hash

### 4. Collections & Streams
- `ArrayList<PasswordEntry>` — vault storage
- `stream().filter()` — live search filtering
- `Collections.unmodifiableList()` — defensive programming

### 5. Exception Handling
- Checked `IOException` propagated to UI for user feedback
- Runtime exceptions for illegal state (vault locked)

### 6. Swing GUI
- Custom-painted `JButton` (rounded corners, hover effects)
- `JTable` with custom `TableCellRenderer` for dark theme
- `JPasswordField` with placeholder text
- `JPopupMenu` for context actions
- `Timer` for toast notifications
- `JDialog` (modal) for add/edit form

---

## 🔐 Security Design Decisions

```
User types master password
        ↓
SHA-256("password" + "MASTER_SALT")  →  stored in master.cfg
        ↓
PBKDF2(password, salt, 65536 iterations)  →  256-bit AES key (in memory only)
        ↓
For each password entry:
  AES-256-CBC(plaintext, key, random IV)  →  "Base64(IV):Base64(ciphertext)"
        ↓
Saved to vault.dat via Java Serialization
```

- The AES key is **never written to disk** — derived fresh each login
- Each encryption uses a **fresh random IV**, so identical passwords produce different ciphertext
- Master password hash uses a hard-coded salt (for learning purposes — in production, use a random per-user salt)

---

## 🚀 Possible Extensions (next challenges)

1. **Export to CSV / JSON** — practice more file I/O
2. **Auto-lock on idle** — use `javax.swing.Timer` + mouse listener
3. **Password history** — store previous passwords with timestamps
4. **Categories filter sidebar** — use `JList` bound to vault categories
5. **Database backend** — swap serialization for SQLite via JDBC
6. **Password breach check** — integrate HaveIBeenPwned API via `HttpURLConnection`
7. **Unit tests** — write JUnit 5 tests for `CryptoUtil` and `PasswordVault`

---

## 📋 Requirements

- Java 17 or higher (uses sealed patterns from Java 16+ syntax for switch; core works on 11+)
- No external dependencies — pure Java SE

---

*Built for learning intermediate Java: OOP, cryptography, file I/O, Swing GUI, and clean architecture.*
