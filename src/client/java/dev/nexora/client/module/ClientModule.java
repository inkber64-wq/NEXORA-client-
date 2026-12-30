package dev.nexora.client.module;

public final class ClientModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;
    private float visualProgress;

    public ClientModule(String name, String description, ModuleCategory category, boolean enabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabled;
        this.visualProgress = enabled ? 1.0f : 0.0f;
    }

    public String name() { return name; }
    public String description() { return description; }
    public ModuleCategory category() { return category; }
    public boolean enabled() { return enabled; }
    public void toggle() { enabled = !enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public float visualProgress() { return visualProgress; }
    public void animate(float deltaSeconds) {
        float target = enabled ? 1.0f : 0.0f;
        float step = Math.min(1.0f, Math.max(0.0f, deltaSeconds) * 12.0f);
        visualProgress += (target - visualProgress) * step;
        if (Math.abs(target - visualProgress) < 0.002f) visualProgress = target;
    }
}
