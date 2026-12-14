package me.lucaslah.weatherchanger.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.lucaslah.weatherchanger.WeatherChanger;
import me.lucaslah.weatherchanger.command.Command;
import me.lucaslah.weatherchanger.config.WcMode;
import net.minecraft.network.chat.Component;

import static me.lucaslah.weatherchanger.WeatherChanger.sendClientMessage;

public class WeatherChangerCommand extends Command {
    @Override
    public <T> void register(CommandDispatcher<T> dispatcher) {
        dispatcher.register(createCommand("clientweather"));
        dispatcher.register(createCommand("cweather"));
    }

    private <T> LiteralArgumentBuilder<T> createCommand(String name) {
        LiteralArgumentBuilder<T> command = LiteralArgumentBuilder.literal(name);

        command.then(LiteralArgumentBuilder.<T>literal("off")
                .executes(context -> {
                    WeatherChanger.setMode(WcMode.OFF);
                    sendClientMessage(Component.translatable("commands.weatherchanger.set.off"));
                    return 1;
                })
        );

        command.then(LiteralArgumentBuilder.<T>literal("clear")
                .executes(context -> {
                    WeatherChanger.setMode(WcMode.CLEAR);
                    sendClientMessage(Component.translatable("commands.weatherchanger.set.clear"));
                    return 1;
                })
        );

        command.then(LiteralArgumentBuilder.<T>literal("rain")
                .executes(context -> {
                    WeatherChanger.setMode(WcMode.RAIN);
                    sendClientMessage(Component.translatable("commands.weatherchanger.set.rain"));
                    return 1;
                })
        );

        command.then(LiteralArgumentBuilder.<T>literal("thunder")
                .executes(context -> {
                    WeatherChanger.setMode(WcMode.THUNDER);
                    sendClientMessage(Component.translatable("commands.weatherchanger.set.thunder"));
                    return 1;
                })
        );

        command.then(LiteralArgumentBuilder.<T>literal("toggleTimer")
                .executes(context -> {
                    WeatherChanger.toggleTimer();
                    Component message = WeatherChanger.isTimerEnabled() ? Component.translatable("commands.weatherchanger.timer.on") : Component.translatable("commands.weatherchanger.timer.off");
                    sendClientMessage(message);
                    return 1;
                })
        );

        return command;
    }

    @Override
    public String getId() {
        return "weatherchanger:corecommand";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
