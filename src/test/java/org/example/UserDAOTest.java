package org.example;

import org.junit.jupiter.api.Test;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserDAOTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");

    private SessionFactory sessionFactory;
    private UserDAO userDAO;

    @BeforeAll
    void setUpAll() {
        Configuration cfg = new Configuration();

        cfg.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        cfg.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        cfg.setProperty("hibernate.connection.username", postgres.getUsername());
        cfg.setProperty("hibernate.connection.password", postgres.getPassword());
        cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        cfg.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        cfg.setProperty("hibernate.show_sql", "true");
        cfg.addAnnotatedClass(org.example.User.class);

        ServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(cfg.getProperties())
                .build();

        sessionFactory = cfg.buildSessionFactory(registry);
        userDAO = new UserDAO(sessionFactory);
    }

    @BeforeEach
    void clean() {
        sessionFactory.inTransaction(s ->
                s.createMutationQuery("delete from User").executeUpdate()
        );
    }

    @AfterAll
    void tearDownAll() {
        if (sessionFactory != null) sessionFactory.close();
    }

    @Test
    void save_and_getById() {
        User u = new User("Alice", "alice@example.com", 30);
        userDAO.save(u);

        assertNotNull(u.getId(), "ID должен быть сгенерирован");

        User found = userDAO.getById(u.getId());
        assertNotNull(found);
        assertEquals("Alice", found.getName());
        assertEquals("alice@example.com", found.getEmail());
        assertEquals(30, found.getAge());
    }

    @Test
    void update_user() {
        User u = new User("Bob", "bob@example.com", 25);
        userDAO.save(u);

        u.setName("Bobby");
        u.setAge(26);
        userDAO.update(u);

        User updated = userDAO.getById(u.getId());
        assertNotNull(updated);
        assertEquals("Bobby", updated.getName());
        assertEquals(26, updated.getAge());
    }

    @Test
    void getAll_and_delete() {
        userDAO.save(new User("C", "c@example.com", 20));
        userDAO.save(new User("D", "d@example.com", 22));

        List<User> all = userDAO.getAll();
        assertTrue(all.size() >= 2);

        userDAO.delete(all.get(0));
        List<User> after = userDAO.getAll();
        assertEquals(all.size() - 1, after.size());
    }
}