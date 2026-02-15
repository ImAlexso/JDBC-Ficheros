package org.example.io;

import org.example.model.Juego;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class CsvIO {
    public void writeAll(Path path, List<Juego> juegos) throws IOException {
        Path parent= path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try(BufferedWriter bw =Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            String cabecera = "id;titulo;plataforma;genero;anio;desarrollador;editor;edicionEspecial;estado;valorEstimado;notas";
            bw.write(cabecera);
            bw.newLine();
            for(Juego juego : juegos){
                String line= toStr(juego.getId())+";"+
                        toStr(juego.getTitulo()) + ";" +
                        toStr(juego.getPlataforma()) + ";" +
                        toStr(juego.getGenero()) + ";" +
                        toStr(juego.getAnio()) + ";" +
                        toStr(juego.getDesarrollador()) + ";" +
                        toStr(juego.getEditor()) + ";" +
                        toStr(juego.getEdicionEspecial()) + ";" +
                        toStr(juego.getEstado()) + ";" +
                        toStr(juego.getValorEstimado()) + ";" +
                        toStr(juego.getNotas());
                bw.write(line);
                bw.newLine();
            }

        }

    }
    public List<Juego> readAll(Path path) throws IOException {
        List<Juego> juegos = new ArrayList<>();
        if(Files.notExists(path)){
            return juegos;
        }
        try(BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)){
            String line;
            boolean firstLine = true;
            while ((line= br.readLine()) != null){
                line = line.trim();
                if(line.isEmpty()){
                    continue;
                }
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String[] parts = line.split(";", -1);
                if (parts.length != 11) {
                    throw new IllegalArgumentException("Línea CSV inválida: " + line);
                }
                Juego j = new Juego();
                j.setId(parseIntOrNull(parts[0]));
                j.setTitulo(emptyToNull(parts[1]));
                j.setPlataforma(emptyToNull(parts[2]));
                j.setGenero(emptyToNull(parts[3]));
                j.setAnio(parseIntOrNull(parts[4]));
                j.setDesarrollador(emptyToNull(parts[5]));
                j.setEditor(emptyToNull(parts[6]));
                j.setEdicionEspecial(parseBooleanOrNull(parts[7]));
                j.setEstado(emptyToNull(parts[8]));
                j.setValorEstimado(parseDoubleOrNull(parts[9]));
                j.setNotas(emptyToNull(parts[10]));
                juegos.add(j);
            }
        }
        return juegos;
    }
    private String toStr(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
    private String emptyToNull(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }
    private Integer parseIntOrNull(String s) {
        s = emptyToNull(s);
        return s == null ? null : Integer.valueOf(s);
    }
    private Double parseDoubleOrNull(String s) {
        s = emptyToNull(s);
        return s == null ? null : Double.valueOf(s);
    }
    private Boolean parseBooleanOrNull(String s) {
        s = emptyToNull(s);
        return s == null ? null : Boolean.valueOf(s);
    }

}
