package org.example.controller;

import org.example.dao.JuegoDao;
import org.example.model.Juego;
import org.example.repository.JuegoFileRepository;
import org.example.service.JuegoService;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class AppController {

    // Formatos disponibles para fichero
    private enum Format { CSV, XML, JSON }

    // BD
    private final JuegoDao juegoDao;

    // Ficheros (CRUD)
    private final JuegoFileRepository repoCsv;
    private final JuegoFileRepository repoXml;
    private final JuegoFileRepository repoJson;

    // Import/Export (BD <-> fichero)
    private final JuegoService serviceCsv;
    private final JuegoService serviceXml;
    private final JuegoService serviceJson;

    private final Scanner sc = new Scanner(System.in);

    public AppController(
            JuegoDao juegoDao,
            JuegoFileRepository repoCsv, JuegoFileRepository repoXml, JuegoFileRepository repoJson,
            JuegoService serviceCsv, JuegoService serviceXml, JuegoService serviceJson
    ) {
        this.juegoDao = juegoDao;
        this.repoCsv = repoCsv;
        this.repoXml = repoXml;
        this.repoJson = repoJson;

        this.serviceCsv = serviceCsv;
        this.serviceXml = serviceXml;
        this.serviceJson = serviceJson;
    }

    // =========================================================
    //                  BUCLE PRINCIPAL
    // =========================================================
    public void run() {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n==============================");
            System.out.println("         JUEGOS APP");
            System.out.println("==============================");
            System.out.println("1) Operaciones BD (JDBC)");
            System.out.println("2) Operaciones FICHERO (CRUD)");
            System.out.println("3) Import / Export (BD <-> Fichero)");
            System.out.println("0) Salir");
            System.out.println("------------------------------");

            int op = readInt("Opción: ");

            try {
                switch (op) {
                    case 1 -> menuBd();
                    case 2 -> menuFicherosCrud();
                    case 3 -> menuImportExport();
                    case 0 -> salir = true;
                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                // Aquí cae cualquier RuntimeException del DAO/Repo/Service
                System.out.println("ERROR: " + e.getMessage());
            }

            if (!salir) pause();
        }

        System.out.println("Saliendo...");
    }

    // =========================================================
    //                     MENÚ BD (JDBC)
    // =========================================================
    private void menuBd() {
        boolean volver = false;

        while (!volver) {
            System.out.println("\n========== BD (JDBC) ==========");
            System.out.println("1) Listar");
            System.out.println("2) Buscar por id");
            System.out.println("3) Insertar");
            System.out.println("4) Borrar por id");
            System.out.println("0) Volver");
            System.out.println("-------------------------------");

            int op = readInt("Opción: ");

            switch (op) {
                case 1 -> bdListar();
                case 2 -> bdBuscar();
                case 3 -> bdInsertar();
                case 4 -> bdBorrar();
                case 0 -> volver = true;
                default -> System.out.println("Opción inválida.");
            }

            if (!volver) pause();
        }
    }

    private void bdListar() {
        List<Juego> juegos = juegoDao.findAll();

        if (juegos == null || juegos.isEmpty()) {
            System.out.println("BD vacía.");
            return;
        }

        for (Juego j : juegos) {
            System.out.println(formatJuego(j));
        }
    }

    private void bdBuscar() {
        int id = readInt("Id: ");
        Optional<Juego> opt = juegoDao.findById(id);

        if (opt.isPresent()) {
            System.out.println(formatJuego(opt.get()));
        } else {
            System.out.println("No encontrado.");
        }
    }

    private void bdInsertar() {
        // En BD normalmente NO pedimos id (lo pone la BD o tu DAO)
        Juego j = readJuegoFromInput(false);
        juegoDao.save(j);
        System.out.println("Insertado en BD.");
    }

    private void bdBorrar() {
        int id = readInt("Id a borrar: ");
        Optional<Juego> opt = juegoDao.findById(id);

        if (opt.isEmpty()) {
            System.out.println("No existe ese id.");
            return;
        }

        juegoDao.delete(opt.get());
        System.out.println("Borrado.");
    }

    // =========================================================
    //               MENÚ FICHERO (CRUD sobre fichero)
    // =========================================================
    private void menuFicherosCrud() {
        // 1) elegir formato
        Format f = selectFormat();

        // 2) elegir ruta (default según formato)
        Path path = askPathForFormat(f);

        // 3) coger el repo correspondiente
        JuegoFileRepository repo = getRepoByFormat(f);

        boolean volver = false;
        while (!volver) {
            System.out.println("\n====== FICHERO CRUD (" + f + ") ======");
            System.out.println("Fichero: " + path);
            System.out.println("1) Listar");
            System.out.println("2) Buscar por id");
            System.out.println("3) Insertar (save)");
            System.out.println("4) Actualizar (update)");
            System.out.println("5) Borrar (delete)");
            System.out.println("0) Volver");
            System.out.println("-------------------------------------");

            int op = readInt("Opción: ");
            switch (op) {
                case 1 -> fileListar(repo, path);
                case 2 -> fileBuscar(repo, path);
                case 3 -> fileInsertar(repo, path);
                case 4 -> fileActualizar(repo, path);
                case 5 -> fileBorrar(repo, path);
                case 0 -> volver = true;
                default -> System.out.println("Opción inválida.");
            }

            if (!volver) pause();
        }
    }

    private void fileListar(JuegoFileRepository repo, Path path) {
        List<Juego> juegos = repo.findAll(path);

        if (juegos == null || juegos.isEmpty()) {
            System.out.println("Fichero vacío / no existe.");
            return;
        }

        // Sin ordenar, tal cual viene del fichero (más “humano”)
        for (Juego j : juegos) {
            System.out.println(formatJuego(j));
        }
    }

    private void fileBuscar(JuegoFileRepository repo, Path path) {
        int id = readInt("Id: ");
        Optional<Juego> opt = repo.findById(path, id);

        if (opt.isPresent()) {
            System.out.println(formatJuego(opt.get()));
        } else {
            System.out.println("No encontrado.");
        }
    }

    private void fileInsertar(JuegoFileRepository repo, Path path) {
        // En fichero permitimos id opcional:
        // - si lo pones, se respeta (si no existe)
        // - si lo dejas vacío, el repo genera maxId+1
        Juego j = readJuegoFromInput(true);
        repo.save(path, j);
        System.out.println("Insertado en fichero.");
    }

    private void fileActualizar(JuegoFileRepository repo, Path path) {
        // Para update necesitas ID sí o sí
        Juego j = readJuegoFromInput(true);

        if (j.getId() == null) {
            System.out.println("Para update necesitas id.");
            return;
        }

        boolean ok = repo.update(path, j);
        if (ok) System.out.println("Actualizado.");
        else System.out.println("No existe ese id.");
    }

    private void fileBorrar(JuegoFileRepository repo, Path path) {
        int id = readInt("Id a borrar: ");
        boolean ok = repo.delete(path, id);

        if (ok) System.out.println("Borrado.");
        else System.out.println("No existe ese id.");
    }

    // =========================================================
    //                 MENÚ IMPORT / EXPORT
    // =========================================================
    private void menuImportExport() {
        boolean volver = false;

        while (!volver) {
            System.out.println("\n====== IMPORT / EXPORT ======");
            System.out.println("1) Exportar BD -> Fichero");
            System.out.println("2) Importar Fichero -> BD");
            System.out.println("0) Volver");
            System.out.println("-----------------------------");

            int op = readInt("Opción: ");

            switch (op) {
                case 1 -> exportBdToFile();
                case 2 -> importFileToBd();
                case 0 -> volver = true;
                default -> System.out.println("Opción inválida.");
            }

            if (!volver) pause();
        }
    }

    private void exportBdToFile() {
        Format f = selectFormat();
        Path path = askPathForFormat(f);

        JuegoService service = getServiceByFormat(f);
        service.exportBdToFile(path);

        System.out.println("Exportado BD -> " + f + " en: " + path);
    }

    private void importFileToBd() {
        Format f = selectFormat();
        Path path = askPathForFormat(f);

        JuegoService service = getServiceByFormat(f);
        service.importFileToBd(path);

        System.out.println("Importado " + f + " -> BD desde: " + path);
    }

    // =========================================================
    //         SELECCIÓN DE IMPLEMENTACIÓN SEGÚN FORMATO
    // =========================================================
    private JuegoFileRepository getRepoByFormat(Format f) {
        // Esto es lo más “humano”: un switch que devuelve el objeto correcto
        return switch (f) {
            case CSV -> repoCsv;
            case XML -> repoXml;
            case JSON -> repoJson;
        };
    }

    private JuegoService getServiceByFormat(Format f) {
        return switch (f) {
            case CSV -> serviceCsv;
            case XML -> serviceXml;
            case JSON -> serviceJson;
        };
    }

    // =========================================================
    //                      HELPERS DE CONSOLA
    // =========================================================
    private Format selectFormat() {
        while (true) {
            System.out.println("\nFormato:");
            System.out.println("1) CSV");
            System.out.println("2) XML");
            System.out.println("3) JSON");

            int op = readInt("Elige: ");

            switch (op) {
                case 1 -> { return Format.CSV; }
                case 2 -> { return Format.XML; }
                case 3 -> { return Format.JSON; }
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private Path askPathForFormat(Format f) {
        // ruta por defecto según formato
        String def;
        if (f == Format.CSV) def = "data/juegos.csv";
        else if (f == Format.XML) def = "data/juegos.xml";
        else def = "data/juegos.json";

        String s = readLine("Ruta (" + def + "): ");
        if (s.isBlank()) s = def;

        return Path.of(s.trim());
    }

    private Juego readJuegoFromInput(boolean allowId) {
        Juego j = new Juego();

        if (allowId) {
            // id opcional: si lo dejas en blanco -> null
            Integer id = readIntNullable("Id (vacío = null): ");
            j.setId(id);
        }

        j.setTitulo(readLine("Título: "));
        j.setPlataforma(readLine("Plataforma: "));
        j.setGenero(readLineNullable("Género (vacío = null): "));
        j.setAnio(readIntNullable("Año (vacío = null): "));
        j.setDesarrollador(readLineNullable("Desarrollador (vacío = null): "));
        j.setEditor(readLineNullable("Editor (vacío = null): "));
        j.setEdicionEspecial(readBooleanNullable("Edición especial (true/false o vacío): "));
        j.setEstado(readLineNullable("Estado (vacío = null): "));
        j.setValorEstimado(readDoubleNullable("Valor estimado (vacío = null): "));
        j.setNotas(readLineNullable("Notas (vacío = null): "));

        return j;
    }

    private String formatJuego(Juego j) {
        // salida clara por consola
        return "Juego{id=" + j.getId() +
                ", titulo='" + j.getTitulo() + '\'' +
                ", plataforma='" + j.getPlataforma() + '\'' +
                ", genero='" + j.getGenero() + '\'' +
                ", anio=" + j.getAnio() +
                ", desarrollador='" + j.getDesarrollador() + '\'' +
                ", editor='" + j.getEditor() + '\'' +
                ", edicionEspecial=" + j.getEdicionEspecial() +
                ", estado='" + j.getEstado() + '\'' +
                ", valorEstimado=" + j.getValorEstimado() +
                ", notas='" + j.getNotas() + '\'' +
                '}';
    }

    private void pause() {
        System.out.print("Enter para continuar...");
        sc.nextLine();
    }

    private String readLine(String text) {
        System.out.print(text);
        return sc.nextLine();
    }
    private int readInt(String text) {
        while (true) {
            String s = readLine(text).trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Número inválido.");
            }
        }
    }
    private Integer readIntNullable(String text) {
        String s = readLine(text).trim();
        if (s.isBlank()) return null;

        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            System.out.println("Número inválido, se guardará null.");
            return null;
        }
    }

    private Double readDoubleNullable(String text) {
        String s = readLine(text).trim();
        if (s.isBlank()) return null;

        try {
            return Double.valueOf(s);
        } catch (NumberFormatException e) {
            System.out.println("Número inválido, se guardará null.");
            return null;
        }
    }

    private String readLineNullable(String text) {
        String s = readLine(text).trim();
        return s.isBlank() ? null : s;
    }

    private Boolean readBooleanNullable(String text) {
        String s = readLine(text).trim();
        if (s.isBlank()) return null;

        if (!s.equalsIgnoreCase("true") && !s.equalsIgnoreCase("false")) {
            System.out.println("Valor inválido (usa true/false), se guardará null.");
            return null;
        }

        return Boolean.valueOf(s);
    }

}
