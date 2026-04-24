package dev.twice.skinmodule.listener;

import java.util.concurrent.ExecutorService;

import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;

import dev.twice.skinmodule.ConfigManager;
import dev.twice.skinmodule.skin.FetchResult;
import dev.twice.skinmodule.skin.SkinFetcher;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.storage.repository.IUserRepository;
import dev.twice.skinmodule.utility.RoundIterator;
import dev.twice.skinmodule.utility.ApplierUtility;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SkinListener {

    private final @NotNull ConfigManager configManager;
    private final @NotNull SkinFetcher skinFetcher;
    private final @NotNull IUserRepository userRepository;
    private final @NotNull RoundIterator<FetchResult> defaultSkins;
    private final @NotNull ExecutorService executorService;
    private final boolean onlineMode;

    @Subscribe
    public void onPostLogin(@NotNull PostLoginEvent event) {
        var player = event.getPlayer();
        boolean hasSkin = ApplierUtility.hasSkin(player);
        var cached = skinFetcher.getPlayerSkinFromDatabase(player.getUsername());

        if ((hasSkin || onlineMode) && cached.isPresent()) {
            cached.map(FetchResult::property).ifPresent(prop -> ApplierUtility.applySkin(player, prop));
            return;
        }

        if (!onlineMode) {
            var skin = cached.or(() -> skinFetcher.fetchSkin(player.getUsername(), true))
                    .orElseGet(defaultSkins::next);
            if (skin != null && skin.property() != null) {
                ApplierUtility.applySkin(player, skin.property());
                if (cached.isEmpty()) {
                    executorService.execute(() -> saveUser(player.getUsername(), skin));
                }
            }
        }
    }

    private void saveUser(@NotNull String playerName, @NotNull FetchResult result) {
        var user = new User(
                playerName.toLowerCase(),
                result.id(),
                result.property().getValue(),
                result.property().getSignature(),
                System.currentTimeMillis()
        );
        userRepository.update(user);
    }
}
