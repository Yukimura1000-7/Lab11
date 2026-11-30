package ru.guu.lab11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {

    private final Path file;
    private final List<Book> books = new ArrayList<>();

    private Library(Path file) {
        this.file = file;
    }

    /**
     * Читает библиотеку из файла. Если файла ещё нет — возвращает пустую библиотеку
     * (файл появится при первом сохранении).
     */
    public static Library load(Path file) {
        Library library = new Library(file);
        if (!Files.exists(file)) {
            System.out.println("Файл " + file.toAbsolutePath() + " не найден — начинаем с пустого списка.");
            return library;
        }
        if (!Files.isRegularFile(file)) {
            throw new LibraryException("Путь " + file.toAbsolutePath() + " не является файлом");
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue; // пустые строки не считаются книгами
                }
                try {
                    library.books.add(Book.fromLine(line));
                } catch (IllegalArgumentException e) {
                    System.err.println("Строка " + lineNumber + " пропущена: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new LibraryException("Не удалось прочитать файл " + file.toAbsolutePath(), e);
        }
        return library;
    }

    /** Перезаписывает файл текущим списком (UTF-8, каждая книга с новой строки). */
    public void save() {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = new ArrayList<>(books.size());
            for (Book book : books) {
                lines.add(book.toLine());
            }
            // Пишем во временный файл и подменяем основной: файл не останется наполовину записанным.
            Path temp = Files.createTempFile(parent, "library", ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicNotSupported) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new LibraryException("Не удалось сохранить файл " + file.toAbsolutePath(), e);
        }
    }

    public void add(Book book) {
        books.add(book);
        save();
    }

    /**
     * Удаляет все книги с указанным названием (без учёта регистра).
     * В интерфейсе удаление подтверждается пользователем заранее.
     *
     * @return количество удалённых записей
     */
    public int deleteByTitle(String title) {
        int before = books.size();
        books.removeIf(book -> book.sameTitle(title));
        int removed = before - books.size();
        if (removed > 0) {
            save();
        }
        return removed;
    }

    /** Поиск по автору без учёта регистра; пустой запрос не даёт совпадений. */
    public List<Book> findByAuthor(String authorQuery) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.authorMatches(authorQuery)) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> all() {
        return Collections.unmodifiableList(books);
    }

    public Path getFile() {
        return file;
    }

    /** Ошибка доступа к файлу с понятным пользователю сообщением. */
    public static class LibraryException extends RuntimeException {
        public LibraryException(String message) {
            super(message);
        }

        public LibraryException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
