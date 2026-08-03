package org.project.weather.model;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.AccessLevel;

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
    @Setter(AccessLevel.NONE)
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
    @Setter(AccessLevel.NONE)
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


}