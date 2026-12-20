package dev.modreloader.hotadd;

/** System-property switches that enable opt-in compatibility patches. */
public final class CompatProperties {
    public static final String MODERN_UI_ADAPTER = "modreloader.modernuiAdapter";
    public static final String SODIUM_BOOTSTRAP = "modreloader.sodiumBootstrap";

    private CompatProperties() {
    }

    public static boolean enabled(String property) {
        return Boolean.parseBoolean(System.getProperty(property, "false"));
    }
}
