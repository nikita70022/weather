package org.project.weather.user.dao;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.project.weather.user.model.Location;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
@RequiredArgsConstructor
public class LocationDAO {

    private final SessionFactory sessionFactory;

    public Location load(Long id) {
        return sessionFactory.getCurrentSession().load(Location.class, id);
    }

    public List<Location> getLocations(Long id) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT l FROM Location l " +
                        "LEFT JOIN FETCH l.users u " +
                        "WHERE u.id = :id", Location.class)
                .setParameter("id", id)
                .getResultList();
    }

    public void addLocation(Location location) {
        sessionFactory.getCurrentSession().save(location);
    }


    public Location searchByLocation(Location location) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Location WHERE" +
                        " name =: name AND" +
                        " latitude =: latitude AND" +
                        " longitude =: longitude", Location.class)
                .setParameter("name", location.getName())
                .setParameter("latitude", location.getLatitude())
                .setParameter("longitude", location.getLongitude())
                .uniqueResult();
    }
}