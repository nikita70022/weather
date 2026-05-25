package org.project.weather.user.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.*;


@Entity
@Table(
        name = "users",
        indexes = {
                @Index(name = "users_login_lower_idx", columnList = "login")
        }
)
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @org.hibernate.annotations.Comment("Case-insensitive unique via LOWER(login) index")
    @Column(name = "login", nullable = false, length = 128)
    private String login;
    @Column(name = "password", nullable = false)
    private String password;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "users_locations",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "location_id", referencedColumnName = "id"))
    private Set<Location> locations = new HashSet<>();

    public void addLocation(Location location) {
        if (locations.add(location)) {
            location.getUsers().add(this);
        }
    }

    public void deleteLocation(Location location) {
        if (locations.remove(location)) {
            location.getUsers().remove(this);
        }
    }


    @OneToMany(mappedBy = "user",
            cascade = javax.persistence.CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<Session> sessions = new ArrayList<>();

    public void addSession(Session session) {
        this.sessions.add(session);
        session.setUser(this);
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || org.hibernate.Hibernate.getClass(this) != org.hibernate.Hibernate.getClass(o)) {
            return false;
        }
        User user = (User) o;
        return Objects.equals(id, user.id);
    }


    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @PrePersist
    @PreUpdate
    private void normalize() {
        login = login.toLowerCase();
    }
}