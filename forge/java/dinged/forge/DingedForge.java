package dinged.forge;

import dinged.Dinged;
import dinged.config.ConfigScreen;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.logging.Level;

@Mod("dinged")
public final class DingedForge {
    public DingedForge() {
        this(null);
    }

    public DingedForge(FMLJavaModLoadingContext context) {
        try {
            ClassLoader loader = getClass().getClassLoader();
            Class<?> client = Class.forName("net.minecraft.client.Minecraft", false, loader);
            if (present(loader, "net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent")) {
                Forge13Ticks.register(client);
            } else if (present(loader, "net.minecraft.client.audio.SimpleSound")) {
                LegacyTicks.register(client);
            }
            registerScreen(context);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Dinged.LOG.log(Level.WARNING, "Could not initialize the Forge client integration", ex);
        }
    }

    private static boolean present(ClassLoader loader, String name) {
        try {
            Class.forName(name, false, loader);
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    private static void registerScreen(Object context) throws ReflectiveOperationException {
        Class<?> api = Class.forName("net.minecraftforge.fml.ModLoadingContext");
        if (!api.isInstance(context)) context = api.getMethod("get").invoke(null);
        BiFunction<Object, Object, Object> open = (client, parent) -> ConfigScreen.open(parent);
        for (String name : new String[]{"net.minecraftforge.client.ConfigScreenHandler$ConfigScreenFactory",
                "net.minecraftforge.client.ConfigGuiHandler$ConfigGuiFactory",
                "net.minecraftforge.fmlclient.ConfigGuiHandler$ConfigGuiFactory"}) {
            try {
                Class<?> type = Class.forName(name);
                Object factory = type.getConstructor(BiFunction.class).newInstance(open);
                api.getMethod("registerExtensionPoint", Class.class, Supplier.class)
                        .invoke(context, type, (Supplier<?>) () -> factory);
                return;
            } catch (ClassNotFoundException ignored) {
            }
        }
        Class<?> point = Class.forName("net.minecraftforge.fml.ExtensionPoint");
        api.getMethod("registerExtensionPoint", point, Supplier.class)
                .invoke(context, point.getField("CONFIGGUIFACTORY").get(null), (Supplier<?>) () -> open);
    }
}
