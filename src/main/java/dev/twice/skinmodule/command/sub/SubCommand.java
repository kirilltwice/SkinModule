package dev.twice.skinmodule.command.sub;

import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import dev.twice.skinmodule.SkinPlugin;

public interface SubCommand {

    void execute(@NotNull SkinPlugin plugin, @NotNull Player player, @NotNull CommandSource source, @NotNull String[] args);
}
