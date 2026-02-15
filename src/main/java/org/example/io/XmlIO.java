package org.example.io;

import org.example.model.Juego;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class XmlIO {

    public void writeAll(Path path, List<Juego> juegos) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try {
            // 1) Crear documento XML en memoria
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbf.newDocumentBuilder();
            Document doc = builder.newDocument();

            // 2) Root <juegos>
            Element root = doc.createElement("juegos");
            doc.appendChild(root);

            // 3) Por cada Juego, crear <juego> con sus hijos
            for (Juego j : juegos) {
                Element juegoEl = doc.createElement("juego");

                // Si un campo es null, NO creamos el nodo (así al leer: si no existe => null)
                appendIfNotNull(doc, juegoEl, "id", j.getId());
                appendIfNotNull(doc, juegoEl, "titulo", j.getTitulo());
                appendIfNotNull(doc, juegoEl, "plataforma", j.getPlataforma());
                appendIfNotNull(doc, juegoEl, "genero", j.getGenero());
                appendIfNotNull(doc, juegoEl, "anio", j.getAnio());
                appendIfNotNull(doc, juegoEl, "desarrollador", j.getDesarrollador());
                appendIfNotNull(doc, juegoEl, "editor", j.getEditor());
                appendIfNotNull(doc, juegoEl, "edicionEspecial", j.getEdicionEspecial());
                appendIfNotNull(doc, juegoEl, "estado", j.getEstado());
                appendIfNotNull(doc, juegoEl, "valorEstimado", j.getValorEstimado());
                appendIfNotNull(doc, juegoEl, "notas", j.getNotas());

                root.appendChild(juegoEl);
            }

            // 4) Guardar a fichero con Transformer
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();

            // Para que el XML salga "bonito" (indentado)
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));

        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("Error escribiendo XML: " + path, e);
        }
    }

    public List<Juego> readAll(Path path) throws IOException {
        List<Juego> juegos = new ArrayList<>();
        if (Files.notExists(path)) {
            return juegos;
        }

        try {
            // 1) Parsear el XML del fichero a Document
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = dbf.newDocumentBuilder();
            Document doc = builder.parse(path.toFile());
            doc.getDocumentElement().normalize();

            // 2) Obtener todos los <juego>
            NodeList lista = doc.getElementsByTagName("juego");

            for (int i = 0; i < lista.getLength(); i++) {
                Node node = lista.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;

                Element juegoEl = (Element) node;

                Juego j = new Juego();
                j.setId(parseIntOrNull(getText(juegoEl, "id")));
                j.setTitulo(emptyToNull(getText(juegoEl, "titulo")));
                j.setPlataforma(emptyToNull(getText(juegoEl, "plataforma")));
                j.setGenero(emptyToNull(getText(juegoEl, "genero")));
                j.setAnio(parseIntOrNull(getText(juegoEl, "anio")));
                j.setDesarrollador(emptyToNull(getText(juegoEl, "desarrollador")));
                j.setEditor(emptyToNull(getText(juegoEl, "editor")));
                j.setEdicionEspecial(parseBooleanOrNull(getText(juegoEl, "edicionEspecial")));
                j.setEstado(emptyToNull(getText(juegoEl, "estado")));
                j.setValorEstimado(parseDoubleOrNull(getText(juegoEl, "valorEstimado")));
                j.setNotas(emptyToNull(getText(juegoEl, "notas")));

                juegos.add(j);
            }

            return juegos;

        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Error leyendo XML: " + path, e);
        }
    }

    // ---------------- Helpers (estilo CsvIO) ----------------

    private void appendIfNotNull(Document doc, Element parent, String tag, Object value) {
        if (value == null) return;
        Element el = doc.createElement(tag);
        el.setTextContent(String.valueOf(value));
        parent.appendChild(el);
    }

    // Devuelve el texto de <tag>...</tag>. Si no existe o está vacío => null
    private String getText(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return null;
        String text = nl.item(0).getTextContent();
        return emptyToNull(text);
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
