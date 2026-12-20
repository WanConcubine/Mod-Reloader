package dev.modreloader.hotadd;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * What one add exposes to a {@link CompatPatch} at a {@link HookPoint}.
 *
 * <p>{@code containers} holds the add's {@code ModContainer} instances but is
 * typed as {@code List<?>}: the contract stays loadable without the game so the
 * registry can be unit-tested. Patches that need the concrete type filter it.
 */
public final class HookContext {
    private final Set<String> ids;
    private final Path primaryJar;
    private final List<?> containers;
    private final Rollback rollback;

    public HookContext(Set<String> ids, Path primaryJar, List<?> containers,
                       Rollback rollback) {
        this.ids = ids == null ? Set.of() : Set.copyOf(ids);
        this.primaryJar = primaryJar;
        this.containers = containers == null ? List.of() : List.copyOf(containers);
        this.rollback = rollback;
    }

    public Set<String> ids() {
        return ids;
    }

    /** The jar actually being added (after wrapper unwrapping), or null before it is resolved. */
    public Path primaryJar() {
        return primaryJar;
    }

    /** Containers built so far (as {@code ModContainer} instances); empty before the MODLIST stage. */
    public List<?> containers() {
        return containers;
    }

    /** The current attempt's undo stack; patches that mutate state must register their undo here. */
    public Rollback rollback() {
        return rollback;
    }
}
