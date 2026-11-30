package ru.guu.lab11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;


public final class Main {

    private static final Path DEFAULT_LIBRARY = Path.of("library.txt");
    private static final Path DEMO_LIBRARY = Path.of("library-demo.txt");
    private static final Path EXAMPLE_FILE = Path.of("example.txt");

    private final Scanner scanner;
    private Library library;

    private Main(Scanner scanner, Library library) {
        this.scanner = scanner;
        this.library = library;
    }

    public static void main(String[] args) {
        try {
            FileDemo.run(EXAMPLE_FILE);
        } catch (IOException e) {
            System.err.println("Ошибка демонстрации файлов: " + e.getMessage());
        }

        boolean demo = args.length > 0 && "--demo".equals(args[0]);
        Path file = demo ? DEMO_LIBRARY : DEFAULT_LIBRARY;

        if (demo) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                System.err.println("Не удалось очистить демонстрационный файл: " + e.getMessage());
            }
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            Library library = Library.load(file);
            Main app = new Main(scanner, library);
            if (demo) {
                app.runDemo();
            } else {
                app.runMenu();
            }
        } catch (Library.LibraryException e) {
            System.err.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }

    private void runMenu() {
        System.out.println("Библиотека книг. Файл: " + library.getFile().toAbsolutePath());
        while (true) {
            System.out.println("""

                    Меню:
                      1 — добавить книгу
                      2 — показать все книги
                      3 — удалить книгу по названию
                      4 — найти книги по автору
                      0 — выход""");
            System.out.print("Выбор: ");
            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            switch (choice) {
                case "1" -> addBook();
                case "2" -> printAll();
                case "3" -> deleteBook();
                case "4" -> findByAuthor();
                case "0" -> {
                    System.out.println("До свидания.");
                    return;
                }
                default -> System.out.println("Неизвестный пункт меню: " + choice);
            }
        }
    }

    private void addBook() {
        System.out.print("Название: ");
        String title = scanner.nextLine();
        System.out.print("Автор: ");
        String author = scanner.nextLine();
        System.out.print("Год издания: ");
        String yearText = scanner.nextLine();
        System.out.print("Жанр: ");
        String genre = scanner.nextLine();

        int year;
        try {
            year = Integer.parseInt(yearText.trim());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: год должен быть целым числом, получено «" + yearText + "».");
            return;
        }
        try {
            Book book = new Book(title, author, year, genre);
            library.add(book);
            System.out.println("Книга добавлена: " + book);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void printAll() {
        List<Book> books = library.all();
        if (books.isEmpty()) {
            System.out.println("Список книг пуст.");
            return;
        }
        System.out.println("Всего книг: " + books.size());
        for (int i = 0; i < books.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + books.get(i));
        }
    }

    private void deleteBook() {
        System.out.print("Название книги для удаления: ");
        String title = scanner.nextLine();
        List<Book> matches = library.all().stream()
                .filter(book -> book.sameTitle(title))
                .toList();
        if (matches.isEmpty()) {
            System.out.println("Книга с названием «" + title.trim() + "» не найдена.");
            return;
        }
        System.out.println("Найдено совпадений: " + matches.size());
        matches.forEach(book -> System.out.println("  " + book));
        System.out.print("Удалить все эти записи? (y/n): ");
        String answer = scanner.nextLine().trim();
        if (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("д")) {
            System.out.println("Удаление отменено.");
            return;
        }
        int removed = library.deleteByTitle(title);
        System.out.println("Удалено записей: " + removed + ". Файл перезаписан.");
    }

    private void findByAuthor() {
        System.out.print("Автор (или часть имени): ");
        String query = scanner.nextLine();
        List<Book> found = library.findByAuthor(query);
        if (found.isEmpty()) {
            System.out.println("Совпадений по автору «" + query.trim() + "» нет.");
            return;
        }
        System.out.println("Найдено книг: " + found.size());
        found.forEach(book -> System.out.println("  " + book));
    }

    /** Автоматический сценарий для проверки без ручного ввода. */
    private void runDemo() {
        System.out.println("=== Демонстрация библиотеки (файл " + library.getFile().toAbsolutePath() + ") ===");
        library.add(new Book("Мастер и Маргарита", "Михаил Булгаков", 1967, "роман"));
        library.add(new Book("Собачье сердце", "Михаил Булгаков", 1925, "повесть"));
        library.add(new Book("Преступление и наказание", "Фёдор Достоевский", 1866, "роман"));
        System.out.println("Добавлено 3 книги.");

        System.out.println("\nСписок всех книг:");
        library.all().forEach(book -> System.out.println("  " + book));

        System.out.println("\nПоиск по автору «булгаков» (без учёта регистра):");
        library.findByAuthor("булгаков").forEach(book -> System.out.println("  " + book));

        System.out.println("\nПоиск по автору «Толстой»:");
        List<Book> tolstoy = library.findByAuthor("Толстой");
        if (tolstoy.isEmpty()) {
            System.out.println("  Совпадений нет.");
        }

        System.out.println("\nУдаление книги «Собачье сердце» (подтверждение уже дано):");
        int removed = library.deleteByTitle("Собачье сердце");
        System.out.println("  Удалено записей: " + removed);

        System.out.println("\nСписок после удаления:");
        library.all().forEach(book -> System.out.println("  " + book));

        // Повторное чтение с диска показывает, что данные сохранились.
        Library reloaded = Library.load(library.getFile());
        System.out.println("\nПосле повторного чтения файла книг: " + reloaded.all().size());
        reloaded.all().forEach(book -> System.out.println("  " + book));
    }
}
