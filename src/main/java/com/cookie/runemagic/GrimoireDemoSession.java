package com.cookie.runemagic;

import java.util.List;

/**
 * Pure per-player test-demo cycle state. It advances one spell every 20 world ticks (1 second),
 * walks the grimoire list in order and never mutates the player's persistent spell selection.
 */
public final class GrimoireDemoSession {

    public static final int TICKS_PER_SPELL = 20; // 1 second at Hytale's 20 ticks/s
    public static final int MAX_CASTS_PER_SPELL = 4;

    private final List<String> spells;
    private int index = 0;
    private int elapsedTicks = 0;
    private int castsThisSpell = 0;
    private int totalCasts = 0;
    private boolean finished = false;

    public GrimoireDemoSession(List<String> spells) {
        if (spells == null || spells.isEmpty()) {
            throw new IllegalArgumentException("spells must not be empty");
        }
        this.spells = List.copyOf(spells);
    }

    /**
     * Advances one world tick. Returns true when the current spell changed (including the final
     * transition to finished) so callers can send feedback only at boundaries.
     */
    public boolean tick() {
        if (finished) return false;
        elapsedTicks++;
        if (elapsedTicks < TICKS_PER_SPELL) return false;

        elapsedTicks = 0;
        index++;
        castsThisSpell = 0;
        if (index >= spells.size()) {
            finished = true;
            return true;
        }
        return true;
    }

    public boolean isFinished() {
        return finished;
    }

    /** Current spell id, or null once the full cycle has finished. */
    public String currentSpellId() {
        return finished ? null : spells.get(index);
    }

    public int spellNumber() {
        return finished ? spells.size() : index + 1;
    }

    public int totalSpells() {
        return spells.size();
    }

    public int remainingTicksInSpell() {
        return finished ? 0 : Math.max(0, TICKS_PER_SPELL - elapsedTicks);
    }

    public int remainingSecondsInSpell() {
        if (finished) return 0;
        return Math.max(1, (remainingTicksInSpell() + TICKS_PER_SPELL - 1) / TICKS_PER_SPELL);
    }

    public int castsThisSpell() {
        return castsThisSpell;
    }

    public int castsLimit() {
        return MAX_CASTS_PER_SPELL;
    }

    public int totalCasts() {
        return totalCasts;
    }

    public boolean canCast() {
        return !finished && castsThisSpell < MAX_CASTS_PER_SPELL;
    }

    /** Reserves one demo cast for the current spell. */
    public boolean tryConsumeCast() {
        if (!canCast()) return false;
        castsThisSpell++;
        totalCasts++;
        return true;
    }

    /** Releases a reserved cast when the cast failed before applying effects. */
    public void rollbackCast() {
        if (castsThisSpell > 0) castsThisSpell--;
        if (totalCasts > 0) totalCasts--;
    }
}
