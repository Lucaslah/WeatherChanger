package me.lucaslah.weatherchanger.neoforge;

import me.lucaslah.weatherchanger.WeatherChangerPlatform;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public class WeatherChangerNeoForgePlatformImpl implements WeatherChangerPlatform {
    @Override
    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
