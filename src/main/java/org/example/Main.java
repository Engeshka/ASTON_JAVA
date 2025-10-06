package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    // вместо прямого DAO держим сервис
    private static final UserService userService = new UserService(new UserDAO());
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readInt("Введите номер операции: ");
            switch (choice) {
                case 1:
                    createUser();
                    break;
                case 2:
                    readUser();    //Просмотр пользователя по ID
                    break;
                case 3:
                    listUsers();
                    break;
                case 4:
                    updateUser();
                    break;
                case 5:
                    deleteUser();
                    break;
                case 0:
                    System.out.println("Выход из программы");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Некорректный выбор");
                    break;
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nВыберите операцию:");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Просмотреть пользователя по ID");
        System.out.println("3. Список всех пользователей");
        System.out.println("4. Обновить пользователя");
        System.out.println("5. Удалить пользователя");
        System.out.println("0. Выход");
    }

    private static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(scanner.nextLine());
    }

    private static String readString(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static void createUser() {
        try {
            String name = readString("Введите имя: ");
            String email = readString("Введите email: ");
            Integer age = readInt("Введите возраст: ");

            User user = userService.create(name, email, age);
            System.out.println("Пользователь добавлен: " + user);
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    private static void readUser() {
        try {
            String id = readString("Введите ID пользователя: ");
            User user = userService.getById(id);
            if (user != null) System.out.println(user);
            else System.out.println("Пользователь не найден");
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    private static void listUsers() {
        List<User> users = userService.list();
        if (users == null || users.isEmpty()) {
            System.out.println("Пользователи не найдены");
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void updateUser() {
        try {
            String id = readString("Введите ID пользователя для обновления: ");
            String name = readString("Введите новое имя (или оставить пустым): ");
            String email = readString("Введите новый email (или оставить пустым): ");
            String ageStr = readString("Введите новый возраст (или оставить пустым): ");
            Integer age = ageStr.isBlank() ? null : Integer.parseInt(ageStr);

            User updated = userService.update(id,
                    name.isBlank() ? null : name,
                    email.isBlank() ? null : email,
                    age);

            if (updated != null) System.out.println("Обновленный пользователь: " + updated);
            else System.out.println("Пользователь не найден");
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    private static void deleteUser() {
        try {
            String id = readString("Введите ID пользователя для удаления: ");
            boolean ok = userService.delete(id);
            System.out.println(ok ? "Пользователь удален" : "Пользователь не найден");
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }
}


