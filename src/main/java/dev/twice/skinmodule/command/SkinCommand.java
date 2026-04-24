package dev.twice.skinmodule.command;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;

import dev.twice.skinmodule.SkinPlugin;
import dev.twice.skinmodule.command.sub.impl.ResetSubCommand;
import dev.twice.skinmodule.command.sub.impl.SetSkinSubCommand;
import dev.twice.skinmodule.command.sub.SubCommand;
import dev.twice.skinmodule.command.sub.UpdateSubCommand;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SkinCommand implements SimpleCommand {

    private static final Map<String, SubCommand> SUBCOMMANDS = Map.of(
            "update", new UpdateSubCommand(),
            "reset", new ResetSubCommand()
    );

    private static final SubCommand SET_SKIN = new SetSkinSubCommand();

    private final @NotNull SkinPlugin plugin;
    private final Set<UUID> working = ConcurrentHashMap.newKeySet();

    @Override
    public void execute(@NotNull Invocation invocation) {
        var source = invocation.source();
        var args = invocation.arguments();

        if (plugin.getConfigManager().usePermission()
                && !source.hasPermission("skinmodule.skin")) {
            source.sendMessage(plugin.getConfigManager().deserialize("messages", "no-permission"));
            return;
        }

        if (!(source instanceof Player player)) return;

        if (args.length == 0) {
            source.sendMessage(plugin.getConfigManager().deserializeLines("messages", "help"));
            return;
        }

        var playerId = player.getUniqueId();
        if (!working.add(playerId)) {
            source.sendMessage(plugin.getConfigManager().deserialize("messages", "working"));
            return;
        }

        var sub = SUBCOMMANDS.getOrDefault(args[0].toLowerCase(), SET_SKIN);
        plugin.getExecutorService().execute(() -> {
            try {
                sub.execute(plugin, player, source, args);
            } catch (Exception ex) {
                plugin.getLogger().error("Failed to execute skin command for {}", player.getUsername(), ex);
                source.sendMessage(plugin.getConfigManager().deserialize("messages", "skin-update-error"));
            } finally {
                working.remove(playerId);
            }
        });
    }

    @Override
    public List<String> suggest(@NotNull Invocation invocation) {
        var args = invocation.arguments();
        if (args.length <= 1) {
            var input = args.length == 0 ? "" : args[0].toLowerCase();
            var suggestions = new ObjectArrayList<String>();
            for (var name : SUBCOMMANDS.keySet()) {
                if (name.startsWith(input)) suggestions.add(name);
            }
            for (var player : plugin.getServer().getAllPlayers()) {
                if (player.getUsername().toLowerCase().startsWith(input)) {
                    suggestions.add(player.getUsername());
                }
            }
            return suggestions;
        }
        return List.of();
    }

    @Override
    public boolean hasPermission(@NotNull Invocation invocation) {
        return true;
    }
}
