/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.render;

import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;

public class TextDisplayESP extends Module {
    public TextDisplayESP() {
        super(Categories.Render, "text-display-esp", "Renders text display entity text through walls and entities.");
    }
}
