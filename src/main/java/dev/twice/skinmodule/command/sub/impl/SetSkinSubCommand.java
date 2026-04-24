package dev.twice.skinmodule.command.sub.impl;

import dev.twice.skinmodule.command.sub.SubCommand;
import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import dev.twice.skinmodule.SkinPlugin;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.utility.ApplierUtility;

public class SetSkinSubCommand implements SubCommand {

    @Override
    public void execute(@NotNull SkinPlugin plugin, @NotNull Player player, @NotNull CommandSource source, @NotNull String[] args) {
        source.sendMessage(plugin.getConfigManager().deserialize("messages", "fetching"));
        plugin.getSkinFetcher().fetchSkin(player, args[0]).ifPresent(skin -> {
            var user = new User(
                    player.getUsername().toLowerCase(),
                    skin.id(),
                    skin.property().getValue(),
                    skin.property().getSignature(),
                    System.currentTimeMillis()
            );
            plugin.getUserRepository().update(user);
            ApplierUtility.applySkin(player, skin.property());
            source.sendMessage(plugin.getConfigManager().deserialize("messages", "skin-changed"));
        });
    }
}
