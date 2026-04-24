package dev.twice.skinmodule.skin;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import com.google.gson.JsonParser;
import com.velocitypowered.api.util.GameProfile;

public class SkinClient {

    private static final String UUID_URL = "https://api.mojang.com/users/profiles/minecraft/";
    private static final String SKIN_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";

    private final @NotNull Logger logger;
    private final @NotNull HttpClient httpClient;

    public SkinClient(@NotNull Logger logger) {
        this.logger = logger;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(6))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public @NotNull UUID fetchUUID(@NotNull String username) throws IOException {
        if (username.length() > 16) throw new IOException("Invalid username: " + username);
        var response = send(UUID_URL + username);
        if (response.statusCode() == 200) {
            var json = JsonParser.parseString(response.body()).getAsJsonObject();
            return fromUndashed(json.get("id").getAsString());
        }
        if (response.statusCode() != 204 && response.statusCode() != 404) {
            logger.error("UUID fetch {} for {}: {}", response.statusCode(), username, response.body());
        }
        throw new IOException("User not found: " + username);
    }

    public @NotNull FetchResult fetchSkin(@NotNull UUID uuid) throws IOException {
        var response = send(SKIN_URL + toUndashed(uuid) + "?unsigned=false");
        if (response.statusCode() == 200) {
            var skin = JsonParser.parseString(response.body()).getAsJsonObject()
                    .getAsJsonArray("properties").get(0).getAsJsonObject();
            return new FetchResult(uuid,
                    new GameProfile.Property("textures", skin.get("value").getAsString(), skin.get("signature").getAsString()));
        }
        if (response.statusCode() == 429) return new FetchResult(uuid, null);
        if (response.statusCode() != 204 && response.statusCode() != 404) {
            logger.error("Skin fetch {} for {}: {}", response.statusCode(), uuid, response.body());
        }
        throw new IOException("Skin not found: " + uuid);
    }

    public @Nullable UUID parseUuid(@NotNull String value) {
        try { return UUID.fromString(value); }
        catch (IllegalArgumentException ignored) { return null; }
    }

    public void close() {
        httpClient.close();
    }

    private @NotNull HttpResponse<String> send(@NotNull String url) throws IOException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "SkinModule-velocity-plugin")
                .GET()
                .build();
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", ex);
        }
    }

    private @NotNull String toUndashed(@NotNull UUID uuid) {
        return uuid.toString().replace("-", "");
    }

    private @NotNull UUID fromUndashed(@NotNull String id) {
        return UUID.fromString(
                id.substring(0, 8) + "-" + id.substring(8, 12) + "-" +
                id.substring(12, 16) + "-" + id.substring(16, 20) + "-" + id.substring(20));
    }
}
