package dev.twice.skinmodule.storage.entity;

import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.NaturalId;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = "users")
public class User {

    @Id
    @NaturalId
    @Column(name = "name", nullable = false, length = 16)
    private String name;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "skin_uuid")
    private UUID skinUuid;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "skin_value", nullable = false)
    private String skinValue;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "skin_signature", nullable = false)
    private String skinSignature;

    @Column(name = "timestamp", nullable = false)
    private long timestamp;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        User that = (User) o;
        return getName() != null && Objects.equals(getName(), that.getName());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
