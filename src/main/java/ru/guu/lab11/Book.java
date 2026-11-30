package ru.guu.lab11;

import java.time.Year;
import java.util.Objects;


public class Book {

    private static final String SEPARATOR = ";";

    private final String title;
    private final String author;
    private final int year;
    private final String genre;

    public Book(String title, String author, int year, String genre) {
        this.title = requireField(title, "Название");
        this.author = requireField(author, "Автор");
        this.genre = requireField(genre, "Жанр");
        int currentYear = Year.now().getValue();
        if (year < 1 || year > currentYear + 1) {
            throw new IllegalArgumentException(
                    "Год издания должен быть от 1 до " + (currentYear + 1) + ", получено: " + year);
        }
        this.year = year;
    }

    private static String requireField(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» не может быть пустым");
        }
        String trimmed = value.trim();
        if (trimmed.contains(SEPARATOR)) {
            throw new IllegalArgumentException(
                    "Поле «" + fieldName + "» не может содержать символ «;» (разделитель формата)");
        }
        return trimmed;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public String getGenre() {
        return genre;
    }

    /** Строка формата «Название;Автор;Год;Жанр». */
    public String toLine() {
        return String.join(SEPARATOR, title, author, String.valueOf(year), genre);
    }

    /** Разбирает строку файла; при неверном количестве полей или годе — исключение. */
    public static Book fromLine(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Пустая строка не является записью книги");
        }
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException(
                    "Ожидалось 4 поля (Название;Автор;Год;Жанр), получено " + parts.length + ": " + line);
        }
        int year;
        try {
            year = Integer.parseInt(parts[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный год издания: «" + parts[2] + "»", e);
        }
        return new Book(parts[0], parts[1], year, parts[3]);
    }

    /** Совпадение названия без учёта регистра и лишних пробелов. */
    public boolean sameTitle(String otherTitle) {
        return otherTitle != null && title.equalsIgnoreCase(otherTitle.trim());
    }

    /** Поиск по автору без учёта регистра: достаточно вхождения подстроки. */
    public boolean authorMatches(String query) {
        return query != null && !query.isBlank()
                && author.toLowerCase().contains(query.trim().toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("«%s» — %s, %d, жанр: %s", title, author, year, genre);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return year == other.year
                && title.equalsIgnoreCase(other.title)
                && author.equalsIgnoreCase(other.author)
                && genre.equalsIgnoreCase(other.genre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title.toLowerCase(), author.toLowerCase(), year, genre.toLowerCase());
    }
}
