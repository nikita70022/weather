package org.project.weather.user.dao;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.project.weather.user.model.User;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
public class UserDAO {

    private final SessionFactory sessionFactory;

    public void saveUser(User user) {
        sessionFactory.getCurrentSession().save(user);
    }

    public User load(Long id) {
        return sessionFactory.getCurrentSession().load(User.class, id);
    }

    public User getUser(Long id) {
        return sessionFactory.getCurrentSession().get(User.class, id);
    }

    public User searchUserByLogin(String login) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM User WHERE login = :login ", User.class)
                .setParameter("login", login)
                .uniqueResult();
    }

    public void deleteUser(User user) {
        sessionFactory.getCurrentSession().delete(user);
    }
}