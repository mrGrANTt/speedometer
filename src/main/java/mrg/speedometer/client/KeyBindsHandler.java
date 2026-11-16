package mrg.speedometer.client;

import com.mojang.blaze3d.platform.InputConstants;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import mrg.speedometer.util.ConfigScreenBuilder;
import mrg.speedometer.util.ConfigValues;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class KeyBindsHandler {
    public static KeyBindsHandler INSTANCE;
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.parse("speedometer:button.menu_title"));
    public static void init() {
        INSTANCE = new KeyBindsHandler();
    }

    private final KeyMapping openMenu;
    private final KeyMapping toggleHUD;

    private KeyBindsHandler() {
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "speedometer:button.open_menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LBRACKET,
                CATEGORY
        ));
        toggleHUD = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "speedometer:button.toggle_hud",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RBRACKET,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register((v) -> {
            if (Minecraft.getInstance().isRunning()) {
                while (openMenu.consumeClick()) {
                    Minecraft.getInstance().gui.setScreen(ConfigScreenBuilder
                            .getScreen(Minecraft.getInstance().gui.screen()));
                }
                while (toggleHUD.consumeClick()) {
                    ConfigValues.INSTANCE.setEnabled(!ConfigValues.INSTANCE.isEnabled());
                    ConfigHolder<?> data = AutoConfig.getConfigHolder(ConfigValues.class);
                    data.save();
                }
            }
        });
    }
}