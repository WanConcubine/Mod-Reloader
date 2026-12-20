package dev.modreloader.hotadd;

import dev.modreloader.ModReloader;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The registry of {@link CompatPatch}es, fired by the engine at fixed
 * {@link HookPoint}s.
 *
 * <p>A plain ordered list, not a plugin framework: built-in patches are created
 * in the static block, a side-specific patch (e.g. a client-only screen
 * redirect) registers itself from its bootstrap. Registration order is the
 * execution order; duplicate names are ignored so a double bootstrap cannot run
 * a patch twice.
 */
public final class CompatPatches {
    /** A patch that stopped the add; returned by {@link #fire}. */
    public record Stop(CompatPatch patch, PatchResult result) {
    }

    /** Log sink; tests pass a no-op so the registry stays loadable without the game. */
    interface Reporter {
        void warn(String message);

        void error(String message, Throwable error);
    }

    private static final Reporter LOGGING = new Reporter() {
        @Override
        public void warn(String message) {
            ModReloader.LOGGER.warn(message);
        }

        @Override
        public void error(String message, Throwable error) {
            ModReloader.LOGGER.error(message, error);
        }
    };

    private static final List<CompatPatch> REGISTRY = new CopyOnWriteArrayList<>();

    static {
        register(new ModernUIAdapter());
        register(new XaeroLibChannels());
        register(new SodiumBootstrap());
    }

    private CompatPatches() {
    }

    public static void register(CompatPatch patch) {
        Objects.requireNonNull(patch, "patch");
        for (CompatPatch existing : REGISTRY) {
            if (existing.name().equals(patch.name())) {
                LOGGING.warn("[ModReloader] compat patch '" + patch.name()
                        + "' is already registered; ignoring the duplicate");
                return;
            }
        }
        REGISTRY.add(patch);
    }

    /** Snapshot of all registered patches in execution order. */
    public static List<CompatPatch> all() {
        return List.copyOf(REGISTRY);
    }

    /** Fires every matching patch at {@code point}; returns the first stop, or null. */
    public static Stop fire(HookPoint point, HookContext ctx) {
        return fire(REGISTRY, point, ctx, LOGGING);
    }

    static Stop fire(List<? extends CompatPatch> patches, HookPoint point, HookContext ctx) {
        return fire(patches, point, ctx, LOGGING);
    }

    static Stop fire(List<? extends CompatPatch> patches, HookPoint point, HookContext ctx,
                     Reporter reporter) {
        for (CompatPatch patch : patches) {
            if (!patch.matches(point, ctx)) {
                continue;
            }
            PatchResult result;
            try {
                result = patch.apply(point, ctx);
            } catch (Throwable t) {
                reporter.error("[ModReloader] compat patch '" + patch.name() + "' threw on " + point, t);
                result = patch.severity() == CompatPatch.Severity.REQUIRED
                        ? PatchResult.fail(t.getClass().getSimpleName() + ": " + t.getMessage())
                        : PatchResult.bestEffort(
                                "threw " + t.getClass().getSimpleName() + ": " + t.getMessage());
            }
            if (result == null) {
                continue;
            }
            switch (result.kind()) {
                case OK -> {
                }
                case BEST_EFFORT -> reporter.warn(
                        "[ModReloader] " + patch.name() + " patch (best effort): " + result.message());
                case FAIL, RESTART -> {
                    return new Stop(patch, result);
                }
            }
        }
        return null;
    }
}
