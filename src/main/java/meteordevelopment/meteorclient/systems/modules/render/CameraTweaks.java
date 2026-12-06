/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.render;

import meteordevelopment.meteorclient.events.game.ChangePerspectiveEvent;
import meteordevelopment.meteorclient.events.meteor.MouseScrollEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.lwjgl.glfw.GLFW;

public class CameraTweaks extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgTransparency = settings.createGroup("Player Transparency");
    private final SettingGroup sgScrolling = settings.createGroup("Scrolling");

    // General

    private final Setting<Boolean> clip = sgGeneral.add(new BoolSetting.Builder()
        .name("clip")
        .description("Allows the camera to clip through blocks.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> cameraDistance = sgGeneral.add(new DoubleSetting.Builder()
        .name("camera-distance")
        .description("The distance the third person camera is from the player.")
        .defaultValue(4)
        .min(0)
        .onChanged(value -> distance = value)
        .build()
    );

    private final Setting<Boolean> disableFrontPerspective = sgGeneral.add(new BoolSetting.Builder()
        .name("disable-front-perspective")
        .description("Skips the front third-person view when cycling perspectives with F5.")
        .defaultValue(false)
        .build()
    );

    // Player Transparency

    private final Setting<Boolean> fadePlayer = sgTransparency.add(new BoolSetting.Builder()
        .name("fade-player")
        .description("Fades out your player model when the camera gets close.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Double> fadeRange = sgTransparency.add(new DoubleSetting.Builder()
        .name("fade-range")
        .description("The distance at which the player model starts fading. Keep this above your camera distance.")
        .defaultValue(5)
        .min(0)
        .sliderRange(0, 10)
        .visible(fadePlayer::get)
        .build()
    );

    private final Setting<Integer> fadeOpacity = sgTransparency.add(new IntSetting.Builder()
        .name("fade-opacity")
        .description("How opaque the player model is while the camera is inside the fade range.")
        .defaultValue(30)
        .min(0)
        .max(100)
        .sliderRange(0, 100)
        .visible(fadePlayer::get)
        .build()
    );

    // Scrolling

    private final Setting<Boolean> scrollingEnabled = sgScrolling.add(new BoolSetting.Builder()
        .name("scrolling")
        .description("Allows you to scroll to change camera distance.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Keybind> scrollKeybind = sgScrolling.add(new KeybindSetting.Builder()
        .name("bind")
        .description("Binds camera distance scrolling to a key.")
        .visible(scrollingEnabled::get)
        .defaultValue(Keybind.fromKey(GLFW.GLFW_KEY_LEFT_ALT))
        .build()
    );

    private final Setting<Double> scrollSensitivity = sgScrolling.add(new DoubleSetting.Builder()
        .name("sensitivity")
        .description("Sensitivity of the scroll wheel when changing the cameras distance.")
        .visible(scrollingEnabled::get)
        .defaultValue(1)
        .min(0.01)
        .build()
    );

    public double distance;

    public CameraTweaks() {
        super(Categories.Render, "camera-tweaks", "Allows modification of the third person camera.");
    }

    @Override
    public void onActivate() {
        distance = cameraDistance.get();
    }

    @EventHandler
    private void onPerspectiveChanged(ChangePerspectiveEvent event) {
        distance = cameraDistance.get();
    }

    @EventHandler
    private void onMouseScroll(MouseScrollEvent event) {
        if (mc.options.getPerspective() == Perspective.FIRST_PERSON || mc.currentScreen != null || !scrollingEnabled.get() || (scrollKeybind.get().isSet() && !scrollKeybind.get().isPressed())) return;

        if (scrollSensitivity.get() > 0) {
            distance -= event.value * 0.25 * (scrollSensitivity.get() * distance);

            event.cancel();
        }
    }

    public boolean clip() {
        return isActive() && clip.get();
    }

    public boolean shouldDisableFrontPerspective() {
        return isActive() && disableFrontPerspective.get();
    }

    /**
     * Returns the alpha (0-255) that the local player's model should be rendered with.
     * 255 means fully opaque.
     */
    public int getPlayerAlpha(LivingEntityRenderState state) {
        if (!isActive() || !fadePlayer.get() || mc.player == null) return 255;
        if (!(state instanceof PlayerEntityRenderState playerState) || playerState.id != mc.player.getId()) return 255;

        double range = fadeRange.get();
        if (range <= 0) return 255;

        double squaredDistance = state.squaredDistanceToCamera;
        if (squaredDistance >= range * range) return 255;

        double distance = Math.sqrt(squaredDistance);
        int targetAlpha = (int) Math.round(fadeOpacity.get() * 255.0 / 100.0);

        // Use the full configured opacity inside the range, with a short fade at the edge so it doesn't pop.
        double fadeBand = Math.min(0.5, range);
        double fadeStart = range - fadeBand;
        double progress = distance <= fadeStart ? 1 : (range - distance) / fadeBand;

        return (int) Math.round(255 + (targetAlpha - 255) * progress);
    }
}
