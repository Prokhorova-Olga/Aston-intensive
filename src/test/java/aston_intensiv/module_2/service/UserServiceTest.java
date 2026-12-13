package aston_intensiv.module_2.service;

import aston_intensiv.module_2.dao.UserDao;
import aston_intensiv.module_2.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserDao userDao;
    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("При вводе валидных данных должен вызываться userDao.save() с корректным User")
    void shouldCallDaoSave_whenParametersAreValid() {
        //Arrange
        String name = "Ivan";
        String email = "ivan@mail.ru";
        Integer age = 23;

        //Act
        userService.createUser(name, email, age);

        //Assert
        User expectedUser = new User(name, email, age);
        verify(userDao).save(expectedUser);
    }

    @Test
    @DisplayName("Если пользователь по ID найден должен вызываться userDao.update()")
    void shouldCallDaoUpdate_whenUserFindById() {
        //Arrange
        Long id = 1L;
        User existingUser = new User("Ivan", "ivan@mail.ru", 20);
        existingUser.setId(id);

        when(userDao.findById(id)).thenReturn(Optional.of(existingUser));

        //Act
        userService.updateUser(id, "Ivan", "ivan@mail.ru", 21);

        //Assert
        verify(userDao).update(any(User.class));
    }

    @Test
    @DisplayName("Если пользователь по ID не найден должно выбрасываться IllegalArgumentException")
    void shouldThrowException_whenUserIdNotFound() {
        //Arrange
        Long id = 2L;

        when(userDao.findById(id)).thenReturn(Optional.empty());

        //Act + Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.updateUser(id, "Ivan", "ivan@yandex.ru", 20);
        });
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    @DisplayName("При вызове deleteUser должен вызываться userDao.deleteById()")
    void shouldCallDaoDeleteById_whenDeleteUser() {
        //Arrange
        Long id = 1L;

        //Act
        userService.deleteUser(id);

        //Assert
        verify(userDao).deleteById(id);
    }

    @Test
    @DisplayName("Если ID найден возвращает пользователя")
    void shouldReturnUser_whenUserFindById() {
        //Arrange
        Long id = 1L;
        User existingUser = new User("Ivan", "ivan@mail.ru", 20);
        existingUser.setId(id);

        when(userDao.findById(id)).thenReturn(Optional.of(existingUser));

        //Act
        Optional<User> result = userService.getUserById(id);

        //Assert
        assertTrue(result.isPresent());
        assertEquals(existingUser, result.get());
    }

    @Test
    @DisplayName("Возвращает список всех пользователей")
    void shouldReturnListAllUsers_whenCallUserDaoFindAll() {
        //Arrange
        User user1 = new User("Max", "max@gmail.com", 30);
        User user2 = new User("Misha", "misha@gmail.com", 20);
        List<User> users = List.of(user1, user2);

        when(userDao.findAll()).thenReturn(users);

        //Act
        List<User> result = userService.getAllUsers();

        //Assert
        assertEquals(users, result);
        assertEquals(2, result.size());
    }

    @ParameterizedTest(name = "Имя не может быть пустым: [{0}]")
    @ValueSource(strings = {"", "   "})
    void shouldThrowException_whenNameIsBlank(String invalidName) {
        //Act + assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(invalidName, "ivan@mail.ru", 20);
        });
    }

    @Test
    @DisplayName("Имя не может быть null")
    void shouldThrowException_whenNameIsNull() {
        //Act + assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(null, "ivan@mail.ru", 20);
        });
    }

    @Test
    @DisplayName("Название почты невалидное без символа @")
    void shouldThrowException_whenInvalidEmail() {
        //Act + assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("Ivan", "InvalidEmail", 20);
        });
    }

    @ParameterizedTest(name = "Возраст {0} должен быть невалидным")
    @ValueSource(ints = {-1, 0, 151, 200})
    void shouldThrowException_whenAgeInvalid(Integer invalidAge) {
        //Act + assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser("Ivan", "ivan@mail.ru", invalidAge);
        });
    }
}
