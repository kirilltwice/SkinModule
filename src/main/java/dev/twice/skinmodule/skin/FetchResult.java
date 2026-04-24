package dev.twice.skinmodule.skin;

import java.util.UUID;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.velocitypowered.api.util.GameProfile;

public record FetchResult(@NotNull UUID id, @Nullable GameProfile.Property property) {

    @Contract(pure = true)
    public boolean isRateLimited() {
        return property == null;
    }
}
