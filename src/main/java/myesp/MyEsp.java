package myesp;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MyEsp implements ClientModInitializer {
    private record Hit(BlockPos pos, Target target, double distanceSq) {}

    Config config;
    private final List<Hit> found = new ArrayList<>();
    private int ticks;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("myesp", "main"));
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("Bat/tat ESP", InputConstants.KEY_G, category));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("Mo menu ESP", InputConstants.KEY_H, category));

        KeyMapping bright = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("Bat/tat nhin trong toi", InputConstants.KEY_J, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (bright.consumeClick()) {
                config.fullbright = !config.fullbright;
                config.save();
            }
            Gamma.apply(mc, config);
            while (toggle.consumeClick()) {
                config.enabled = !config.enabled;
                config.save();
                requestScan();
            }
            while (menu.consumeClick()) mc.gui.setScreen(new EspScreen(this));
            if (mc.level == null || mc.player == null) {
                found.clear();
                requestScan();
            } else if (config.enabled && ticks++ % (config.scanHalfSeconds * 10) == 0) {
                scan(mc);
            }
        });

        LevelRenderEvents.END_EXTRACTION.register(context -> render(Minecraft.getInstance()));
    }

    private void render(Minecraft mc) {
        if (!config.enabled || mc.player == null) return;
        // Tracers start just in front of the eyes, so they appear to leave the crosshair.
        Vec3 start = mc.player.getEyePosition(1.0F).add(mc.player.getViewVector(1.0F));
        int fillAlpha = config.fillPercent * 255 / 100;

        if (config.playerEsp && mc.player.isSpectator()) renderPlayers(mc, start);

        for (Hit hit : found) {
            if (!config.on.get(hit.target())) continue;
            int rgb = config.color.get(hit.target());
            int stroke = 0xFF000000 | rgb;
            GizmoStyle style = fillAlpha == 0
                    ? GizmoStyle.stroke(stroke, config.lineWidth)
                    : GizmoStyle.strokeAndFill(stroke, config.lineWidth, (fillAlpha << 24) | rgb);

            var box = Gizmos.cuboid(new AABB(hit.pos()), style);
            if (config.throughWalls) box.setAlwaysOnTop();

            if (config.tracers) {
                var line = Gizmos.line(start, Vec3.atCenterOf(hit.pos()), stroke, config.lineWidth);
                if (config.throughWalls) line.setAlwaysOnTop();
            }
        }
    }

    // Red = player, white = another spectator.
    private void renderPlayers(Minecraft mc, Vec3 start) {
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        for (var other : mc.level.players()) {
            if (other == mc.player) continue;
            int stroke = other.isSpectator() ? 0xFFFFFFFF : 0xFFFF5555;
            Vec3 pos = other.getPosition(partial);
            AABB bounds = other.getBoundingBox().move(pos.subtract(other.position()));
            var box = Gizmos.cuboid(bounds, GizmoStyle.stroke(stroke, config.lineWidth));
            if (config.throughWalls) box.setAlwaysOnTop();
            if (config.tracers) {
                var line = Gizmos.line(start, bounds.getCenter(), stroke, config.lineWidth);
                if (config.throughWalls) line.setAlwaysOnTop();
            }
        }
    }

    void requestScan() {
        ticks = 0; // scan on the next tick
    }

    private Target targetOf(BlockState state) {
        for (Target t : Target.values())
            if (config.on.get(t) && t.type.isInstance(state.getBlock())) return t;
        return null;
    }

    private void scan(Minecraft mc) {
        found.clear();
        BlockPos me = mc.player.blockPosition();
        int cx = me.getX() >> 4;
        int cz = me.getZ() >> 4;
        int minY = config.vertical == 0 ? Integer.MIN_VALUE : me.getY() - config.vertical;
        int maxY = config.vertical == 0 ? Integer.MAX_VALUE : me.getY() + config.vertical;

        for (int x = cx - config.radius; x <= cx + config.radius; x++) {
            for (int z = cz - config.radius; z <= cz + config.radius; z++) {
                if (!mc.level.hasChunk(x, z)) continue;
                LevelChunk chunk = mc.level.getChunk(x, z);
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
                    if (baseY > maxY || baseY + 15 < minY) continue;
                    if (section.hasOnlyAir() || !section.maybeHas(s -> targetOf(s) != null)) continue;
                    for (int dx = 0; dx < 16; dx++)
                        for (int dy = 0; dy < 16; dy++)
                            for (int dz = 0; dz < 16; dz++) {
                                if (baseY + dy < minY || baseY + dy > maxY) continue;
                                Target target = targetOf(section.getBlockState(dx, dy, dz));
                                if (target == null) continue;
                                BlockPos pos = new BlockPos((x << 4) + dx, baseY + dy, (z << 4) + dz);
                                found.add(new Hit(pos, target, pos.distSqr(me)));
                            }
                }
            }
        }

        // Keep only the nearest blocks.
        if (found.size() > config.maxBlocks) {
            found.sort(Comparator.comparingDouble(Hit::distanceSq));
            found.subList(config.maxBlocks, found.size()).clear();
        }
    }
}
