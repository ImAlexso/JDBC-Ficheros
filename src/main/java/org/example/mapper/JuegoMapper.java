package org.example.mapper;

import org.example.model.Juego;

import java.sql.ResultSet;
import java.sql.SQLException;

public class JuegoMapper implements JdbcMapper<Juego> {
    @Override
    public Juego map(ResultSet rs) throws SQLException{
        Juego j = new Juego();

        j.setId(rs.getInt("id"));
        j.setTitulo(rs.getString("titulo"));
        j.setPlataforma(rs.getString("plataforma"));
        j.setGenero(rs.getString("genero"));
        int anio = rs.getInt("anio");
        j.setAnio(rs.wasNull() ? null : anio);
        j.setDesarrollador(rs.getString("desarrollador"));
        j.setEditor(rs.getString("editor"));
        boolean edEspecial = rs.getBoolean("edicion_especial");
        j.setEdicionEspecial(rs.wasNull() ? null : edEspecial);
        j.setEstado(rs.getString("estado"));
        double valor = rs.getDouble("valor_estimado");
        j.setValorEstimado(rs.wasNull() ? null : valor);
        j.setNotas(rs.getString("notas"));

        return j;
    }
}
