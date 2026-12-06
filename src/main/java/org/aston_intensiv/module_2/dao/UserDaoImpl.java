package org.aston_intensiv.module_2.dao;

import org.aston_intensiv.module_2.HibernateUtil;
import org.aston_intensiv.module_2.entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private static final Logger log = LoggerFactory.getLogger(UserDaoImpl.class);

    @Override
    public void save(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.persist(user);
                transaction.commit();
                log.info("Пользователь успешно добавлен");
            } catch (RuntimeException e) {
                transaction.rollback();
                log.error("Ошибка сохранения пользователя: email={}, name={}", user.getEmail(), user.getName(), e);
                throw e;
            }
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User user = session.find(User.class, id);
            return Optional.ofNullable(user);
        } catch (RuntimeException e) {
            log.error("Ошибка поиска пользователя с id={}", id, e);
            throw e;
        }
    }

    @Override
    public void update(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                session.merge(user);
                transaction.commit();
                log.info("Пользователь успешно изменен");
            } catch (RuntimeException e) {
                transaction.rollback();
                log.error("Ошибка изменения пользователя: email={}, name={}, age={}", user.getEmail(), user.getName(), user.getAge(), e);
                throw e;
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                User user = session.find(User.class, id);
                if (user != null) {
                    session.remove(user);
                    log.info("Пользователь с id={} успешно удален", id);
                } else {
                    log.warn("Пользователь с id={} не найден", id);
                }
                transaction.commit();
            } catch (RuntimeException e) {
                transaction.rollback();
                log.error("Ошибка при удалении пользователя с id={}", id, e);
                throw e;
            }
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from User", User.class).list();
        } catch (RuntimeException e) {
            log.error("Ошибка поиска пользователей", e);
            return Collections.emptyList();
        }
    }
}
