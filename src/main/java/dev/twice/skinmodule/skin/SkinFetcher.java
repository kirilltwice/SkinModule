package dev.twice.skinmodule.skin;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

import com.google.gson.JsonSyntaxException;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import dev.twice.skinmodule.ConfigManager;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.storage.repository.IUserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SkinFetcher {

    private final @NotNull ConfigManager configManager;
    private final @NotNull IUserRepository repository;
    private final @NotNull UuidFetchCache cache;
    private final @NotNull SkinClient skinClient;

    public @NotNull Optional<FetchResult> getPlayerSkinFromDatabase(@NotNull String userName) {
        return repository.findByName(userName)
                .map(SkinFetcher::toFetchResult);
    }

    public @NotNull Optional<FetchResult> fetchSkin(@NotNull Player player, @NotNull UUID uuid) {
        return fetchSkinInternal(player, uuid);
    }

    public @NotNull Optional<FetchResult> fetchSkin(@NotNull Player player, @NotNull String name) {
        return fetchSkinInternal(player, name);
    }

    public @NotNull Optional<FetchResult> fetchSkin(@NotNull String name, boolean silent) {
        try {
            return getSkin(name).filter(result -> !result.isRateLimited());
        } catch (IOException | JsonSyntaxException ex) {
            if (!silent) {
                configManager.getLogger().error("Can not fetch skin for {}", name, ex);
            }
        }
        return Optional.empty();
    }

    private @NotNull Optional<FetchResult> fetchSkinInternal(@NotNull Player player, @NotNull Object object) {
        try {
            var result = switch (object) {
                case String s -> getSkin(s);
                case UUID u -> getSkin(u);
                default -> Optional.<FetchResult>empty();
            };
            if (result.isEmpty()) {
                player.sendMessage(configManager.deserialize("messages", "working"));
                return Optional.empty();
            }
            var skin = result.get();
            if (skin.isRateLimited()) {
                var cooldown = cache.getRemainingCooldownSeconds(skin.id());
                player.sendMessage(configManager.deserializeWithPlaceholder(
                        "<cooldown>",
                        String.valueOf(cooldown),
                        "messages",
                        "cooldown"
                ));
                return Optional.empty();
            }
            return Optional.of(skin);
        } catch (IOException | JsonSyntaxException ex) {
            configManager.getLogger().error("Can not fetch skin", ex);
        }
        player.sendMessage(configManager.deserialize("messages", "skin-not-found"));
        return Optional.empty();
    }

    private @NotNull Optional<FetchResult> getSkin(@NotNull String name) throws IOException {
        var uuid = skinClient.parseUuid(name);
        return getSkin(uuid != null ? uuid : skinClient.fetchUUID(name));
    }

    private @NotNull Optional<FetchResult> getSkin(@NotNull UUID uuid) throws IOException {
        if (cache.isWorking(uuid)) return Optional.empty();
        cache.addWorking(uuid);
        try {
            var cached = cache.getIfCached(uuid);
            if (cached.isPresent()) {
                return cached;
            }
            var fetched = skinClient.fetchSkin(uuid);
            cache.cache(fetched);
            return Optional.of(fetched);
        } finally {
            cache.removeWorking(uuid);
        }
    }

    private static @NotNull FetchResult toFetchResult(@NotNull User user) {
        return new FetchResult(user.getSkinUuid(),
                new GameProfile.Property("textures", user.getSkinValue(), user.getSkinSignature()));
    }
}
