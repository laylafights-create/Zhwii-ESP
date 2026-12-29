package myesp;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

class TargetScreen extends Screen {
    private static final int[] PALETTE = {
            0xFFAA00, 0xAA00FF, 0x55FF55, 0x55FFFF, 0xFFFF55, 0xFF55FF,
            0xAAAAAA, 0x5555FF, 0xFF5555, 0xFFFFFF
    };
    private static final String[] NAMES = {
            "Cam", "Tím", "Xanh lá", "Cyan", "Vàng", "Hồng", "Xám", "Xanh dương", "Đỏ", "Trắng"
    };

    private final MyEsp esp;
    private final Screen parent;

    TargetScreen(MyEsp esp, Screen parent) {
        super(Component.literal("Loại block và màu"));
        this.esp = esp;
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = esp.config;
        int left = width / 2 - 155;
        int y = 20;
        addRenderableWidget(new StringWidget(left, 6, 310, 12, title, font));

        for (Target t : Target.values()) {
            addRenderableWidget(Button.builder(toggleLabel(t), b -> {
                c.on.put(t, !c.on.get(t));
                b.setMessage(toggleLabel(t));
            }).bounds(left, y, 200, 20).build());
            addRenderableWidget(Button.builder(colorLabel(t), b -> {
                c.color.put(t, PALETTE[(colorIndex(t) + 1) % PALETTE.length]);
                b.setMessage(colorLabel(t));
            }).bounds(left + 206, y, 104, 20).build());
            y += 21;
        }
        addRenderableWidget(Button.builder(Component.literal("Quay lại"), b -> onClose())
                .bounds(width / 2 - 75, y + 2, 150, 20).build());
    }

    private Component toggleLabel(Target t) {
        return Component.literal(t.label + ": " + (esp.config.on.get(t) ? "Bật" : "Tắt"));
    }

    // -1 for a custom color typed into the config file.
    private int colorIndex(Target t) {
        for (int i = 0; i < PALETTE.length; i++)
            if (PALETTE[i] == esp.config.color.get(t)) return i;
        return -1;
    }

    private Component colorLabel(Target t) {
        int i = colorIndex(t);
        return Component.literal(i < 0 ? "Tùy chỉnh" : NAMES[i]).withColor(esp.config.color.get(t));
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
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
