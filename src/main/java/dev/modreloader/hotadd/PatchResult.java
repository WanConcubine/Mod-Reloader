package dev.modreloader.hotadd;

/**
 * What a {@link CompatPatch} reports back to {@link CompatPatches#fire}.
 *
 * <p>{@link Kind#FAIL} stops the add cleanly (nothing irreversible yet);
 * {@link Kind#RESTART} additionally asks the engine to relaunch the client
 * because the patch already started state that cannot be unwound;
 * {@link Kind#BEST_EFFORT} is only logged and the add continues.
 */
public record PatchResult(Kind kind, String message) {
    public enum Kind { OK, FAIL, RESTART, BEST_EFFORT }

    private static final PatchResult OK = new PatchResult(Kind.OK, "");

    public static PatchResult ok() {
        return OK;
    }

    public static PatchResult fail(String message) {
        return new PatchResult(Kind.FAIL, message == null ? "" : message);
    }

    public static PatchResult restart(String message) {
        return new PatchResult(Kind.RESTART, message == null ? "" : message);
    }

    public static PatchResult bestEffort(String message) {
        return new PatchResult(Kind.BEST_EFFORT, message == null ? "" : message);
    }
}
