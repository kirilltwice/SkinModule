package dev.twice.skinmodule.utility;

import java.util.List;

import org.jetbrains.annotations.NotNull;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ApplierUtility {

    public void applySkin(@NotNull Player player, @NotNull GameProfile.Property property) {
        player.setGameProfileProperties(createProperties(player.getGameProfileProperties(), property));
    }

    public boolean hasSkin(@NotNull Player player) {
        for (GameProfile.Property property : player.getGameProfileProperties()) {
            if ("textures".equalsIgnoreCase(property.getName())) {
                return true;
            }
        }
        return false;
    }

    public @NotNull GameProfile createProfileWithSkin(@NotNull GameProfile original, @NotNull GameProfile.Property toApply) {
        return new GameProfile(original.getId(), original.getName(), createProperties(original.getProperties(), toApply));
    }

    private @NotNull List<GameProfile.Property> createProperties(@NotNull List<GameProfile.Property> original,
                                                                  @NotNull GameProfile.Property property) {
        ObjectArrayList<GameProfile.Property> properties = new ObjectArrayList<>(original);
        boolean applied = false;
        for (int i = 0; i < properties.size(); i++) {
            if ("textures".equals(properties.get(i).getName())) {
                properties.set(i, property);
                applied = true;
            }
        }
        if (!applied) {
            properties.add(property);
        }
        return properties;
    }
}
