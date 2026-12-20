package dev.modreloader.hotadd;

/**
 * A version-pinned compatibility patch for one mod's hot-add side effects
 * (ModernUI's renderer init, XaeroLib's frozen registries, Sodium's bootstrap,
 * Embeddium's video-settings redirect).
 *
 * <p>Patches are strategy objects registered in {@link CompatPatches}; the engine
 * only fires hook points and never names a patch class, so adding one does not
 * touch {@link HotAddEngine}. The matching key, the enabled switch and the
 * failure policy all live in the patch itself instead of being spread over the
 * engine and the side hooks.
 */
public interface CompatPatch {
    enum Severity {
        /** An unexpected throw fails the add. */
        REQUIRED,
        /** An unexpected throw is logged and the add continues. */
        BEST_EFFORT
    }

    /** Stable id used in logs, failure messages and diagnostics. */
    String name();

    default Severity severity() {
        return Severity.BEST_EFFORT;
    }

    /** Whether this patch does anything at {@code point} for this add. */
    default boolean matches(HookPoint point, HookContext ctx) {
        return true;
    }

    /**
     * Runs the patch at {@code point}. Return {@link PatchResult#ok()} when there is
     * nothing to do; register any undo action on {@link HookContext#rollback()}.
     */
    PatchResult apply(HookPoint point, HookContext ctx) throws Exception;
}
