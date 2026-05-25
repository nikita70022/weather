package org.project.weather.user.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


@Entity
@Table(
        name = "locations",
        indexes = {
                @Index(name = "idx_locations_name_lower", columnList = "name")
        }
)
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class Location {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @org.hibernate.annotations.Comment("Case-insensitive unique via LOWER(name) index")
    @Column(name = "name", nullable = false, length = 128)
    private String name;
    @Column(name = "latitude", precision = 5, scale = 2, nullable = false)
    private BigDecimal latitude;
    @Column(name = "longitude", precision = 5, scale = 2, nullable = false)
    private BigDecimal longitude;

    @ManyToMany(mappedBy = "locations", fetch = FetchType.LAZY)
    private Set<User> users = new HashSet<>();

    public void addUser(User user) {
        if (users.add(user)) {
            user.getLocations().add(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || org.hibernate.Hibernate.getClass(this) != org.hibernate.Hibernate.getClass(o)) {
            return false;
        }
        Location location = (Location) o;
        return Objects.equals(name, location.name)
                && Objects.equals(latitude, location.latitude)
                && Objects.equals(longitude, location.longitude);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, latitude, longitude);
    }

    @Override
    public String toString() {
        return "Location{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", users=" + users +
                '}';
    }
}