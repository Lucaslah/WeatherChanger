package me.lucaslah.weatherchanger.neoforge;

import me.lucaslah.weatherchanger.WeatherChanger;
import me.lucaslah.weatherchanger.command.Command;
import me.lucaslah.weatherchanger.command.CommandManager;
import me.lucaslah.weatherchanger.keybinding.Key;
import me.lucaslah.weatherchanger.keybinding.KeybindingManager;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod("weatherchanger")
public class WeatherChangerNeoForge {
    private final KeybindingManager keybindingManager;
    private final CommandManager commandManager;

    public WeatherChangerNeoForge(IEventBus modEventBus) {
        WeatherChanger.init(new WeatherChangerNeoForgePlatformImpl());
        keybindingManager = WeatherChanger.getKeybindingManager();
        commandManager = WeatherChanger.getCommandManager();

        modEventBus.addListener(this::registerBindings);
        NeoForge.EVENT_BUS.addListener(this::onCommandRegister);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void registerBindings(RegisterKeyMappingsEvent event) {
        for (Key key : keybindingManager.getEntries()) {
            event.register(key.getKeyBinding());
        }
    }

    private void onClientTick(ClientTickEvent.Post event) {
        for (Key key : keybindingManager.getEntries()) {
            if (key.isEnabled() && key.getKeyBinding().consumeClick()) {
                key.onPress(Minecraft.getInstance());
            }
        }
    }

    private void onCommandRegister(RegisterClientCommandsEvent event) {
        for (Command command : commandManager.getEntries()) {
            command.register(event.getDispatcher());
        }
    }
}
