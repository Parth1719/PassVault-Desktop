package com.passwordmanager.core;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PasswordEntry - Represents a single stored credential.
 *
 * Concepts: JavaBeans, Serializable, encapsulation.
 */
public class PasswordEntry implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String siteName;
    private String username;
    private String encryptedPassword;   // stored as "IV:ciphertext"
    private String category;
    private String notes;
    private String createdAt;
    private String updatedAt;

    public PasswordEntry(String siteName, String username,
                         String encryptedPassword, String category, String notes) {
        this.siteName          = siteName;
        this.username          = username;
        this.encryptedPassword = encryptedPassword;
        this.category          = category;
        this.notes             = notes;
        this.createdAt         = LocalDateTime.now().format(FMT);
        this.updatedAt         = this.createdAt;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public String getSiteName()           { return siteName; }
    public void   setSiteName(String s)   { siteName = s; touch(); }

    public String getUsername()           { return username; }
    public void   setUsername(String u)   { username = u; touch(); }

    public String getEncryptedPassword()              { return encryptedPassword; }
    public void   setEncryptedPassword(String ep)     { encryptedPassword = ep; touch(); }

    public String getCategory()           { return category; }
    public void   setCategory(String c)   { category = c; touch(); }

    public String getNotes()              { return notes; }
    public void   setNotes(String n)      { notes = n; touch(); }

    public String getCreatedAt()          { return createdAt; }
    public String getUpdatedAt()          { return updatedAt; }

    private void touch() {
        this.updatedAt = LocalDateTime.now().format(FMT);
    }

    @Override
    public String toString() {
        return siteName + " (" + username + ")";
    }
}
