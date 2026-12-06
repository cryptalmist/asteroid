/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.CameraTweaks;
import net.minecraft.client.option.Perspective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Perspective.class)
public abstract class PerspectiveMixin {
    @ModifyReturnValue(method = "next", at = @At("RETURN"))
    private Perspective meteor$skipFrontPerspective(Perspective original) {
        if (original != Perspective.THIRD_PERSON_FRONT) return original;

        Modules modules = Modules.get();
        CameraTweaks cameraTweaks = modules == null ? null : modules.get(CameraTweaks.class);
        if (cameraTweaks != null && cameraTweaks.shouldDisableFrontPerspective()) {
            return Perspective.FIRST_PERSON;
        }

        return original;
    }
}
