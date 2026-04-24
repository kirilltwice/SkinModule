package dev.twice.skinmodule.storage.repository;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;

import dev.twice.skinmodule.storage.entity.User;

public interface IUserRepository extends IRepository<User, String> {

    @NotNull Optional<User> findByName(@NotNull String name);
}
