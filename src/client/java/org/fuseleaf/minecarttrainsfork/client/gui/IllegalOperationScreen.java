package org.fuseleaf.minecarttrainsfork.client.gui;

import org.fuseleaf.minecarttrainsfork.util.Constant;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class IllegalOperationScreen {

    public static ConfirmScreen get(Screen parent) {
        return new ConfirmScreen(
            (result) -> Minecraft.getInstance().gui.setScreen(parent), // Return to the previous menu
            Component.translatable(Constant.I18n.SCREEN_ILLEGAL_OPERATION_SCREEN_TITLE),
            Component.translatable(Constant.I18n.SCREEN_ILLEGAL_OPERATION_SCREEN_DESC),
            Component.translatable(Constant.I18n.SCREEN_ILLEGAL_OPERATION_SCREEN_YES),
            Component.translatable(Constant.I18n.SCREEN_ILLEGAL_OPERATION_SCREEN_NO)
        );
    }
}
