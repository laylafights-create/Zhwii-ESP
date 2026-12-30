package myesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Coordinates, FPS, last death point and low-durability warnings. Toggle with K. */
class InfoHud {
    private static boolean shown = true;
    private static BlockPos death;

    static void init(KeyMapping.Category category) {
        KeyMapping key = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("Bat/tat thong tin", InputConstants.KEY_K, category));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) shown = !shown;
            if (mc.level == null) death = null;
            else if (mc.player != null && mc.player.isDeadOrDying()) death = mc.player.blockPosition();
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("myesp", "info"),
                (graphics, delta) -> draw(graphics));
    }

    private static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!shown || mc.player == null || mc.level == null) return;
        BlockPos p = mc.player.blockPosition();
        int y = 6;
        y = line(g, mc, "XYZ " + p.getX() + " " + p.getY() + " " + p.getZ()
                + " (" + mc.player.getDirection().getName() + ")", 0xFFFFFFFF, y);
        if (mc.level.dimension() == Level.NETHER)
            y = line(g, mc, "Overworld: " + p.getX() * 8 + " " + p.getZ() * 8, 0xFF88FF88, y);
        else if (mc.level.dimension() == Level.OVERWORLD)
            y = line(g, mc, "Nether: " + Math.floorDiv(p.getX(), 8) + " " + Math.floorDiv(p.getZ(), 8), 0xFFFF8888, y);
        y = line(g, mc, "FPS " + mc.getFps(), 0xFFAAAAAA, y);
        if (death != null)
            y = line(g, mc, "Chết tại " + death.getX() + " " + death.getY() + " " + death.getZ(), 0xFFFFAA00, y);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack s = mc.player.getItemBySlot(slot);
            if (!s.isDamageableItem()) continue;
            int left = s.getMaxDamage() - s.getDamageValue();
            if (left * 10 < s.getMaxDamage())
                y = line(g, mc, "Sắp hỏng: " + s.getHoverName().getString() + " (" + left + ")", 0xFFFF5555, y);
        }
    }

    private static int line(GuiGraphicsExtractor g, Minecraft mc, String text, int color, int y) {
        g.text(mc.font, text, 6, y, color, true);
        return y + 11;
    }
}
