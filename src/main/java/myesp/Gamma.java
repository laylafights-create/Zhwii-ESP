package myesp;

import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

// Vanilla limits gamma to 0..1, so write the option's field directly.
class Gamma {
    private static Double original; // the player's own brightness while fullbright is on

    static void apply(Minecraft mc, Config c) {
        OptionInstance<Double> option = mc.options.gamma();
        if (c.fullbright) {
            if (original == null) original = option.get();
            set(option, (double) c.gamma);
        } else if (original != null) {
            set(option, original);
            original = null;
        }
    }

    private static void set(OptionInstance<Double> option, Double value) {
        try {
            Field field = OptionInstance.class.getDeclaredField("value");
            field.setAccessible(true);
            field.set(option, value);
        } catch (ReflectiveOperationException e) {
            System.err.println("[myesp] Cannot set gamma: " + e);
        }
    }
}
