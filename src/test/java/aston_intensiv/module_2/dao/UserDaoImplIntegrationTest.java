package aston_intensiv.module_2.dao;

import aston_intensiv.module_2.HibernateUtil;
import aston_intensiv.module_2.entity.User;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class UserDaoImplIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer
            ("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private UserDaoImpl userDao;

    @BeforeAll
    static void setUpProperties() {
        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.createNativeMutationQuery("TRUNCATE TABLE users").executeUpdate();
            session.getTransaction().commit();
        }
    }

    @Test
    @DisplayName("После проверки данных сохраняет пользователя")
    void shouldSaveUser_whenValidateData() {
        //Arrange
        User user = new User("Ivan", "ivan@mail.com", 20);

        //Act
        userDao.save(user);

        //Assert
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User savedUser = session.find(User.class, user.getId());
            assertNotNull(savedUser);
            assertEquals("ivan@mail.com", savedUser.getEmail());
        }
    }

    @Test
    @DisplayName("Должен возвращать пользователя по его ID")
    void shouldReturnUser_whenFindById() {
        //Arrange
        User user = new User("Ivan", "ivan@mail.com", 20);
        userDao.save(user);

        //Act
        Optional<User> result = userDao.findById(user.getId());

        //Assert
        assertTrue(result.isPresent());
        assertEquals(user.getEmail(), result.get().getEmail());
    }

    @Test
    @DisplayName("Должен вернуть пустой Optional, если пользователь не найден")
    void shouldReturnEmptyOptional_whenUserNotFound() {
        //Act
        Optional<User> result = userDao.findById(123L);

        //Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Должен изменять данные пользователя")
    void shouldUpdateUser_whenChangeData() {
        //Arrange
        User user = new User("Ivan", "ivan@mail.com", 20);
        userDao.save(user);

        //Act
        user.setEmail("user@mail.com");
        user.setAge(21);
        userDao.update(user);

        //Assert
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User updateUser = session.find(User.class, user.getId());
            assertEquals("user@mail.com", updateUser.getEmail());
            assertEquals(21, updateUser.getAge());
        }
    }

    @Test
    @DisplayName("Должен вернуть null после удаления пользователя из БД")
    void shouldReturnNull_whenUserDeleted() {
        //Arrange
        User user = new User("Ivan", "ivan@mail.com", 20);
        userDao.save(user);
        Long id = user.getId();

        //Act
        userDao.deleteById(id);

        //Assert
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User deletedUser = session.find(User.class, id);
            assertNull(deletedUser);
        }
    }

    @Test
    @DisplayName("Должен возвращать список всех пользователей")
    void shouldReturnAllUsers_whenFindAll() {
        //Arrange
        User user1 = new User("Max", "max@gmail.com", 30);
        User user2 = new User("Misha", "misha@gmail.com", 20);
        userDao.save(user1);
        userDao.save(user2);

        //Act
        List<User> result = userDao.findAll();

        //Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(user -> user.getEmail().equals("max@gmail.com")));
        assertTrue(result.stream().anyMatch(user -> user.getEmail().equals("misha@gmail.com")));
    }

    @Test
    @DisplayName("Должен возвращать пустой список, если пользователей нет")
    void shouldReturnEmptyList_whenNoUsers() {
        //Act
        List<User> result = userDao.findAll();

        //Assert
        assertTrue(result.isEmpty());
    }
}

