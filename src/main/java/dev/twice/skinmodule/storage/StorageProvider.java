package dev.twice.skinmodule.storage;

import org.hibernate.SessionFactory;
import org.jetbrains.annotations.NotNull;

public interface StorageProvider {

    void init();

    void shutdown();

    @NotNull SessionFactory getSessionFactory();
}
