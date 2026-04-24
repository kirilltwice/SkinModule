package dev.twice.skinmodule.command.sub;

import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

import dev.twice.skinmodule.SkinPlugin;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.utility.ApplierUtility;

public class UpdateSubCommand implements SubCommand {

    @Override
    public void execute(@NotNull SkinPlugin plugin, @NotNull Player player, @NotNull CommandSource source, @NotNull String[] args) {
        plugin.getUserRepository()
                .findByName(player.getUsername())
                .map(User::getSkinUuid)
                .ifPresentOrElse(
                        uuid -> {
                            source.sendMessage(plugin.getConfigManager().deserialize("messages", "fetching"));
                            plugin.getSkinFetcher().fetchSkin(player, uuid).ifPresent(skin -> {
                                ApplierUtility.applySkin(player, skin.property());
                                source.sendMessage(plugin.getConfigManager().deserialize("messages", "skin-changed"));
                            });
                        },
                        () -> source.sendMessage(plugin.getConfigManager().deserialize("messages", "skin-update-error"))
                );
    }
}
