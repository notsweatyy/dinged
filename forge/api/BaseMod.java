public abstract class BaseMod {
    public abstract void load();
    public abstract String getVersion();
}

class ModLoader {
    public static native void SetInGameHook(BaseMod mod, boolean enable, boolean clock);
    public static native void SetInGUIHook(BaseMod mod, boolean enable, boolean clock);
    public static native void setInGameHook(BaseMod mod, boolean enable, boolean clock);
    public static native void setInGUIHook(BaseMod mod, boolean enable, boolean clock);
}

class ug {}
class vl {}
class vp {}
