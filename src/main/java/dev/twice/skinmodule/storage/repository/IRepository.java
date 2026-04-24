package dev.twice.skinmodule.storage.repository;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.NotNull;

public interface IRepository<T, ID> {

    void save(@NotNull T entity);

    void update(@NotNull T entity);

    void delete(@NotNull T entity);

    @NotNull Optional<T> findById(@NotNull ID id);

    @NotNull List<T> findAll();
}
