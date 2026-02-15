package org.example.repository;

import org.example.io.CsvIO;
import org.example.model.Juego;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JuegoCsvRepository implements JuegoFileRepository{
    private final CsvIO csvIO;

    public JuegoCsvRepository(CsvIO csvIO) {
        this.csvIO = csvIO;
    }

    @Override
    public List<Juego> findAll(Path path) {
        try {
            return csvIO.readAll(path);
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Juego> findById(Path path, Integer id) {
        return findAll(path).stream()
                .filter(j -> Objects.equals(j.getId(), id))
                .findFirst();
    }

    @Override
    public Juego save(Path path, Juego juego) {
        List<Juego> juegos = findAll(path);
        if(juego.getId()==null){
            Integer maxid = 0;
            for (Juego j : juegos) {
                if(j.getId() != null && maxid<j.getId()){
                    maxid = j.getId();
                }
            }
            juego.setId(maxid+1);
        }else{
            for(Juego j : juegos){
                if(Objects.equals(j.getId(), juego.getId())){
                    throw new IllegalArgumentException("Juego existente");
                }
            }
        }
        juegos.add(juego);
        try {
            csvIO.writeAll(path,juegos);
        }catch (IOException e){
            throw new RuntimeException(e);
        }
        return juego;
    }

    @Override
    public boolean update(Path path, Juego juego) {
        if(juego.getId()==null){
            throw new IllegalArgumentException("Id invalido");
        }
        List<Juego> juegos = findAll(path);
        boolean existe = false;
        int index = -1;
        for(int i=0;i<juegos.size();i++){
            if(Objects.equals(juegos.get(i).getId(), juego.getId())){
                index = i;
                i=juegos.size();
            }
        }
        if(index!=-1){
            juegos.set(index,juego);
            try{
                csvIO.writeAll(path,juegos);
                existe = true;
            }catch (IOException e){
                throw new RuntimeException(e);
            }
        }
        return existe;
    }

    @Override
    public boolean delete(Path path, Integer id) {
        if(id==null){
            throw new IllegalArgumentException("Id invalido");
        }
        List<Juego> juegos = findAll(path);
        boolean existe = false;
        int index = -1;
        for(int i=0;i<juegos.size();i++){
            if(Objects.equals(juegos.get(i).getId(), id)){
                index = i;
                i=juegos.size();
            }
        }
        if(index!=-1){
            juegos.remove(index);
            try{
                csvIO.writeAll(path,juegos);
                existe = true;
            }catch (IOException e){
                throw new RuntimeException(e);
            }
        }
        return existe;
    }

    @Override
    public void overwrite(Path path, List<Juego> juegos) {
        try {
            csvIO.writeAll(path,juegos);
        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }

}
