/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.gui.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import meteordevelopment.meteorclient.mixininterface.IGpuDevice;

import java.util.ArrayList;
import java.util.List;

import static meteordevelopment.meteorclient.utils.Utils.getWindowHeight;

public class Scissor {
    public int x, y;
    public int width, height;

    public final List<Runnable> postTasks = new ArrayList<>();

    public Scissor set(double x, double y, double width, double height) {
        if (width < 0) width = 0;
        if (height < 0) height = 0;

        this.x = (int) Math.round(x);
        this.y = (int) Math.round(y);
        this.width = (int) Math.round(width);
        this.height = (int) Math.round(height);

        postTasks.clear();

        return this;
    }

    public void push() {
        // Some rendering backends (for example Polydium's Vulkan backend) replace the vanilla GPU
        // device, so the scissor hook is only available for the GL backend.
        if (RenderSystem.getDevice() instanceof IGpuDevice device) {
            device.meteor$pushScissor(x, getWindowHeight() - y - height, width, height);
        }
    }

    public void pop() {
        if (RenderSystem.getDevice() instanceof IGpuDevice device) {
            device.meteor$popScissor();
        }
    }
}
