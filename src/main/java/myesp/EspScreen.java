package myesp;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

class EspScreen extends Screen {
    private final MyEsp esp;

    EspScreen(MyEsp esp) {
        super(Component.literal("Cài đặt Zhwii Esp"));
        this.esp = esp;
    }

    @Override
    protected void init() {
        Config c = esp.config;
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        int y = Math.max(24, height / 2 - 80);

        addRenderableWidget(new StringWidget(left, y - 18, 310, 12, title, font));

        toggle(left, y, "ESP", () -> c.enabled, () -> c.enabled = !c.enabled);
        toggle(right, y, "Nhìn xuyên tường", () -> c.throughWalls, () -> c.throughWalls = !c.throughWalls);

        addRenderableWidget(new IntSlider(left, y + 24, 150, 1, 32, 1, c.radius,
                v -> "Bán kính: " + v + " chunk", v -> c.radius = v));
        addRenderableWidget(new IntSlider(right, y + 24, 150, 0, 256, 8, c.vertical,
                v -> v == 0 ? "Cao/thấp: tất cả" : "Cao/thấp: ±" + v, v -> c.vertical = v));

        addRenderableWidget(new IntSlider(left, y + 48, 150, 1, 8, 1, c.lineWidth,
                v -> "Độ dày viền: " + v, v -> c.lineWidth = v));
        addRenderableWidget(new IntSlider(right, y + 48, 150, 0, 80, 5, c.fillPercent,
                v -> "Tô khối: " + v + "%", v -> c.fillPercent = v));

        addRenderableWidget(new IntSlider(left, y + 72, 150, 1, 20, 1, c.scanHalfSeconds,
                v -> "Quét mỗi: " + v / 2.0 + " giây", v -> c.scanHalfSeconds = v));
        addRenderableWidget(new IntSlider(right, y + 72, 150, 100, 5000, 100, c.maxBlocks,
                v -> "Tối đa: " + v + " block", v -> c.maxBlocks = v));

        toggle(left, y + 96, "Đường chỉ hướng", () -> c.tracers, () -> c.tracers = !c.tracers);
        button(right, y + 96, "Loại block & màu...", () -> minecraft.gui.setScreen(new TargetScreen(esp, this)));

        toggle(left, y + 120, "Nhìn trong tối", () -> c.fullbright, () -> c.fullbright = !c.fullbright);
        addRenderableWidget(new IntSlider(right, y + 120, 150, 1, 15, 1, c.gamma,
                v -> "Gamma: " + v * 100 + "%", v -> c.gamma = v));

        toggle(left, y + 144, "ESP người chơi (khán giả)", () -> c.playerEsp, () -> c.playerEsp = !c.playerEsp);

        button(left, y + 172, "Khôi phục mặc định", () -> {
            esp.config = new Config();
            rebuildWidgets();
        });
        button(right, y + 172, "Xong", this::onClose);
    }

    private void toggle(int x, int y, String name, BooleanSupplier state, Runnable flip) {
        addRenderableWidget(Button.builder(label(name, state.getAsBoolean()), b -> {
            flip.run();
            b.setMessage(label(name, state.getAsBoolean()));
        }).bounds(x, y, 150, 20).build());
    }

    private void button(int x, int y, String name, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(name), b -> action.run())
                .bounds(x, y, 150, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "Bật" : "Tắt"));
    }

    @Override
    public void removed() {
        esp.config.save();
        esp.requestScan();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
