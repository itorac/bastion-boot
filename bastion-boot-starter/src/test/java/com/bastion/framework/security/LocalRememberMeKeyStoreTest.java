package com.bastion.framework.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalRememberMeKeyStoreTest
{
    @TempDir
    Path tempDir;

    @Test
    void shouldReusePersistedKeyAcrossRestart() throws Exception
    {
        Path keyFile = tempDir.resolve("nested/remember-me.key");

        String first = LocalRememberMeKeyStore.loadOrCreate(keyFile);
        String second = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        assertTrue(first.length() >= 16);
        assertEquals(first, second);
        assertEquals(first, Files.readString(keyFile, StandardCharsets.UTF_8).trim());
    }

    @Test
    void shouldRegenerateWhenKeyFileTooShort() throws Exception
    {
        Path keyFile = tempDir.resolve("remember-me.key");
        String original = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        Files.writeString(keyFile, "short", StandardCharsets.UTF_8);
        String regenerated = LocalRememberMeKeyStore.loadOrCreate(keyFile);

        assertNotEquals(original, regenerated);
        assertTrue(regenerated.length() >= 16);
        assertEquals(regenerated, LocalRememberMeKeyStore.loadOrCreate(keyFile));
    }
}
