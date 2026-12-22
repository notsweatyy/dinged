public final class mod_Dinged extends BaseMod {
    public mod_Dinged() {
        try {
            BaseMod.class.getMethod("load");
        } catch (NoSuchMethodException early) {
            try {
                ModLoader.class.getMethod("SetInGUIHook", BaseMod.class, boolean.class, boolean.class);
                load();
            } catch (NoSuchMethodException noTicks) {
                EarlyMenu.startWatching();
            }
        }
    }

    public String Version() {
        return getVersion();
    }

    public String getVersion() {
        return "a1.1.2_01-1.6.2";
    }

    public void load() {
        if (EarlyMenu.needsWatcher(BaseMod.class)) {
            EarlyMenu.startWatching();
            return;
        }
        try {
            ModLoader.setInGameHook(this, true, true);
            ModLoader.setInGUIHook(this, true, false);
        } catch (NoSuchMethodError older) {
            ModLoader.SetInGameHook(this, true, true);
            ModLoader.SetInGUIHook(this, true, false);
        }
    }
}
