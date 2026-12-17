/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.renderer.text;

import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * A text renderer that submits text through the vanilla {@link DrawContext} instead of Meteor's own
 * render pipelines. Used by the GUI when the GPU backend is not the vanilla GL backend, so that text
 * and the GUI's quads are all drawn by the same deferred renderer and keep their order.
 */
public class DrawContextTextRenderer implements TextRenderer {
    public static final DrawContextTextRenderer INSTANCE = new DrawContextTextRenderer();

    private DrawContext drawContext;
    private double scale = 2;
    private double alpha = 1;
    private boolean building;

    private DrawContextTextRenderer() {}

    public void setDrawContext(DrawContext drawContext) {
        this.drawContext = drawContext;
    }

    @Override
    public void setAlpha(double a) {
        alpha = a;
    }

    @Override
    public double getWidth(String text, int length, boolean shadow) {
        if (text.isEmpty()) return 0;

        if (length != text.length()) text = text.substring(0, length);
        return (mc.textRenderer.getWidth(text) + (shadow ? 1 : 0)) * scale;
    }

    @Override
    public double getHeight(boolean shadow) {
        return (mc.textRenderer.fontHeight + (shadow ? 1 : 0)) * scale;
    }

    @Override
    public void begin(double scale, boolean scaleOnly, boolean big) {
        if (building) throw new RuntimeException("DrawContextTextRenderer.begin() called twice");

        this.scale = scale * 2;
        this.building = true;
    }

    @Override
    public double render(String text, double x, double y, Color color, boolean shadow) {
        boolean wasBuilding = building;
        if (!wasBuilding) begin();

        x += 0.5 * scale;
        y += 0.5 * scale;

        int preA = color.a;
        color.a = (int) (((double) color.a / 255 * alpha) * 255);

        Matrix3x2fStack matrices = drawContext.getMatrices();
        matrices.pushMatrix();
        matrices.scale((float) scale, (float) scale);
        drawContext.drawText(mc.textRenderer, text, (int) Math.round(x / scale), (int) Math.round(y / scale), color.getPacked(), shadow);
        matrices.popMatrix();

        color.a = preA;

        double x2 = (x / scale) + mc.textRenderer.getWidth(text);

        if (!wasBuilding) end();
        return (x2 - 1) * scale;
    }

    @Override
    public boolean isBuilding() {
        return building;
    }

    @Override
    public void end() {
        if (!building) throw new RuntimeException("DrawContextTextRenderer.end() called without calling begin()");

        this.scale = 2;
        this.building = false;
    }
}
