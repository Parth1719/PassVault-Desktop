package com.passwordmanager.core;

import com.passwordmanager.util.CryptoUtil;

import javax.crypto.SecretKey;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * PasswordVault - Central manager for all vault operations.
 *
 * Concepts demonstrated:
 *  - File I/O with ObjectOutputStream (Java serialization)
 *  - Collections (ArrayList, stream filtering)
 *  - Exception handling
 *  - Separation of concerns (vault vs UI vs crypto)
 */
public class PasswordVault {

    private static final String VAULT_FILE  = "vault.dat";
    private static final String CONFIG_FILE = "master.cfg";

    private List<PasswordEntry> entries;
    private SecretKey           sessionKey;     // derived from master password
    private boolean             unlocked;

    public PasswordVault() {
        entries  = new ArrayList<>();
        unlocked = false;
    }

    // ── Master password setup / login ────────────────────────────────────────

    /** Returns true if a vault (master.cfg) already exists on disk. */
    public boolean vaultExists() {
        return new File(CONFIG_FILE).exists();
    }

    /**
     * Creates a new vault with the given master password.
     * Hashes the master password and saves the hash; derives the AES key.
     */
    public void createVault(String masterPassword) throws IOException {
        String hash = CryptoUtil.hashMasterPassword(masterPassword);
        try (PrintWriter pw = new PrintWriter(new FileWriter(CONFIG_FILE))) {
            pw.println(hash);
        }
        sessionKey = CryptoUtil.deriveKey(masterPassword);
        entries    = new ArrayList<>();
        unlocked   = true;
        saveVault();
    }

    /**
     * Unlocks an existing vault.
     * Returns true on success, false on wrong password.
     */
    public boolean unlock(String masterPassword) throws IOException {
        String storedHash = readMasterHash();
        if (!CryptoUtil.verifyMasterPassword(masterPassword, storedHash)) {
            return false;
        }
        sessionKey = CryptoUtil.deriveKey(masterPassword);
        loadVault();
        unlocked = true;
        return true;
    }

    public void lock() {
        sessionKey = null;
        unlocked   = false;
        entries.clear();
    }

    public boolean isUnlocked() { return unlocked; }

    // ── CRUD operations ──────────────────────────────────────────────────────

    /** Encrypts the password and adds a new entry. */
    public void addEntry(String site, String username,
                         String plainPassword, String category, String notes)
            throws IOException {
        requireUnlocked();
        String enc = CryptoUtil.encrypt(plainPassword, sessionKey);
        entries.add(new PasswordEntry(site, username, enc, category, notes));
        saveVault();
    }

    /** Deletes the entry at the given index. */
    public void deleteEntry(int index) throws IOException {
        requireUnlocked();
        entries.remove(index);
        saveVault();
    }

    /** Updates an existing entry (re-encrypts the new password). */
    public void updateEntry(int index, String site, String username,
                            String plainPassword, String category, String notes)
            throws IOException {
        requireUnlocked();
        PasswordEntry e = entries.get(index);
        e.setSiteName(site);
        e.setUsername(username);
        e.setEncryptedPassword(CryptoUtil.encrypt(plainPassword, sessionKey));
        e.setCategory(category);
        e.setNotes(notes);
        saveVault();
    }

    /** Decrypts and returns the plain-text password for an entry. */
    public String getPlainPassword(int index) {
        requireUnlocked();
        return CryptoUtil.decrypt(entries.get(index).getEncryptedPassword(), sessionKey);
    }

    /** Returns a read-only view of all entries. */
    public List<PasswordEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /** Returns entries whose site name contains the search term (case-insensitive). */
    public List<PasswordEntry> search(String term) {
        String lower = term.toLowerCase();
        return entries.stream()
            .filter(e -> e.getSiteName().toLowerCase().contains(lower)
                      || e.getUsername().toLowerCase().contains(lower)
                      || e.getCategory().toLowerCase().contains(lower))
            .collect(Collectors.toList());
    }

    /** Returns all distinct categories. */
    public List<String> getCategories() {
        return entries.stream()
            .map(PasswordEntry::getCategory)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    // ── Persistence ──────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void loadVault() throws IOException {
        File f = new File(VAULT_FILE);
        if (!f.exists()) { entries = new ArrayList<>(); return; }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            entries = (List<PasswordEntry>) ois.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Vault data corrupted", e);
        }
    }

    private void saveVault() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(VAULT_FILE))) {
            oos.writeObject(entries);
        }
    }

    private String readMasterHash() throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(CONFIG_FILE))) {
            return br.readLine().trim();
        }
    }

    private void requireUnlocked() {
        if (!unlocked) throw new IllegalStateException("Vault is locked");
    }
}
