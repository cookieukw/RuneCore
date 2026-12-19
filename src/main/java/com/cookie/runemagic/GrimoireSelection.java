package com.cookie.runemagic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pure spell lookup helpers shared by the grimoire commands.
 * <p>
 * Spell ids are compared case-insensitively and normalized so players can type
 * {@code frost nova}, {@code FrostNova}, {@code frost-nova} or {@code frost_nova}.
 * Numeric input is a 1-based position in the current grimoire list.
 */
public final class GrimoireSelection {

    public enum Status {
        OK,
        EMPTY_QUERY,
        NOT_FOUND,
        AMBIGUOUS,
        OUT_OF_RANGE
    }

    public record Result(Status status, int index, String spellId, List<String> matches) {
        public Result {
            matches = matches == null ? List.of() : List.copyOf(matches);
        }

        public boolean ok() {
            return status == Status.OK;
        }

        public static Result ok(int index, String spellId) {
            return new Result(Status.OK, index, spellId, List.of(spellId));
        }

        public static Result failure(Status status, List<String> matches) {
            return new Result(status, -1, null, matches);
        }
    }

    private GrimoireSelection() {}

    /** Returns every spell containing all whitespace-separated terms of {@code query}. */
    public static List<String> filter(List<String> spells, String query) {
        if (spells == null || spells.isEmpty()) return List.of();
        String normalizedQuery = normalize(query);
        if (normalizedQuery.isEmpty()) return List.copyOf(spells);

        String[] terms = normalizedQuery.split(" ");
        List<String> matches = new ArrayList<>();
        for (String spell : spells) {
            if (spell == null) continue;
            String normalizedSpell = normalize(spell);
            boolean allMatch = true;
            for (String term : terms) {
                if (!normalizedSpell.contains(term)) {
                    allMatch = false;
                    break;
                }
            }
            if (allMatch) matches.add(spell);
        }
        return matches;
    }

    /**
     * Resolves an exact id, a 1-based index, or a unique/ambiguous prefix/substring of the
     * grimoire's spell list. Exact matches win over numeric parsing only when the id itself is
     * numeric (none are), so indexes such as {@code 3} stay predictable.
     */
    public static Result resolve(List<String> spells, String rawInput) {
        if (spells == null || spells.isEmpty()) {
            return Result.failure(Status.NOT_FOUND, List.of());
        }
        String input = rawInput == null ? "" : rawInput.trim();
        if (input.isEmpty()) {
            return Result.failure(Status.EMPTY_QUERY, List.of());
        }

        String withoutHash = input.startsWith("#") ? input.substring(1).trim() : input;
        if (isInteger(withoutHash)) {
            int requested;
            try {
                requested = Integer.parseInt(withoutHash);
            } catch (NumberFormatException overflow) {
                return Result.failure(Status.OUT_OF_RANGE, List.of());
            }
            if (requested < 1 || requested > spells.size()) {
                return Result.failure(Status.OUT_OF_RANGE, List.of());
            }
            int index = requested - 1;
            return Result.ok(index, spells.get(index));
        }

        String normalizedInput = normalize(input);
        for (int i = 0; i < spells.size(); i++) {
            String spell = spells.get(i);
            if (spell != null && spell.equalsIgnoreCase(input)) {
                return Result.ok(i, spell);
            }
        }

        List<String> prefixMatches = new ArrayList<>();
        List<String> normalizedPrefixMatches = new ArrayList<>();
        for (String spell : spells) {
            if (spell == null) continue;
            String normalizedSpell = normalize(spell);
            if (normalizedSpell.startsWith(normalizedInput)) {
                prefixMatches.add(spell);
                normalizedPrefixMatches.add(spell);
            }
        }
        if (prefixMatches.size() == 1) {
            int index = spells.indexOf(prefixMatches.get(0));
            return Result.ok(index, prefixMatches.get(0));
        }
        if (prefixMatches.size() > 1) {
            return Result.failure(Status.AMBIGUOUS, prefixMatches);
        }

        List<String> matches = filter(spells, input);
        if (matches.size() == 1) {
            int index = spells.indexOf(matches.get(0));
            return Result.ok(index, matches.get(0));
        }
        if (matches.size() > 1) {
            return Result.failure(Status.AMBIGUOUS, matches);
        }
        return Result.failure(Status.NOT_FOUND, List.of());
    }

    /** Normalizes case and separators so {@code frost_nova}, {@code frost-nova} and {@code Frost Nova} match. */
    public static String normalize(String value) {
        if (value == null) return "";
        String lower = value.toLowerCase(Locale.ROOT).trim();
        StringBuilder out = new StringBuilder(lower.length());
        boolean previousWasSeparator = true;
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                out.append(c);
                previousWasSeparator = false;
            } else if (!previousWasSeparator) {
                out.append(' ');
                previousWasSeparator = true;
            }
        }
        int end = out.length();
        while (end > 0 && out.charAt(end - 1) == ' ') end--;
        return out.substring(0, end);
    }

    /** Suggestions ordered by prefix match first, then contains, preserving grimoire/list order. */
    public static List<String> suggest(List<String> spells, String input) {
        List<String> source = spells == null ? List.of() : spells;
        String normalizedInput = normalize(input);
        if (normalizedInput.isEmpty()) return source.size() > 50 ? source.subList(0, 50) : source;

        List<String> prefix = new ArrayList<>();
        List<String> contains = new ArrayList<>();
        for (String spell : source) {
            if (spell == null) continue;
            String normalizedSpell = normalize(spell);
            if (normalizedSpell.startsWith(normalizedInput)) {
                prefix.add(spell);
            } else if (normalizedSpell.contains(normalizedInput)) {
                contains.add(spell);
            }
        }
        prefix.addAll(contains);
        return Collections.unmodifiableList(prefix);
    }

    private static boolean isInteger(String value) {
        if (value == null || value.isEmpty()) return false;
        int start = value.charAt(0) == '-' || value.charAt(0) == '+' ? 1 : 0;
        if (start >= value.length()) return false;
        for (int i = start; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) return false;
        }
        return true;
    }
}
