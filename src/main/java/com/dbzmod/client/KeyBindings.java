package com.dbzmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final String KEY_CATEGORY_DBZ = "key.categories.dbzmod";

    public static final KeyMapping MENU_KEY = new KeyMapping(
            "key.dbzmod.menu", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KEY_CATEGORY_DBZ);

    public static final KeyMapping CHARGE_KI_KEY = new KeyMapping(
            "key.dbzmod.charge_ki", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY_DBZ);

    public static final KeyMapping TRANSFORM_KEY = new KeyMapping(
            "key.dbzmod.transform", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, KEY_CATEGORY_DBZ);

    public static final KeyMapping REVERT_KEY = new KeyMapping(
            "key.dbzmod.revert", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, KEY_CATEGORY_DBZ);

    public static final KeyMapping CAST_POWER_KEY = new KeyMapping(
            "key.dbzmod.cast_power", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY_DBZ);

    public static final KeyMapping CYCLE_POWER_KEY = new KeyMapping(
            "key.dbzmod.cycle_power", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, KEY_CATEGORY_DBZ);

    public static final KeyMapping FLY_KEY = new KeyMapping(
            "key.dbzmod.fly", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, KEY_CATEGORY_DBZ);
}
