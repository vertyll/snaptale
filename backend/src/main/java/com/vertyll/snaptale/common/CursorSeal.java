package com.vertyll.snaptale.common;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;

/**
 * Turns a cursor into the text a client gets, and back.
 *
 * <p>
 * The text is encrypted, so a client cannot build on what is inside, and bound to the list it was given for: with
 * another path or another filter it no longer opens.
 */
@Component
final class CursorSeal {

    private static final String KEY_ALGORITHM = "AES";
    private static final int KEY_BYTES = 32;
    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int CURSOR_BYTES = Long.BYTES + Integer.BYTES + Long.BYTES;

    private final SecretKey key;
    private final SecureRandom random = new SecureRandom();

    CursorSeal(PagingProperties properties) {
        byte[] bytes = Base64.getDecoder().decode(properties.cursorKey());
        if (bytes.length != KEY_BYTES) {
            throw new IllegalArgumentException("application.paging.cursor-key is not %d bytes".formatted(KEY_BYTES));
        }
        key = new SecretKeySpec(bytes, KEY_ALGORITHM);
    }

    String seal(Cursor cursor, HttpServletRequest list) {
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);
        byte[] content = ByteBuffer.allocate(CURSOR_BYTES)
            .putLong(cursor.createdAt().getEpochSecond())
            .putInt(cursor.createdAt().getNano())
            .putLong(cursor.id())
            .array();
        try {
            byte[] sealed = cipher(Cipher.ENCRYPT_MODE, iv, list).doFinal(content);
            byte[] text = ByteBuffer.allocate(iv.length + sealed.length).put(iv).put(sealed).array();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(text);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("A cursor cannot be sealed", exception);
        }
    }

    Cursor open(String text, HttpServletRequest list) {
        byte[] bytes = Base64.getUrlDecoder().decode(text);
        if (bytes.length <= IV_BYTES) {
            throw new IllegalArgumentException("Not a cursor");
        }
        try {
            Cipher cipher = cipher(Cipher.DECRYPT_MODE, Arrays.copyOf(bytes, IV_BYTES), list);
            ByteBuffer content = ByteBuffer.wrap(cipher.doFinal(bytes, IV_BYTES, bytes.length - IV_BYTES));
            return new Cursor(Instant.ofEpochSecond(content.getLong(), content.getInt()), content.getLong());
        } catch (GeneralSecurityException exception) {
            throw new IllegalArgumentException("Not a cursor of this list", exception);
        }
    }

    private Cipher cipher(int mode, byte[] iv, HttpServletRequest list) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(mode, key, new GCMParameterSpec(TAG_BITS, iv));
        cipher.updateAAD(nameOf(list).getBytes(StandardCharsets.UTF_8));
        return cipher;
    }

    /** The path with the search, which together say what the list holds. */
    private static String nameOf(HttpServletRequest list) {
        String search = list.getParameter("q");
        return search == null ? list.getRequestURI() : list.getRequestURI() + '?' + search;
    }
}
