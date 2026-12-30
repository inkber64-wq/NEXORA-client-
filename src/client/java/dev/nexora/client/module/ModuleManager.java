package dev.nexora.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<>();

    public ModuleManager() {
        // Combat: informational only; no automated attacks or target manipulation.
        add("Attack Cooldown", "Shows the vanilla attack cooldown", ModuleCategory.COMBAT, true);

        // Movement: state indicators only; movement remains under player control.
        add("Sprint Status", "Shows whether sprint is currently active", ModuleCategory.MOVEMENT, true);

        // Visuals: local HUD information.
        add("FPS", "Displays the current frame rate", ModuleCategory.VISUALS, true);
        add("Coordinates", "Displays your current XYZ position", ModuleCategory.VISUALS, true);
        add("Active Modules", "Lists enabled NEXORA modules", ModuleCategory.VISUALS, true);
        add("Potion Effects", "Displays active status effects", ModuleCategory.VISUALS, true);

        // Player and Misc are ready for additional real modules in later iterations.
        add("Session Timer", "Displays time since joining the current world", ModuleCategory.MISC, true);
    }

    private void add(String name, String description, ModuleCategory category, boolean enabled) {
        modules.add(new ClientModule(name, description, category, enabled));
    }

    public List<ClientModule> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<ClientModule> in(ModuleCategory category) {
        return modules.stream().filter(module -> module.category() == category).toList();
    }

    public ClientModule find(String name) {
        return modules.stream().filter(module -> module.name().equals(name)).findFirst().orElse(null);
    }
}
