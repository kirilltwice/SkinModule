package dev.twice.skinmodule.storage.repository.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.jetbrains.annotations.NotNull;

import dev.twice.skinmodule.storage.StorageProvider;
import dev.twice.skinmodule.storage.entity.User;
import dev.twice.skinmodule.storage.repository.IUserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserRepository implements IUserRepository {

    private final @NotNull StorageProvider storageProvider;

    @Override
    public void save(@NotNull User entity) {
        inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(@NotNull User entity) {
        inTransaction(session -> session.merge(entity));
    }

    @Override
    public void delete(@NotNull User entity) {
        inTransaction(session -> {
            var managed = session.contains(entity) ? entity : session.merge(entity);
            session.remove(managed);
        });
    }

    @Override
    public @NotNull Optional<User> findById(@NotNull String name) {
        try (var session = storageProvider.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.find(User.class, name));
        }
    }

    @Override
    public @NotNull List<User> findAll() {
        try (var session = storageProvider.getSessionFactory().openSession()) {
            return session.createQuery("FROM User", User.class).list();
        }
    }

    @Override
    public @NotNull Optional<User> findByName(@NotNull String name) {
        return findById(name.toLowerCase());
    }

    public @NotNull Optional<UUID> findUuidByName(@NotNull String name) {
        return findByName(name).map(User::getSkinUuid);
    }

    private void inTransaction(@NotNull Consumer<Session> action) {
        Transaction tx = null;
        try (var session = storageProvider.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            action.accept(session);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (RuntimeException ignored) {
                }
            }
            throw ex;
        }
    }
}
