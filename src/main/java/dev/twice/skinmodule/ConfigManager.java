package dev.twice.skinmodule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

@Getter
public class ConfigManager {

    private final @NotNull Path dataDirectory;
    private final @NotNull Logger logger;
    private ConfigurationNode config;

    public ConfigManager(@NotNull Path dataDirectory, @NotNull Logger logger) {
        this.dataDirectory = dataDirectory;
        this.logger = logger;
    }

    public boolean load() {
        try {
            var configPath = dataDirectory.resolve("config.yml");
            if (Files.notExists(configPath)) {
                Files.createDirectories(dataDirectory);
                try (var in = getClass().getClassLoader().getResourceAsStream("config.yml")) {
                    if (in != null) Files.copy(in, configPath);
                }
            }
            this.config = YamlConfigurationLoader.builder()
                    .path(configPath).indent(2).build().load();
        } catch (IOException ex) {
            logger.error("Could not load or save config", ex);
            return false;
        }
        return true;
    }

    public @NotNull Component deserialize(@NotNull Object @NotNull ... path) {
        return MiniMessage.miniMessage().deserialize(config.node(path).getString(""));
    }

    public @NotNull Component deserializeWithPlaceholder(
            @NotNull String placeholder,
            @NotNull String value,
            @NotNull Object @NotNull ... path
    ) {
        var raw = config.node(path).getString("");
        return MiniMessage.miniMessage().deserialize(raw.replace(placeholder, value));
    }

    public @NotNull Component deserializeLines(@NotNull Object @NotNull ... path) {
        try {
            var lines = config.node(path).getList(String.class);
            if (lines != null && !lines.isEmpty()) {
                var mm = MiniMessage.miniMessage();
                var result = mm.deserialize(lines.getFirst());
                for (int i = 1; i < lines.size(); i++) {
                    result = result.append(Component.newline()).append(mm.deserialize(lines.get(i)));
                }
                return result;
            }
        } catch (SerializationException ignored) {}
        return deserialize(path);
    }

    public boolean usePermission() {
        return config.node("use-permission").getBoolean(false);
    }

    public int getCooldownSeconds() {
        return Math.max(1, config.node("cooldown-seconds").getInt(60));
    }

    public @NotNull List<String> getDefaultSkins() {
        try {
            return config.node("default-skins").getList(String.class, List.of());
        } catch (SerializationException ex) {
            logger.warn("Failed to read default skins list", ex);
            return List.of();
        }
    }
}
