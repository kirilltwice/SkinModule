package dev.twice.skinmodule.storage;

import java.nio.file.Path;
import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.jetbrains.annotations.NotNull;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Provider implements StorageProvider {

    private final @NotNull Path dataDirectory;
    private final List<Class<?>> entityClasses = new ObjectArrayList<>();

    @Getter
    private SessionFactory sessionFactory;

    public @NotNull Provider addEntity(@NotNull Class<?> entityClass) {
        entityClasses.add(entityClass);
        return this;
    }

    @Override
    public void init() {
        var config = new Configuration();
        config.setProperty("hibernate.connection.provider_class",
                "org.hibernate.hikaricp.internal.HikariCPConnectionProvider");
        config.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        config.setProperty("hibernate.connection.url",
                "jdbc:h2:" + dataDirectory.resolve("skinmodule").toAbsolutePath());
        config.setProperty("hibernate.hbm2ddl.auto", "update");
        config.setProperty("hibernate.show_sql", "false");
        config.setProperty("hibernate.transaction.coordinator_class", "jdbc");
        config.setProperty("hibernate.transaction.jta.platform",
                "org.hibernate.engine.transaction.jta.platform.internal.NoJtaPlatform");
        config.setProperty("hibernate.hikari.minimumIdle", "2");
        config.setProperty("hibernate.hikari.maximumPoolSize", "8");
        entityClasses.forEach(config::addAnnotatedClass);
        this.sessionFactory = config.buildSessionFactory();
    }

    @Override
    public void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
