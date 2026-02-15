package org.example.main;

import org.example.controller.AppController;
import org.example.dao.JuegoDao;
import org.example.data.DataSourceProvider;
import org.example.data.DatabaseInitializer;
import org.example.io.CsvIO;
import org.example.io.JsonIO;
import org.example.io.XmlIO;
import org.example.repository.*;
import org.example.service.JuegoService;

import javax.sql.DataSource;

public class Main {
    public static void main(String[] args) {

        DataSource ds = DataSourceProvider.create();
        DatabaseInitializer.init(ds);

        JuegoDao juegoDao = new JuegoDao(ds);

        JuegoFileRepository repoCsv = new JuegoCsvRepository(new CsvIO());
        JuegoFileRepository repoXml = new JuegoXmlRepository(new XmlIO());
        JuegoFileRepository repoJson = new JuegoJsonRepository(new JsonIO());

        JuegoService serviceCsv = new JuegoService(juegoDao, repoCsv);
        JuegoService serviceXml = new JuegoService(juegoDao, repoXml);
        JuegoService serviceJson = new JuegoService(juegoDao, repoJson);

        AppController controller = new AppController(
                juegoDao,
                repoCsv, repoXml, repoJson,
                serviceCsv, serviceXml, serviceJson
        );

        controller.run();
    }
}
