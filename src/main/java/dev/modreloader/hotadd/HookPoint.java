package dev.modreloader.hotadd;

/**
 * Points in one hot-add where a compatibility patch may run, in flow order.
 *
 * <p>Each point corresponds to a fixed place in {@link HotAddEngine} where the
 * old per-mod adapters used to be called directly. The order of the points is
 * part of the contract: a patch may only do work whose preconditions hold at
 * that point (e.g. a mod's classes are already on the game layer at
 * {@link #BEFORE_CONSTRUCT}, containers exist at {@link #AFTER_CONSTRUCT}).
 */
public enum HookPoint {
    /** Before the mod is registered/constructed (ids known, containers not yet). */
    BEFORE_CONSTRUCT,
    /** After construction + custom/datapack registry replay, before the registry commit. */
    AFTER_CONSTRUCT,
    /** After the client-side setup replay, before payload adaptation and command replay. */
    AFTER_CLIENT_STARTUP,
    /** After the data pack reload, before the add is reported as successful. */
    AFTER_DATAPACK,
    /** The add completed; only non-failing cleanup belongs here. */
    AFTER_SUCCESS
}
