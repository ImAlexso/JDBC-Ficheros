package org.example.repository;

import org.example.io.XmlIO;
import org.example.model.Juego;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JuegoXmlRepository implements JuegoFileRepository {

    private final XmlIO xmlIO;

    public JuegoXmlRepository(XmlIO xmlIO) {
        this.xmlIO = xmlIO;
    }

    // Devuelve todos los juegos del XML
    @Override
    public List<Juego> findAll(Path path) {
        try {
            return xmlIO.readAll(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Busca un juego por id en el XML
    @Override
    public Optional<Juego> findById(Path path, Integer id) {
        return findAll(path).stream()
                .filter(j -> Objects.equals(j.getId(), id))
                .findFirst();
    }

    // Guarda un nuevo juego en el XML
    @Override
    public Juego save(Path path, Juego juego) {

        List<Juego> juegos = findAll(path);

        // Si no tiene id, generamos el siguiente id disponible
        if (juego.getId() == null) {

            Integer maxid = 0;

            for (Juego j : juegos) {
                if (j.getId() != null && maxid < j.getId()) {
                    maxid = j.getId();
                }
            }

            juego.setId(maxid + 1);

        } else {
            // Si tiene id, comprobamos que no exista ya
            for (Juego j : juegos) {
                if (Objects.equals(j.getId(), juego.getId())) {
                    throw new IllegalArgumentException("Juego existente");
                }
            }
        }

        juegos.add(juego);

        try {
            xmlIO.writeAll(path, juegos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return juego;
    }

    // Actualiza un juego existente en el XML
    @Override
    public boolean update(Path path, Juego juego) {

        if (juego.getId() == null) {
            throw new IllegalArgumentException("Id invalido");
        }

        List<Juego> juegos = findAll(path);

        boolean existe = false;
        int index = -1;

        for (int i = 0; i < juegos.size(); i++) {
            if (Objects.equals(juegos.get(i).getId(), juego.getId())) {
                index = i;
                i = juegos.size();
            }
        }

        if (index != -1) {

            juegos.set(index, juego);

            try {
                xmlIO.writeAll(path, juegos);
                existe = true;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return existe;
    }

    // Borra un juego por id del XML
    @Override
    public boolean delete(Path path, Integer id) {

        if (id == null) {
            throw new IllegalArgumentException("Id invalido");
        }

        List<Juego> juegos = findAll(path);

        boolean existe = false;
        int index = -1;

        for (int i = 0; i < juegos.size(); i++) {
            if (Objects.equals(juegos.get(i).getId(), id)) {
                index = i;
                i = juegos.size();
            }
        }

        if (index != -1) {

            juegos.remove(index);

            try {
                xmlIO.writeAll(path, juegos);
                existe = true;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return existe;
    }

    // Sobrescribe completamente el XML
    @Override
    public void overwrite(Path path, List<Juego> juegos) {
        try {
            xmlIO.writeAll(path, juegos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
