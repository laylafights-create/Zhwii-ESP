package myesp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Top-right panel: nearest chests with a direction arrow and distance. */
class ChestList {
    private static final int W = 140, HEAD = 20, ROW = 24, MAX = 5;

    static void init(MyEsp esp) {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("myesp", "chest_list"),
                (graphics, delta) -> draw(esp, graphics));
    }

    private static void draw(MyEsp esp, GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 eye = mc.player.getEyePosition(partial);

        List<BlockPos> all = new ArrayList<>(esp.chests());
        all.sort(Comparator.comparingDouble(p -> Vec3.atCenterOf(p).distanceToSqr(eye)));
        List<BlockPos> rows = new ArrayList<>();
        int total = 0;
        List<BlockPos> counted = new ArrayList<>();
        for (BlockPos p : all) {
            // The two halves of a double chest count once.
            if (counted.stream().anyMatch(q -> q.getY() == p.getY() && q.distManhattan(p) == 1
                    && mc.level.getBlockState(q).getBlock() == mc.level.getBlockState(p).getBlock())) continue;
            counted.add(p);
            total++;
            if (rows.size() < MAX) rows.add(p);
        }
        if (total == 0) return;

        int x = g.guiWidth() - W - 6, y = 6;
        g.fill(x, y, x + W, y + HEAD + rows.size() * ROW + 2, 0x99101010);
        g.text(mc.font, "RƯƠNG (" + total + ")", x + 6, y + 6, 0xFFFFAA00, true);

        int ry = y + HEAD;
        for (BlockPos p : rows) {
            Vec3 c = Vec3.atCenterOf(p);
            g.fill(x + 3, ry, x + W - 3, ry + ROW - 2, 0x22FFFFFF);

            // 0 degrees = straight ahead, clockwise = to the right.
            float yaw = (float) Math.toDegrees(Math.atan2(-(c.x - eye.x), c.z - eye.z));
            float rel = yaw - mc.player.getViewYRot(partial);
            var pose = g.pose();
            pose.pushMatrix();
            pose.translate(x + 13, ry + 11);
            pose.rotate((float) Math.toRadians(rel));
            for (int i = 0; i < 5; i++) g.fill(-i, i - 6, i + 1, i - 5, 0xFFFFAA00);
            g.fill(-1, -1, 2, 6, 0xFFFFAA00);
            pose.popMatrix();

            List<ItemStack> items = ChestInfo.items(mc, p);
            String info = items == null ? "Chưa mở"
                    : items.isEmpty() ? "Trống" : items.size() + " loại đồ";
            int dy = p.getY() - mc.player.blockPosition().getY();
            String height = dy == 0 ? "" : dy > 0 ? " ▲" + dy : " ▼" + (-dy);
            g.text(mc.font, (int) Math.sqrt(c.distanceToSqr(eye)) + "m" + height, x + 25, ry + 3, 0xFFFFFFFF, true);
            g.text(mc.font, info, x + 25, ry + 13, 0xFFAAAAAA, true);
            if (items != null)
                for (int i = 0; i < Math.min(3, items.size()); i++) g.item(items.get(i), x + W - 22 - i * 17, ry + 3);
            ry += ROW;
        }
    }
}
