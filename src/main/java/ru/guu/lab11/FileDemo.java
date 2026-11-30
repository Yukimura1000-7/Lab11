package ru.guu.lab11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public final class FileDemo {

    private FileDemo() {
    }

    public static void run(Path exampleFile) throws IOException {
        System.out.println("=== Демонстрация Files ===");
        System.out.println("Рабочая папка: " + Path.of("").toAbsolutePath());
        System.out.println("Файл: " + exampleFile.toAbsolutePath());

        Path parent = exampleFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        // 1. Запись: writeString по умолчанию заменяет содержимое.
        String initial = "Первая строка" + System.lineSeparator()
                + "Вторая строка" + System.lineSeparator();
        Files.writeString(exampleFile, initial, StandardCharsets.UTF_8);
        System.out.println("\n[1] Записано " + initial.lines().count() + " строк.");

        // 2. Чтение всего файла.
        String content = Files.readString(exampleFile, StandardCharsets.UTF_8);
        System.out.println("[2] readString:\n" + content);

        // 3. Добавление строк: CREATE создаёт файл при отсутствии, APPEND — дописывает в конец.
        String extra = "Третья строка (добавлена)" + System.lineSeparator()
                + "Четвёртая строка (добавлена)" + System.lineSeparator();
        Files.writeString(exampleFile, extra, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        System.out.println("[3] Добавлено 2 строки, размер файла: " + Files.size(exampleFile) + " байт.");

        // 4. Построчное чтение через BufferedReader в try-with-resources.
        System.out.println("[4] Построчное чтение:");
        try (BufferedReader reader = Files.newBufferedReader(exampleFile, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                System.out.println("    " + number + ": " + line);
            }
        }

        // Дополнительно: readAllLines — весь файл списком строк.
        List<String> lines = Files.readAllLines(exampleFile, StandardCharsets.UTF_8);
        System.out.println("[5] readAllLines вернул строк: " + lines.size());
        System.out.println("=== Демонстрация завершена ===\n");
    }
}
