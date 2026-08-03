package org.project.weather.model;

import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.project.weather.config.properties.SessionProperties;

import javax.persistence.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;



@Entity
@Table(
        name = "sessions",
        indexes = {
                @Index(name = "idx_sessions_user_id", columnList = "user_id"),
                @Index(name = "idx_sessions_expires_at", columnList = "expires_at")
        }
)
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class Session {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
            name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @Column(name = "expires_at", nullable = false)
    private Timestamp expiresAt;

    @Override
    public boolean equals(Object o) {
        if (o == null || org.hibernate.Hibernate.getClass(this) != org.hibernate.Hibernate.getClass(o)) {
            return false;
        }
        Session session = (Session) o;
        return Objects.equals(id, session.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public boolean isExpired() {
        return expiresAt.before(Timestamp.valueOf(LocalDateTime.now()));
    }

    @PrePersist
    private void initExpiresAt() {
        this.setExpiresAt(Timestamp.valueOf(LocalDateTime.now().plusSeconds(SessionProperties.sessionLifetimeSeconds())));
    }

    @Override
    public String toString() {
        return "Session{" +
                "id=" + id +
                ", expiresAt=" + expiresAt + '}';
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Timestamp getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }
}