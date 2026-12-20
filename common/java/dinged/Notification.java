package dinged;

public enum Notification {
    GAME("gameLoaded", "Game loaded"),
    WORLD("worldLoaded", "World loaded"),
    SAVE("worldSaved", "World saved"),
    RESOURCES("resourcesLoaded", "Resources reloaded");

    public final String key;
    public final String label;

    Notification(String key, String label) {
        this.key = key;
        this.label = label;
    }
}
