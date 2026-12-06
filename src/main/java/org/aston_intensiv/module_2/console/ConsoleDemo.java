package org.aston_intensiv.module_2.console;

import org.aston_intensiv.module_2.HibernateUtil;
import org.aston_intensiv.module_2.dao.UserDao;
import org.aston_intensiv.module_2.dao.UserDaoImpl;
import org.aston_intensiv.module_2.entity.User;
import org.aston_intensiv.module_2.service.UserService;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleDemo {
    public static void main(String[] args) {

        UserDao userDao = new UserDaoImpl();
        UserService userService = new UserService(userDao);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("1. Создать пользователя");
            System.out.println("2. Найти пользователя по id");
            System.out.println("3. Показать всех пользователей");
            System.out.println("4. Обновить данные пользователя");
            System.out.println("5. Удалить пользователя по id");
            System.out.println("0. Выйти из приложения");

            int choice = 0;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Ошибка: введите число");
                scanner.nextLine();
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("Введите имя: ");
                    String name = scanner.nextLine();
                    System.out.println("Введите email");
                    String email = scanner.nextLine();
                    System.out.println("Введите возраст");
                    Integer age = null;
                    try {
                        age = scanner.nextInt();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Ошибка: возраст должен быть числом");
                        scanner.nextLine();
                        break;
                    }
                    try {
                        userService.createUser(name, email, age);
                        System.out.println("Пользователь успешно создан");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.println("Введите id пользователя");
                    Long id = null;
                    try {
                        id = scanner.nextLong();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Ошибка: id должен быть числом");
                        scanner.nextLine();
                        break;
                    }
                    Optional<User> user = userService.getUserById(id);
                    if (user.isPresent()) {
                        System.out.println("Найден пользователь: " + user.get());
                    } else {
                        System.out.println("Пользователь с таким id: " + id + " не найден ");
                    }
                    break;

                case 3:
                    System.out.println("Найденные пользователи");
                    List<User> users = userService.getAllUsers();
                    if (users.isEmpty()) {
                        System.out.println("Список пользователей пуст");
                    } else {
                        users.forEach(System.out::println);
                    }
                    break;

                case 4:
                    System.out.println("Введите id пользователя");
                    id = null;
                    try {
                        id = scanner.nextLong();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Ошибка: id должен быть числом");
                        scanner.nextLine();
                        break;
                    }
                    System.out.println("Введите имя: ");
                    name = scanner.nextLine();
                    System.out.println("Введите email");
                    email = scanner.nextLine();
                    System.out.println("Введите возраст");
                    age = null;
                    try {
                        age = scanner.nextInt();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Ошибка: возраст должен быть числом");
                        scanner.nextLine();
                        break;
                    }
                    try {
                        userService.updateUser(id, name, email, age);
                        System.out.println("Пользователь успешно изменен");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;

                case 5:
                    System.out.println("Для удаления введите id пользователя");
                    id = null;
                    try {
                        id = scanner.nextLong();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Ошибка: id должен быть числом");
                        scanner.nextLine();
                        break;
                    }
                    user = userService.getUserById(id);
                    if (user.isEmpty()) {
                        System.out.println("Пользователь с id " + id + " не найден");
                    } else {
                        userService.deleteUser(id);
                        System.out.println("Пользователь удален");
                    }
                    break;

                case 0:
                    HibernateUtil.shutdown();
                    return;
                default:
                    System.out.println("неверный выбор. Повторите попытку");
            }
        }
    }
}
