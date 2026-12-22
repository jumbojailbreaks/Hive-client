
package com.example.addon.modules;

import com.example.addon.AddonTemplate;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.world.entity.player.Player;

public class SpectatorESP extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Double> range = sgGeneral.add(
        new DoubleSetting.Builder()
            .name("range")
            .description("Maximum distance to highlight spectators.")
            .defaultValue(64)
            .min(1)
            .sliderMax(256)
            .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(
        new EnumSetting.Builder<ShapeMode>()
            .name("shape-mode")
            .defaultValue(ShapeMode.Both)
            .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(
        new ColorSetting.Builder()
            .name("side-color")
            .defaultValue(new SettingColor(255, 50, 50, 40))
            .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(
        new ColorSetting.Builder()
            .name("line-color")
            .defaultValue(new SettingColor(255, 50, 50))
            .build()
    );

    public SpectatorESP() {
        super(
            AddonTemplate.CATEGORY,
            "spectator-esp",
            "Highlights nearby loaded spectator players."
        );
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.level == null) return;

        for (Player player : mc.level.players()) {
            if (player == mc.player) continue;
            if (!player.isSpectator()) continue;

            if (player.distanceTo(mc.player) > range.get()) continue;

            event.renderer.box(
                player.getBoundingBox(),
                sideColor.get(),
                lineColor.get(),
                shapeMode.get(),
                0
            );
        }
    }
}
