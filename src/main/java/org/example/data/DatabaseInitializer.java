package org.example.data;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void init(DataSource ds) {
        String sql = """
            CREATE TABLE IF NOT EXISTS juegos (
                id INT AUTO_INCREMENT PRIMARY KEY,
                titulo VARCHAR(150) NOT NULL,
                plataforma VARCHAR(50) NOT NULL,
                genero VARCHAR(50),
                anio INT,
                desarrollador VARCHAR(100),
                editor VARCHAR(100),
                edicion_especial TINYINT,
                estado VARCHAR(50),
                valor_estimado DOUBLE,
                notas TEXT
            )
        """;

        try (Connection conn = ds.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
