package org.example.repository;

import org.example.model.Juego;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public interface JuegoFileRepository {
    List<Juego> findAll(Path path);

    Optional<Juego> findById(Path path, Integer id);

    Juego save(Path path, Juego juego);

    boolean update(Path path, Juego juego);

    boolean delete(Path path, Integer id);

    void overwrite(Path path, List<Juego> juegos);

}
