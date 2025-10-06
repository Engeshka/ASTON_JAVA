package org.example;

import org.example.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    public void save(User user) {
        Transaction transaction = null;
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(user);
            transaction.commit();
            logger.info("Пользователь успешно сохранен: {}", user);
        } catch (Exception e) {
            logger.error("Ошибка при сохранении пользователя", e);
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackEx) {
                    logger.error("Ошибка при откатие транзакции", rollbackEx);
                }
            }
        }
    }

    public User getById(String id) {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            User user = session.get(User.class, id);
            if (user != null) {
                logger.info("Пользователь найден: {}", user);
            } else {
                logger.warn("Пользователь с ID {} не найден", id);
            }
            return user;
        } catch (Exception e) {
            logger.error("Ошибка при получении пользователя по ID: {}", id, e);
            return null;
        }
    }

    public List<User> getAll() {
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            List<User> users = session.createQuery("from User", User.class).list();
            logger.info("Получено {} пользователей", users.size());
            return users;
        } catch (Exception e) {
            logger.error("Ошибка при получении всех пользователей", e);
            return null;
        }
    }

    public void update(User user) {
        Transaction transaction = null;
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(user);
            transaction.commit();
            logger.info("Пользователь обновлен: {}", user);
        } catch (Exception e) {
            logger.error("Ошибка при обновлении пользователя", e);
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackEx) {
                    logger.error("Ошибка при откате транзакции", rollbackEx);
                }
            }
        }
    }

    public void delete(User user) {
        Transaction transaction = null;
        try (Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(user);
            transaction.commit();
            logger.info("Пользователь удален: {}", user);
        } catch (Exception e) {
            logger.error("Ошибка при удалении пользователя", e);
            if (transaction != null) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackEx) {
                    logger.error("Ошибка при откате транзакции", rollbackEx);
                }
            }
        }
    }
}
