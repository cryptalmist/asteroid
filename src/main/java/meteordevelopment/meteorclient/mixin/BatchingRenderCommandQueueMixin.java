/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.CameraTweaks;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BatchingRenderCommandQueue.class)
public abstract class BatchingRenderCommandQueueMixin {
    // Applied when the model command is created, which is after every other mod has had a chance to
    // change the tint color (Wynntils for example replaces it), so the fade alpha can not be lost.
    @ModifyArg(
        method = "submitModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;<init>(Lnet/minecraft/client/util/math/MatrixStack$Entry;Lnet/minecraft/client/model/Model;Ljava/lang/Object;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
        ),
        index = 5
    )
    private int meteor$fadePlayerModel(int color, @Local(argsOnly = true) Object state) {
        if (!(state instanceof LivingEntityRenderState livingState)) return color;

        CameraTweaks cameraTweaks = Modules.get().get(CameraTweaks.class);
        int alpha = cameraTweaks.getPlayerAlpha(livingState);

        return alpha >= 255 ? color : ColorHelper.withAlpha(alpha, color);
    }
}
