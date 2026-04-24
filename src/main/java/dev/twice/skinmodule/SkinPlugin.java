package dev.twice.skinmodule;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import dev.twice.skinmodule.command.SkinCommand;
import dev.twice.skinmodule.listener.SkinListener;
import dev.twice.skinmodule.skin.FetchResult;
import dev.twice.skinmodule.skin.SkinClient;
import dev.twice.skinmodule.skin.SkinFetcher;
import dev.twice.skinmodule.skin.UuidFetchCache;
import dev.twice.skinmodule.storage.Provider;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.storage.repository.IUserRepository;
import dev.twice.skinmodule.storage.repository.impl.UserRepository;
import dev.twice.skinmodule.utility.RoundIterator;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;

@Getter
@Plugin(id = "skinmodule", name = "SkinModule", version = BuildConstants.VERSION, authors = {"Twice"})
public class SkinPlugin {

    private final @NotNull ProxyServer server;
    private final @NotNull Logger logger;
    private final @NotNull Path dataDirectory;
    private final @NotNull ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();

    private Provider provider;
    private SkinClient skinClient;
    private ConfigManager configManager;
    private IUserRepository userRepository;
    private SkinFetcher skinFetcher;

    @Inject
    public SkinPlugin(@NotNull ProxyServer server, @NotNull Logger logger, @DataDirectory @NotNull Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(@NotNull ProxyInitializeEvent event) {
        configManager = new ConfigManager(dataDirectory, logger);
        if (!configManager.load()) {
            server.getEventManager().unregisterListeners(this);
            logger.error("Config is not loaded. Plugin will be inactive");
            return;
        }

        provider = new Provider(dataDirectory);
        provider.addEntity(User.class);
        provider.init();

        userRepository = new UserRepository(provider);
        skinClient = new SkinClient(logger);
        skinFetcher = new SkinFetcher(
                configManager,
                userRepository,
                new UuidFetchCache(this, configManager.getCooldownSeconds()),
                skinClient
        );

        var defaultSkins = loadDefaultSkins();

        var listener = new SkinListener(configManager, skinFetcher, userRepository, defaultSkins,
                executorService, server.getConfiguration().isOnlineMode());
        server.getEventManager().register(this, listener);

        var meta = server.getCommandManager().metaBuilder("skin").build();
        server.getCommandManager().register(meta, new SkinCommand(this));
        logger.info("SkinModule enabled");
    }

    @Subscribe
    public void onShutDown(@NotNull ProxyShutdownEvent event) {
        if (provider != null) provider.shutdown();
        if (skinClient != null) skinClient.close();
        executorService.shutdownNow();
        try { executorService.awaitTermination(5, TimeUnit.SECONDS); }
        catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        logger.info("SkinModule disabled");
    }

    private @NotNull RoundIterator<FetchResult> loadDefaultSkins() {
        var futures = new ObjectArrayList<Future<Optional<FetchResult>>>();
        for (var user : configManager.getDefaultSkins()) {
            futures.add(executorService.submit(() -> skinFetcher.fetchSkin(user, false)));
        }
        var skins = new ObjectArrayList<FetchResult>();
        for (var future : futures) {
            try {
                future.get(12, TimeUnit.SECONDS).ifPresent(skins::add);
            } catch (TimeoutException ex) {
                future.cancel(true);
                logger.warn("Timed out while loading default skin", ex);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                logger.warn("Interrupted while loading default skin", ex);
            } catch (ExecutionException ex) {
                logger.warn("Failed to load default skin", ex);
            }
        }
        return new RoundIterator<>(skins);
    }
}
