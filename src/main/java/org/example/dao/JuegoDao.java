package org.example.dao;

import org.example.mapper.JuegoMapper;
import org.example.model.Juego;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JuegoDao implements Dao<Juego> {
    private final DataSource dataSource;
    private final JuegoMapper juegoMapper = new JuegoMapper();

    public JuegoDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // =========================================================
    //                     INSERT (AUTO ID)
    // =========================================================

    /**
     * Inserta un juego en la BD. El id lo genera la base de datos (AUTO_INCREMENT).
     *
     * @param j Juego a insertar (sin id)
     * @return Optional con el juego insertado (ya con id asignado) si se insertó, o Optional.empty si no
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public Optional<Juego> save(Juego j) {
        String sql = "INSERT INTO juegos (titulo, plataforma, genero, anio, desarrollador,"
                + " editor, edicion_especial, estado, valor_estimado, notas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, j.getTitulo());
            pst.setString(2, j.getPlataforma());
            pst.setString(3, j.getGenero());

            if (j.getAnio() == null) pst.setNull(4, Types.INTEGER);
            else pst.setInt(4, j.getAnio());

            pst.setString(5, j.getDesarrollador());
            pst.setString(6, j.getEditor());

            if (j.getEdicionEspecial() == null) pst.setNull(7, Types.TINYINT);
            else pst.setBoolean(7, j.getEdicionEspecial());

            pst.setString(8, j.getEstado());

            if (j.getValorEstimado() == null) pst.setNull(9, Types.DOUBLE);
            else pst.setDouble(9, j.getValorEstimado());

            pst.setString(10, j.getNotas());

            int filas = pst.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (keys.next()) {
                        j.setId(keys.getInt(1));
                    }
                }
                return Optional.of(j);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    // =========================================================
    //                        UPDATE
    // =========================================================

    /**
     * Actualiza un juego existente por id.
     * Importante: requiere que el Juego tenga id != null.
     *
     * @param j Juego con datos a actualizar (id obligatorio)
     * @return Optional con el juego actualizado si se modificó alguna fila; Optional.empty si no existe ese id o id es null
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public Optional<Juego> update(Juego j) {
        if (j.getId() == null) {
            return Optional.empty();
        }

        String sql = "UPDATE juegos SET "
                + "titulo=?, plataforma=?, genero=?, anio=?, desarrollador=?, editor=?, "
                + "edicion_especial=?, estado=?, valor_estimado=?, notas=? "
                + "WHERE id=?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, j.getTitulo());
            pst.setString(2, j.getPlataforma());
            pst.setString(3, j.getGenero());

            if (j.getAnio() == null) pst.setNull(4, Types.INTEGER);
            else pst.setInt(4, j.getAnio());

            pst.setString(5, j.getDesarrollador());
            pst.setString(6, j.getEditor());

            if (j.getEdicionEspecial() == null) pst.setNull(7, Types.TINYINT);
            else pst.setBoolean(7, j.getEdicionEspecial());

            pst.setString(8, j.getEstado());

            if (j.getValorEstimado() == null) pst.setNull(9, Types.DOUBLE);
            else pst.setDouble(9, j.getValorEstimado());

            pst.setString(10, j.getNotas());
            pst.setInt(11, j.getId());

            int resultado = pst.executeUpdate();
            if (resultado > 0) {
                // 🔥 Mejora pro: devolvemos el estado “real” de BD tras update (por si hay triggers/defaults)
                return findById(j.getId());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    // =========================================================
    //                        DELETE
    // =========================================================

    /**
     * Borra un juego por id (usando el id del objeto).
     *
     * @param j Juego con id (obligatorio)
     * @return Optional con el juego borrado si se borró; Optional.empty si id es null o no existía
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public Optional<Juego> delete(Juego j) {
        if (j.getId() == null) {
            return Optional.empty();
        }

        String sql = "DELETE FROM juegos WHERE id=?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, j.getId());
            int resultado = pst.executeUpdate();
            if (resultado > 0) {
                return Optional.of(j);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    // =========================================================
    //                        FIND ALL
    // =========================================================

    /**
     * Recupera todos los juegos de la BD.
     *
     * @return Lista de juegos (vacía si no hay registros)
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public List<Juego> findAll() {
        List<Juego> juegos = new ArrayList<>();

        // ✅ Mejor que SELECT * (estable si cambia el esquema)
        String sql = "SELECT id, titulo, plataforma, genero, anio, desarrollador, editor, "
                + "edicion_especial, estado, valor_estimado, notas "
                + "FROM juegos";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                juegos.add(juegoMapper.map(rs));
            }

            return juegos;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =========================================================
    //                        FIND BY ID
    // =========================================================

    /**
     * Busca un juego por id.
     *
     * @param id Identificador del juego
     * @return Optional con el juego si existe; Optional.empty si no existe
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public Optional<Juego> findById(Integer id) {
        String sql = "SELECT id, titulo, plataforma, genero, anio, desarrollador, editor, "
                + "edicion_especial, estado, valor_estimado, notas "
                + "FROM juegos WHERE id=?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            // ✅ SIEMPRE setear parámetros antes de ejecutar
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(juegoMapper.map(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    // =========================================================
    //                       DELETE ALL
    // =========================================================

    /**
     * Borra todos los registros de la tabla juegos.
     *
     * @return true si se ejecutó correctamente
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public boolean deleteAll() {
        String sql = "DELETE FROM juegos";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // =========================================================
    //                      INSERT WITH ID
    // =========================================================

    /**
     * Inserta un juego forzando el id (pensado para imports desde fichero).
     *
     * @param j Juego a insertar (puede incluir id)
     * @throws RuntimeException si ocurre un SQLException
     */
    @Override
    public void insertWithId(Juego j) {
        String sql = "INSERT INTO juegos (id, titulo, plataforma, genero, anio, desarrollador,"
                + " editor, edicion_especial, estado, valor_estimado, notas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (j.getId() == null) pst.setNull(1, Types.INTEGER);
            else pst.setInt(1, j.getId());

            pst.setString(2, j.getTitulo());
            pst.setString(3, j.getPlataforma());
            pst.setString(4, j.getGenero());

            if (j.getAnio() == null) pst.setNull(5, Types.INTEGER);
            else pst.setInt(5, j.getAnio());

            pst.setString(6, j.getDesarrollador());
            pst.setString(7, j.getEditor());

            if (j.getEdicionEspecial() == null) pst.setNull(8, Types.TINYINT);
            else pst.setBoolean(8, j.getEdicionEspecial());

            pst.setString(9, j.getEstado());

            if (j.getValorEstimado() == null) pst.setNull(10, Types.DOUBLE);
            else pst.setDouble(10, j.getValorEstimado());

            pst.setString(11, j.getNotas());

            pst.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
