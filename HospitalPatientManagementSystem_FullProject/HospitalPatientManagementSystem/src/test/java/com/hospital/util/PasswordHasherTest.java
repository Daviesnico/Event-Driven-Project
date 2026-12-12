package com.hospital.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test void verifiesTheRightPassword() {
        String hash = PasswordHasher.hash("s3cret!".toCharArray());
        assertTrue(PasswordHasher.verify("s3cret!".toCharArray(), hash));
    }

    @Test void rejectsAWrongPassword() {
        String hash = PasswordHasher.hash("s3cret!".toCharArray());
        assertFalse(PasswordHasher.verify("S3cret!".toCharArray(), hash));
    }

    @Test void saltsEveryHash() {
        assertNotEquals(PasswordHasher.hash("same".toCharArray()), PasswordHasher.hash("same".toCharArray()));
    }

    @Test void rejectsMalformedHashes() {
        assertFalse(PasswordHasher.verify("x".toCharArray(), null));
        assertFalse(PasswordHasher.verify("x".toCharArray(), "plain-text"));
        assertFalse(PasswordHasher.verify("x".toCharArray(), "pbkdf2$abc$def$ghi"));
    }
}
