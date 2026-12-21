package dinged;

public enum Notification {
    GAME("gameLoaded", "Game loaded", "Startup sound"),
    WORLD("worldLoaded", "World loaded", "World sound"),
    SAVE("worldSaved", "World saved", "Save sound"),
    RESOURCES("resourcesLoaded", "Resources reloaded", "Reload sound");

    public final String key;
    public final String label;
    public final String soundLabel;

    Notification(String key, String label, String soundLabel) {
        this.key = key;
        this.label = label;
        this.soundLabel = soundLabel;
    }
}
