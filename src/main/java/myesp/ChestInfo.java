package myesp;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Remembers the chests you opened and lists their items when you look at them again. */
class ChestInfo {
    private static final Map<String, List<ItemStack>> seen = new HashMap<>();
    private static String looking; // last chest under the crosshair
    private static String other;   // other half of a double chest

    private static MyEsp esp;

    static void init(MyEsp mod) {
        esp = mod;
        ClientTickEvents.END_CLIENT_TICK.register(ChestInfo::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("myesp", "chest_info"),
                (graphics, delta) -> draw(graphics));
    }

    private static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            seen.clear();
            looking = other = null;
            return;
        }
        if (mc.player.containerMenu instanceof ChestMenu menu) {
            if (looking == null) return;
            // Total per item type
            Map<net.minecraft.world.item.Item, ItemStack> total = new LinkedHashMap<>();
            for (int i = 0; i < menu.getRowCount() * 9; i++) {
                ItemStack s = menu.slots.get(i).getItem();
                if (s.isEmpty()) continue;
                ItemStack old = total.get(s.getItem());
                if (old == null) total.put(s.getItem(), s.copy());
                else old.setCount(old.getCount() + s.getCount());
            }
            List<ItemStack> items = new ArrayList<>(total.values());
            seen.put(looking, items);
            if (other != null) seen.put(other, items);
            return;
        }
        looking = other = null;
        if (!(mc.hitResult instanceof BlockHitResult hit)) return;
        BlockPos pos = hit.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        boolean chest = state.getBlock() instanceof ChestBlock;
        if (!chest && !(state.getBlock() instanceof EnderChestBlock)) return;
        looking = key(mc, pos);
        if (chest && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE)
            other = key(mc, pos.relative(ChestBlock.getConnectedDirection(state)));
    }

    static List<ItemStack> items(Minecraft mc, BlockPos pos) {
        return seen.get(key(mc, pos));
    }

    private static String key(Minecraft mc, BlockPos pos) {
        return mc.level.dimension() + ":" + pos.asLong();
    }

    /** The chest closest to the crosshair (within about 5 degrees), where its tracer ends. */
    private static BlockPos aimed(Minecraft mc) {
        Vec3 eye = mc.player.getEyePosition(1.0F);
        Vec3 view = mc.player.getViewVector(1.0F);
        BlockPos best = null;
        double bestDot = 0.996;
        for (BlockPos pos : esp.chests()) {
            double dot = Vec3.atCenterOf(pos).subtract(eye).normalize().dot(view);
            if (dot > bestDot) {
                bestDot = dot;
                best = pos;
            }
        }
        return best;
    }

    private static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.containerMenu instanceof ChestMenu) return;
        BlockPos pos = aimed(mc);
        if (pos == null) return;
        List<ItemStack> items = seen.get(key(mc, pos));
        int x = g.guiWidth() / 2 + 14;
        int y = g.guiHeight() / 2 - 8;
        int meters = (int) Math.sqrt(pos.distSqr(mc.player.blockPosition()));
        int top = g.guiHeight() / 2 - (items == null ? 0 : Math.min(items.size(), 8) * 9) - 12;
        g.text(mc.font, "Rương cách " + meters + "m", x, top, 0xFFFFAA00, true);
        if (items == null) {
            g.text(mc.font, "Mở rương để xem", x, y, 0xFFAAAAAA, true);
            return;
        }
        if (items.isEmpty()) {
            g.text(mc.font, "Rương trống", x, y, 0xFFAAAAAA, true);
            return;
        }
        int shown = Math.min(items.size(), 8);
        y = g.guiHeight() / 2 - shown * 9;
        for (int i = 0; i < shown; i++, y += 18) {
            ItemStack s = items.get(i);
            g.item(s, x, y);
            g.text(mc.font, s.getHoverName().getString() + " x" + s.getCount(), x + 20, y + 4, 0xFFFFFFFF, true);
        }
        if (items.size() > shown)
            g.text(mc.font, "+" + (items.size() - shown) + " loại khác", x, y + 2, 0xFFAAAAAA, true);
    }
}
