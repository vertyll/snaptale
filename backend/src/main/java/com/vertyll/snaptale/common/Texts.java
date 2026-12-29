package com.vertyll.snaptale.common;

import org.jspecify.annotations.Nullable;

/** Tidies the texts of a request before they are validated. */
public final class Texts {

    private Texts() {
    }

    /** Without the spaces around it; a missing text is blank, so the validation refuses it by the name of its field. */
    public static String stripped(@Nullable String text) {
        return text == null ? "" : text.strip();
    }
}
