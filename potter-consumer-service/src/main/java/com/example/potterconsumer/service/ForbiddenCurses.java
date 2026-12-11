package com.example.potterconsumer.service;

import java.util.Set;

/** The three Unforgivable Curses, which can never be performed. */
public final class ForbiddenCurses {

    public static final String WARNING = "THIS IS A FORBIDDEN CURSE. YOU CANNOT PERFORM IT";

    private static final Set<String> NAMES = Set.of("avada kedavra", "crucio", "imperio");

    private ForbiddenCurses() {
    }

    public static boolean isForbidden(String spellName) {
        return spellName != null && NAMES.contains(spellName.trim().toLowerCase());
    }
}
