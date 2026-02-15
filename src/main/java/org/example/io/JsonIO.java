package org.example.io;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.Juego;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonIO {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Escribe la lista completa en formato JSON
    public void writeAll(Path path, List<Juego> juegos) throws IOException {

        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(path.toFile(), juegos);
    }

    // Lee todos los juegos del JSON
    public List<Juego> readAll(Path path) throws IOException {

        if (Files.notExists(path)) {
            return new ArrayList<>();
        }

        return objectMapper.readValue(
                path.toFile(),
                new TypeReference<List<Juego>>() {}
        );
    }
}
