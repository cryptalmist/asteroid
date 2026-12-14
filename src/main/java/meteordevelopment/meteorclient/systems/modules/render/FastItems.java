/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.render;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.util.math.Box;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

public class FastItems extends Module {
    private static final float FLAT_THRESHOLD = 0.25f;
    private static final Quaternionf FLIP = new Quaternionf().rotationY((float) Math.PI);

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> affect3dModels = sgGeneral.add(new BoolSetting.Builder()
        .name("affect-3d-models")
        .description("Also makes 3D item models, like blocks, face the camera.")
        .defaultValue(true)
        .build()
    );

    public FastItems() {
        super(Categories.Render, "fast-items", "Makes dropped items always face the camera.");
    }

    /**
     * Returns the rotation that should be used instead of the item's own spin.
     * The item is rotated to match the camera orientation, flipped so its front face points at the camera.
     */
    public Quaternionfc billboard(Quaternionfc original, ItemEntityRenderState state, Quaternionfc cameraOrientation) {
        if (!isFlat(state) && !affect3dModels.get()) return original;

        return new Quaternionf(cameraOrientation).mul(FLIP);
    }

    private boolean isFlat(ItemEntityRenderState state) {
        Box box = state.itemRenderState.getModelBoundingBox();
        return Math.min(box.getLengthX(), Math.min(box.getLengthY(), box.getLengthZ())) < FLAT_THRESHOLD;
    }
}
