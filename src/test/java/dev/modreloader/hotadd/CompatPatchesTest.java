package dev.modreloader.hotadd;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The patch registry contract is pure, so it is pinned here without a game. */
class CompatPatchesTest {
    private static final HookContext CONTEXT =
            new HookContext(Set.of("examplemod"), null, List.of(), new Rollback());
    private static final CompatPatches.Reporter SILENT = new CompatPatches.Reporter() {
        @Override
        public void warn(String message) {
        }

        @Override
        public void error(String message, Throwable error) {
        }
    };

    private static final class RecordingPatch implements CompatPatch {
        private final String name;
        private final Severity severity;
        private final boolean match;
        private final List<HookPoint> seen = new ArrayList<>();
        private PatchResult result = PatchResult.ok();
        private RuntimeException failure;

        RecordingPatch(String name, boolean match) {
            this(name, Severity.BEST_EFFORT, match);
        }

        RecordingPatch(String name, Severity severity, boolean match) {
            this.name = name;
            this.severity = severity;
            this.match = match;
        }

        RecordingPatch returns(PatchResult result) {
            this.result = result;
            return this;
        }

        RecordingPatch throwsOnApply(RuntimeException failure) {
            this.failure = failure;
            return this;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public Severity severity() {
            return severity;
        }

        @Override
        public boolean matches(HookPoint point, HookContext ctx) {
            return match;
        }

        @Override
        public PatchResult apply(HookPoint point, HookContext ctx) {
            seen.add(point);
            if (failure != null) {
                throw failure;
            }
            return result;
        }
    }

    @Test
    void builtInPatchesHaveUniqueNames() {
        List<String> names = CompatPatches.all().stream().map(CompatPatch::name).toList();
        assertEquals(names.size(), Set.copyOf(names).size(), "duplicate patch names: " + names);
        assertTrue(names.containsAll(List.of("modernui", "xaero-lib", "sodium")), names.toString());
    }

    @Test
    void fireRunsMatchingPatchesInOrder() {
        RecordingPatch first = new RecordingPatch("first", true);
        RecordingPatch skipped = new RecordingPatch("skipped", false);
        RecordingPatch second = new RecordingPatch("second", true);

        CompatPatches.Stop stop = CompatPatches.fire(List.of(first, skipped, second),
                HookPoint.BEFORE_CONSTRUCT, CONTEXT, SILENT);

        assertNull(stop);
        assertEquals(List.of(HookPoint.BEFORE_CONSTRUCT), first.seen);
        assertTrue(skipped.seen.isEmpty());
        assertEquals(List.of(HookPoint.BEFORE_CONSTRUCT), second.seen);
    }

    @Test
    void bestEffortResultDoesNotStopLaterPatches() {
        RecordingPatch first = new RecordingPatch("first", true)
                .returns(PatchResult.bestEffort("partial"));
        RecordingPatch second = new RecordingPatch("second", true);

        assertNull(CompatPatches.fire(List.of(first, second),
                HookPoint.AFTER_CLIENT_STARTUP, CONTEXT, SILENT));
        assertEquals(1, second.seen.size());
    }

    @Test
    void failStopsAndReportsThePatch() {
        RecordingPatch first = new RecordingPatch("first", true)
                .returns(PatchResult.fail("broken"));
        RecordingPatch second = new RecordingPatch("second", true);

        CompatPatches.Stop stop = CompatPatches.fire(List.of(first, second),
                HookPoint.AFTER_CONSTRUCT, CONTEXT, SILENT);

        assertNotNull(stop);
        assertEquals("first", stop.patch().name());
        assertEquals(PatchResult.Kind.FAIL, stop.result().kind());
        assertEquals("broken", stop.result().message());
        assertTrue(second.seen.isEmpty());
    }

    @Test
    void restartKindIsPropagated() {
        RecordingPatch patch = new RecordingPatch("modernui", true)
                .returns(PatchResult.restart("font field missing"));

        CompatPatches.Stop stop = CompatPatches.fire(List.of(patch),
                HookPoint.AFTER_CLIENT_STARTUP, CONTEXT, SILENT);

        assertNotNull(stop);
        assertEquals(PatchResult.Kind.RESTART, stop.result().kind());
    }

    @Test
    void requiredPatchThrowBecomesFail() {
        RecordingPatch patch = new RecordingPatch("required", CompatPatch.Severity.REQUIRED, true)
                .throwsOnApply(new IllegalStateException("boom"));

        CompatPatches.Stop stop = CompatPatches.fire(List.of(patch),
                HookPoint.BEFORE_CONSTRUCT, CONTEXT, SILENT);

        assertNotNull(stop);
        assertEquals(PatchResult.Kind.FAIL, stop.result().kind());
        assertTrue(stop.result().message().contains("boom"));
    }

    @Test
    void bestEffortPatchThrowIsSwallowed() {
        RecordingPatch first = new RecordingPatch("noisy", true)
                .throwsOnApply(new IllegalStateException("expected"));
        RecordingPatch second = new RecordingPatch("second", true);

        assertNull(CompatPatches.fire(List.of(first, second),
                HookPoint.AFTER_DATAPACK, CONTEXT, SILENT));
        assertEquals(1, second.seen.size());
    }
}
