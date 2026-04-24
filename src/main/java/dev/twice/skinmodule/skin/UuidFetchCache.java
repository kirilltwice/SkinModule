package dev.twice.skinmodule.skin;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;

import dev.twice.skinmodule.SkinPlugin;

public class UuidFetchCache {

    private final long cacheDurationMs;

    private final Set<UUID> working = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<UUID, CachedEntry> cache = new ConcurrentHashMap<>();

    public UuidFetchCache(@NotNull SkinPlugin plugin, long cooldownSeconds) {
        this.cacheDurationMs = TimeUnit.SECONDS.toMillis(Math.max(1, cooldownSeconds));
        plugin.getServer().getScheduler()
                .buildTask(plugin, this::cleanup)
                .repeat(15, TimeUnit.SECONDS)
                .delay(5, TimeUnit.SECONDS)
                .schedule();
    }

    public boolean isWorking(@NotNull UUID id) {
        return working.contains(id);
    }

    public void addWorking(@NotNull UUID id) {
        working.add(id);
    }

    public void removeWorking(@NotNull UUID id) {
        working.remove(id);
    }

    public @NotNull Optional<FetchResult> getIfCached(@NotNull UUID id) {
        var entry = cache.get(id);
        if (entry == null || System.currentTimeMillis() - entry.timestamp() > cacheDurationMs) {
            if (entry != null) cache.remove(id);
            return Optional.empty();
        }
        return Optional.of(entry.result());
    }

    public void cache(@NotNull FetchResult result) {
        cache.put(result.id(), new CachedEntry(result, System.currentTimeMillis()));
    }

    public long getRemainingCooldownSeconds(@NotNull UUID id) {
        var entry = cache.get(id);
        if (entry == null || !entry.result().isRateLimited()) {
            return 0;
        }
        long elapsed = System.currentTimeMillis() - entry.timestamp();
        long remaining = cacheDurationMs - elapsed;
        if (remaining <= 0) {
            cache.remove(id, entry);
            return 0;
        }
        return Math.max(1, (remaining + 999) / 1000);
    }

    private void cleanup() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> now - e.getValue().timestamp() > cacheDurationMs);
    }

    private record CachedEntry(@NotNull FetchResult result, long timestamp) {}
}
