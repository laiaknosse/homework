package com.example.mockservice.file;

import com.example.mockservice.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;

@Component
public class FileWorker {

    private static final Logger log = LoggerFactory.getLogger(FileWorker.class);

    private static final Path OUTPUT_FILE =
            Paths.get(System.getProperty("user.home"), "homework-files", "users-log.txt");

    private static final String RANDOM_SOURCE = "random-users.txt";

    private final ObjectMapper objectMapper;

    public FileWorker(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }


    public void writeUserToFile(User user) {
        try {
            Path file = OUTPUT_FILE.toAbsolutePath();

            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            String json = objectMapper.writeValueAsString(user);
            Files.writeString(
                    file,
                    json + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            log.info("Сущность записана в файл: {}", file);
        } catch (IOException e) {
            log.error("Ошибка записи в файл", e);
            throw new UncheckedIOException("Не удалось записать сущность в файл: " + e.getMessage(), e);
        }
    }

    public String readRandomLine() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(RANDOM_SOURCE)) {
            if (is == null) {
                throw new IllegalStateException("Файл " + RANDOM_SOURCE + " не найден в resources");
            }
            List<String> lines = new java.io.BufferedReader(
                    new java.io.InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .filter(line -> !line.isBlank())
                    .toList();

            if (lines.isEmpty()) {
                throw new IllegalStateException("Файл " + RANDOM_SOURCE + " пуст");
            }
            int index = ThreadLocalRandom.current().nextInt(lines.size());
            return lines.get(index);
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка чтения файла " + RANDOM_SOURCE, e);
        }
    }
}