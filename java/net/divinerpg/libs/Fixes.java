package net.divinerpg.libs;

/**
 * Marks a DivineRPG build that carries the fixes of this branch (see FIXES.md). Add-ons that patch these bugs at load time
 * (DivineRPG Extended) look for this class and leave the fixed code alone.
 */
public final class Fixes {

    /** Raised when a fix that add-ons should know about is added. */
    public static final int VERSION = 1;

    private Fixes() {}
}
