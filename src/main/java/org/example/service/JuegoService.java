package org.example.service;

import org.example.dao.Dao;
import org.example.model.Juego;
import org.example.repository.JuegoFileRepository;

import java.nio.file.Path;
import java.util.*;

public class JuegoService {
    private final Dao<Juego> juegoDao;
    private final JuegoFileRepository juegoFileRepository;

    public JuegoService(Dao<Juego> juegoDao, JuegoFileRepository juegoFileRepository) {
        this.juegoDao = juegoDao;
        this.juegoFileRepository = juegoFileRepository;
    }
    public void exportBdToFile(Path path){
        List<Juego> juegos=juegoDao.findAll();
        juegoFileRepository.overwrite(path, juegos);
    }
    public void importFileToBd(Path path){
        try{
            List<Juego> juegos = juegoFileRepository.findAll(path);
            List<Juego> juegoswithId = new ArrayList<>();
            List<Juego> juegoswithoutId = new ArrayList<>();
            for(Juego juego:juegos){
                if(juego.getId()!=null){
                    juegoswithId.add(juego);
                }else {
                    juegoswithoutId.add(juego);
                }
            }
            Set<Integer> ids = new HashSet<>();
            for (Juego j : juegoswithId) {
                if (!ids.add(j.getId())) {
                    throw new IllegalStateException("Id duplicado en fichero: " + j.getId());
                }
            }
            juegoswithId.sort(Comparator.comparing(Juego::getId));
            juegoDao.deleteAll();
                for(Juego juego:juegoswithId){
                    juegoDao.insertWithId(juego);
                }
                for(Juego juego:juegoswithoutId){
                    juegoDao.save(juego);
                }

        }catch(Exception e){
            throw new RuntimeException("Error importando fichero a BD: " + path, e);
        }
    }
}
