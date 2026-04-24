package dev.twice.skinmodule.command.sub.impl;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import dev.twice.skinmodule.SkinPlugin;
import dev.twice.skinmodule.command.sub.SubCommand;
import org.jetbrains.annotations.NotNull;

public class ResetSubCommand implements SubCommand {

    @Override
    public void execute(@NotNull SkinPlugin plugin, @NotNull Player player, @NotNull CommandSource source, @NotNull String[] args) {
        new SetSkinSubCommand().execute(plugin, player, source, new String[]{player.getUsername()});
    }
}
