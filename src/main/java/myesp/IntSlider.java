package myesp;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

class IntSlider extends AbstractSliderButton {
    private final int min;
    private final int max;
    private final int step;
    private final IntFunction<String> label;
    private final IntConsumer setter;

    IntSlider(int x, int y, int width, int min, int max, int step, int current,
              IntFunction<String> label, IntConsumer setter) {
        super(x, y, width, 20, Component.empty(), (double) (current - min) / (max - min));
        this.min = min;
        this.max = max;
        this.step = step;
        this.label = label;
        this.setter = setter;
        updateMessage();
    }

    private int current() {
        return min + (int) Math.round(value * (max - min) / step) * step;
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label.apply(current())));
    }

    @Override
    protected void applyValue() {
        setter.accept(current());
    }
}
