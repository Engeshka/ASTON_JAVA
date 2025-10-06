package org.example;

import org.example.UserDAO;
import org.example.User;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final UserDAO userDAO = new UserDAO();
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
        String name = readString("Введите имя: ");
        String email = readString("Введите email: ");
        int age = readInt("Введите возраст: ");

        User user = new User(name,email,age);
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);

        userDAO.save(user);
        System.out.println("Пользователь добавлен: " + user);
    }

    private static void readUser() {
        String id = readString("Введите ID пользователя: ");
        User user = userDAO.getById(id);
        if (user != null) {
            System.out.println(user);
        } else {
            System.out.println("Пользователь не найден");
        }
    }

    private static void listUsers() {
        List<User> users = userDAO.getAll();
        if (users == null || users.isEmpty()) {
            System.out.println("Пользователи не найдены");
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void updateUser() {
        String id = readString("Введите ID пользователя для обновления: ");
        User user = userDAO.getById(id);
        if (user != null) {
            String name = readString("Введите новое имя (или оставить пустым): ");
            String email = readString("Введите новый email (или оставить пустым): ");
            String ageStr = readString("Введите новый возраст (или оставить пустым): ");

            if (!name.isBlank()) user.setName(name);
            if (!email.isBlank()) user.setEmail(email);
            if (!ageStr.isBlank()) user.setAge(Integer.parseInt(ageStr));

            userDAO.update(user);
            System.out.println("Обновленный пользователь: " + user);
        } else {
            System.out.println("Пользователь не найден");
        }
    }

    private static void deleteUser() {
        String id = readString("Введите ID пользователя для удаления: ");
        User user = userDAO.getById(id);
        if (user != null) {
            userDAO.delete(user);
            System.out.println("Пользователь удален");
        } else {
            System.out.println("Пользователь не найден");
        }
    }
}


