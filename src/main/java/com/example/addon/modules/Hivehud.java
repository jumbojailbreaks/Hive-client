
package com.example.addon.modules;

import com.example.addon.AddonTemplate;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class HiveHud extends Module {
    private final SettingGroup sgDisplay = settings.createGroup("Display");

    private final Setting<Boolean> coordinates = sgDisplay.add(
        new BoolSetting.Builder().name("coordinates").defaultValue(true).build()
    );

    private final Setting<Boolean> opposite = sgDisplay.add(
        new BoolSetting.Builder().name("opposite-dimension").defaultValue(true).build()
    );

    private final Setting<Boolean> performance = sgDisplay.add(
        new BoolSetting.Builder().name("performance").defaultValue(true).build()
    );

    private final Setting<Boolean> worldInfo = sgDisplay.add(
        new BoolSetting.Builder().name("world-information").defaultValue(true).build()
    );

    private final Setting<Boolean> time = sgDisplay.add(
        new BoolSetting.Builder().name("time").defaultValue(true).build()
    );

    private final Setting<Boolean> light = sgDisplay.add(
        new BoolSetting.Builder().name("light-level").defaultValue(true).build()
    );

    private double lastX, lastY, lastZ;
    private double bps;
    private boolean hasPreviousPosition;

    public HiveHud() {
        super(AddonTemplate.CATEGORY, "hive-hud",
            "Displays enhanced coordinates and world information.");
    }

    @EventHandler
    private void onRender2D(Render2DEvent event) {
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        List<String> lines = new ArrayList<>();

        int bx = player.blockPosition().getX();
        int by = player.blockPosition().getY();
        int bz = player.blockPosition().getZ();

        if (coordinates.get()) {
            lines.add("N: " + bx + ", " + by + ", " + bz);
        }

        if (opposite.get()) {
            String dimension = mc.level.dimension().location().getPath();

            if (dimension.equals("overworld")) {
                lines.add("O: " + Math.floorDiv(bx, 8) + ", " + by
                    + ", " + Math.floorDiv(bz, 8));
            } else if (dimension.equals("the_nether")) {
                lines.add("O: " + (bx * 8) + ", " + by + ", " + (bz * 8));
            } else {
                lines.add("O: N/A");
            }
        }

        if (performance.get()) {
            double dx = player.getX() - lastX;
            double dy = player.getY() - lastY;
            double dz = player.getZ() - lastZ;

            if (hasPreviousPosition && event.frameTime > 0) {
                bps = Math.sqrt(dx * dx + dy * dy + dz * dz)
                    / event.frameTime;
            }

            lastX = player.getX();
            lastY = player.getY();
            lastZ = player.getZ();
            hasPreviousPosition = true;

            lines.add("FPS: " + mc.getFps());
            lines.add(String.format("BPS: %.2f", bps));
        }

        if (time.get()) {
            long ticks = Math.floorMod(mc.level.getDayTime(), 24000);
            int hours = (int) ((ticks / 1000 + 6) % 24);
            int minutes = (int) (ticks % 1000 * 60 / 1000);

            lines.add(String.format("TIME: %02d:%02d", hours, minutes));
        }

        if (worldInfo.get()) {
            String direction = player.getDirection().getName().toUpperCase();

            String biome = mc.level.getBiome(player.blockPosition())
                .unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("unknown");

            int chunkX = Math.floorDiv(bx, 16);
            int chunkZ = Math.floorDiv(bz, 16);

            lines.add("DIRECTION: " + direction);
            lines.add("BIOME: " + biome);
            lines.add("DIMENSION: "
                + mc.level.dimension().location().getPath());
            lines.add("CHUNK: " + chunkX + ", " + chunkZ);
        }

        if (light.get()) {
            int level = mc.level.getMaxLocalRawBrightness(
                player.blockPosition()
            );
            lines.add("LIGHT: " + level);
        }

        lines.add("SERVER TPS: N/A");
        lines.add("SLIME CHUNK: UNKNOWN");

        int padding = 7;
        int lineHeight = mc.font.lineHeight + 3;
        int width = 0;

        for (String line : lines) {
            width = Math.max(width, mc.font.width(line));
        }

        int height = lines.size() * lineHeight;

        event.graphics.fill(
            8, 8, 8 + width + padding * 2,
            8 + height + padding * 2,
            0xC0101C36
        );

        int y = 8 + padding;

        for (String line : lines) {
            event.graphics.text(
                mc.font, line, 8 + padding, y,
                0xFFFFFFFF, false
            );
            y += lineHeight;
        }
    }
}
