package com.grupofuer.contactsearch;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class ContactSearch {

    private static final String[] EXTENSIONS = {".json", ".csv", ".txt", ".xml", ".yaml", ".yml"};

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: ContactSearch <termino> [opciones]");
            System.out.println();
            System.out.println("Opciones:");
            System.out.println("  -d|--directorio <path>   Directorio donde buscar (por defecto: actual)");
            System.out.println("  -t|--tipos <tipos>       Tipos de contacto a buscar (nombre, telefono, email, cargo, directores, gerentes, prensa, tecnicos, departamento, ubicacion, area)");
            System.out.println("  -c|--company <nombre>    Filtrar por nombre de empresa");
            System.out.println("  -o|--output <archivo>    Archivo de salida JSON con los resultados");
            System.exit(1);
        }

        String termino = args[0];
        String directorio = ".";
        List<String> tipos = Arrays.asList("nombre", "telefono", "email", "cargo", "departamento", "ubicacion", "area");
        String company = null;
        String output = null;

        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("-d") || args[i].equals("--directorio")) {
                directorio = args[++i];
            } else if (args[i].equals("-t") || args[i].equals("--tipos")) {
                tipos = Arrays.asList(args[++i].split(",")).stream()
                        .map(String::trim)
                        .collect(Collectors.toList());
            } else if (args[i].equals("-c") || args[i].equals("--company")) {
                company = args[++i];
            } else if (args[i].equals("-o") || args[i].equals("--output")) {
                output = args[++i];
            }
        }

        System.out.println("🔍 Buscando Contactos para: '" + termino + "'");
        System.out.println("   Directorio: " + directorio);
        System.out.println("   Tipos: " + String.join(", ", tipos));
        System.out.println();

        @SuppressWarnings("unchecked")
        Map<String, List<Map<String, Object>>> contactResults = SearchContacts(termino, directorio, tipos);
        Map<String, List<Map<String, Object>>> refResults = SearchReferencePersons(directorio, company);

        boolean allHadResults = false;

        System.out.println("=== DATOS DE CONTACTO ===");
        for (String ct : tipos) {
            if (contactResults.containsKey(ct) && !contactResults.get(ct).isEmpty()) {
                allHadResults = true;
                System.out.println("\n[" + ct.toUpperCase() + "] (" + contactResults.get(ct).size() + " resultados):");
                for (int i = 0; i < Math.min(contactResults.get(ct).size(), 10); i++) {
                    Map<String, Object> r = contactResults.get(ct).get(i);
                    System.out.println("  - " + r.get("archivo") + ": " + r.get("contexto"));
                }
            }
        }

        System.out.println("\n=== PERSONAS DE REFERENCIA ===");
        for (String category : new String[]{"directores", "gerentes", "contacto_prensa", "tecnicos"}) {
            if (refResults.containsKey(category) && !refResults.get(category).isEmpty()) {
                allHadResults = true;
                System.out.println("\n[" + category.toUpperCase() + "] (" + refResults.get(category).size() + " resultados):");
                for (int i = 0; i < Math.min(refResults.get(category).size(), 10); i++) {
                    Map<String, Object> r = refResults.get(category).get(i);
                    String empresa = (String) r.getOrDefault("empresa", "N/A");
                    System.out.println("  - " + empresa + ": " + r.get("contexto"));
                }
            }
        }

        if (!allHadResults) {
            System.out.println("❌ No se encontraron resultados coincidentes.");
            System.exit(1);
        }

        // Guardar en archivo si se especifica
        if (output != null) {
            try {
                Map<String, Object> outputData = new LinkedHashMap<>();
                outputData.put("termino_busqueda", termino);
                outputData.put("directorio_busqueda", directorio);
                outputData.put("resultados_contacto", contactResults);
                outputData.put("resultados_referencia", refResults);

                String json = toJson(outputData);
                Files.write(Paths.get(output), json.getBytes("UTF-8"));
                System.out.println("\n💾 Resultados guardados en: " + output);
            } catch (IOException e) {
                System.err.println("❌ Error al guardar el archivo: " + e.getMessage());
            }
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, List<Map<String, Object>>> SearchContacts(
            String searchTerm, String directory, List<String> contactTypes) {

        Map<String, List<Map<String, Object>>> results = new LinkedHashMap<>();
        for (String ct : contactTypes) {
            results.put(ct, new ArrayList<>());
        }

        if (!Files.isDirectory(Paths.get(directory))) {
            return results;
        }

        try {
            List<Path> files = Files.walk(Paths.get(directory))
                    .filter(Files::isRegularFile)
                    .filter(f -> {
                        String name = f.getFileName().toString();
                        return Arrays.stream(EXTENSIONS)
                                .anyMatch(ext -> name.endsWith(ext));
                    })
                    .collect(Collectors.toList());

            for (Path file : files) {
                try {
                    String filename = file.getFileName().toString();
                    if (filename.startsWith(".")) continue;

                    String content = new String(Files.readAllBytes(file), "UTF-8");
                    String contentLower = content.toLowerCase();
                    String searchLower = searchTerm.toLowerCase();

                    if (contentLower.contains(searchLower)) {
                        for (String ct : contactTypes) {
                            switch (ct) {
                                case "nombre":
                                    if (hasNames(content, searchTerm)) {
                                        Map<String, Object> entry = new LinkedHashMap<>();
                                        entry.put("archivo", filename);
                                        entry.put("ruta", file.toAbsolutePath().toString());
                                        entry.put("contexto", extractContext(content, searchTerm, 100));
                                        results.get(ct).add(entry);
                                    }
                                    break;
                                case "telefono":
                                    if (hasPhoneNumber(content)) {
                                        Map<String, Object> entry = new LinkedHashMap<>();
                                        entry.put("archivo", filename);
                                        entry.put("ruta", file.toAbsolutePath().toString());
                                        entry.put("contexto", extractContext(content, searchTerm, 100));
                                        results.get(ct).add(entry);
                                    }
                                    break;
                                case "email":
                                    if (hasEmail(content)) {
                                        Map<String, Object> entry = new LinkedHashMap<>();
                                        entry.put("archivo", filename);
                                        entry.put("ruta", file.toAbsolutePath().toString());
                                        entry.put("contexto", extractContext(content, searchTerm, 100));
                                        results.get(ct).add(entry);
                                    }
                                    break;
                                case "cargo":
                                    if (hasExecutiveTitle(content)) {
                                        Map<String, Object> entry = new LinkedHashMap<>();
                                        entry.put("archivo", filename);
                                        entry.put("ruta", file.toAbsolutePath().toString());
                                        entry.put("contexto", extractContext(content, searchTerm, 100));
                                        results.get(ct).add(entry);
                                    }
                                    break;
                                case "departamento":
                                    contentLower = content.toLowerCase();
                                    if (contentLower.contains("departamento") || contentLower.contains("department"))
                                        results.get(ct).add(new LinkedHashMap<>() {{
                                            put("archivo", filename);
                                            put("ruta", file.toAbsolutePath().toString());
                                            put("contexto", extractContext(content, searchTerm, 100));
                                        }});
                                    break;
                                case "ubicacion":
                                    if (contentLower.contains("direccion") || contentLower.contains("address") || contentLower.contains("ubicacion") || contentLower.contains("location"))
                                        results.get(ct).add(new LinkedHashMap<>() {{
                                            put("archivo", filename);
                                            put("ruta", file.toAbsolutePath().toString());
                                            put("contexto", extractContext(content, searchTerm, 100));
                                        }});
                                    break;
                                case "area":
                                    if (contentLower.contains("area") || contentLower.contains("zone") || contentLower.contains("region") || contentLower.contains("zona"))
                                        results.get(ct).add(new LinkedHashMap<>() {{
                                            put("archivo", filename);
                                            put("ruta", file.toAbsolutePath().toString());
                                            put("contexto", extractContext(content, searchTerm, 100));
                                        }});
                                    break;
                            }
                        }
                    }
                } catch (Exception e) {
                    // Skip files that can't be read
                }
            }
        } catch (IOException e) {
            System.err.println("Error al recorrer directorio: " + e.getMessage());
        }

        // Filtrar tipos vacíos
        Map<String, List<Map<String, Object>>> filtered = new LinkedHashMap<>();
        for (var entry : results.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        return filtered;
    }

    static Map<String, List<Map<String, Object>>> SearchReferencePersons(
            String directory, String company) {

        Map<String, List<Map<String, Object>>> results = new LinkedHashMap<>();
        results.put("directores", new ArrayList<>());
        results.put("gerentes", new ArrayList<>());
        results.put("contacto_prensa", new ArrayList<>());
        results.put("tecnicos", new ArrayList<>());

        if (!Files.isDirectory(Paths.get(directory))) {
            return results;
        }

        try {
            List<Path> files = Files.walk(Paths.get(directory))
                    .filter(Files::isRegularFile)
                    .filter(f -> {
                        String name = f.getFileName().toString();
                        List<String> extensions = Arrays.asList(".json", ".csv", ".txt", ".xml");
                        return extensions.stream().anyMatch(ext -> name.endsWith(ext));
                    })
                    .collect(Collectors.toList());

            for (Path file : files) {
                try {
                    String filename = file.getFileName().toString();
                    if (filename.startsWith(".")) continue;

                    String content = new String(Files.readAllBytes(file), "UTF-8");
                    String contentLower = content.toLowerCase();

                    // Buscar directores/gerentes
                    boolean hasDirector = contentLower.contains("director") || contentLower.contains("consejo");
                    boolean hasGerente = contentLower.contains("gerente") || contentLower.contains("manager");

                    if (hasDirector) {
                        if (hasGerente) {
                            Map<String, Object> entry = new LinkedHashMap<>();
                            entry.put("archivo", filename);
                            entry.put("ruta", file.toAbsolutePath().toString());
                            entry.put("empresa", extractCompany(content, company));
                            entry.put("contexto", extractContext(content, "gerente", 100));
                            results.get("gerentes").add(entry);
                        } else {
                            Map<String, Object> entry = new LinkedHashMap<>();
                            entry.put("archivo", filename);
                            entry.put("ruta", file.toAbsolutePath().toString());
                            entry.put("empresa", extractCompany(content, company));
                            entry.put("contexto", extractContext(content, "director", 100));
                            results.get("directores").add(entry);
                        }
                    }

                    // Buscar contacto de prensa
                    if (contentLower.contains("prensa") || contentLower.contains("comunicado")) {
                        Map<String, Object> entry = new LinkedHashMap<>();
                        entry.put("archivo", filename);
                        entry.put("ruta", file.toAbsolutePath().toString());
                        entry.put("empresa", extractCompany(content, company));
                        entry.put("contexto", extractContext(content, "prensa", 100));
                        results.get("contacto_prensa").add(entry);
                    }

                    // Buscar técnicos
                    boolean hasTecnico = contentLower.contains("técnico") || contentLower.contains("technical")
                            || contentLower.contains("ingeniero") || contentLower.contains("IT");

                    if (hasTecnico) {
                        Map<String, Object> entry = new LinkedHashMap<>();
                        entry.put("archivo", filename);
                        entry.put("ruta", file.toAbsolutePath().toString());
                        entry.put("empresa", extractCompany(content, company));
                        entry.put("contexto", extractContext(content, "técnico", 100));
                        results.get("tecnicos").add(entry);
                    }
                } catch (Exception e) {
                    // Skip files that can't be read
                }
            }
        } catch (IOException e) {
            System.err.println("Error al recorrer directorio: " + e.getMessage());
        }

        // Filtrar listas vacías
        Map<String, List<Map<String, Object>>> filtered = new LinkedHashMap<>();
        for (var entry : results.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        return filtered;
    }

    static String extractCompany(String content, String specifiedCompany) {
        if (specifiedCompany != null && !specifiedCompany.isEmpty()) {
            return specifiedCompany;
        }

        String[] lines = content.split("\n");
        for (String line : lines) {
            String trimmed = line.trim().toLowerCase();
            if (trimmed.startsWith("empresa:") || trimmed.startsWith("compañía:") ||
                    trimmed.startsWith("company:") || trimmed.startsWith("s.l.") ||
                    trimmed.startsWith("s.a.")) {
                for (String prefix : new String[] { "empresa:", "compañía:", "company:", "s.l.", "s.a." }) {
                    trimmed = trimmed.replace(prefix, "").trim();
                }
                return toTitleCase(trimmed);
            }
        }
        return "Empresa no identificada";
    }

    static boolean hasNames(String content, String searchTerm) {
        String[] words = content.split("[ \\n\\r\\.\\,\\;\\:\\-]");
        return Arrays.stream(words)
                .anyMatch(w -> w.equalsIgnoreCase(searchTerm));
    }

    static boolean hasPhoneNumber(String content) {
        long digitCount = content.chars()
                .filter(Character::isDigit)
                .count();
        return digitCount > 5;
    }

    static boolean hasEmail(String content) {
        return content.contains("@");
    }

    static boolean hasExecutiveTitle(String content) {
        String lower = content.toLowerCase();
        return Arrays.asList("director", "gerente", "presidente", "manager")
                .stream().anyMatch(lower::contains);
    }

    static String extractContext(String content, String term, int size) {
        String termLower = term.toLowerCase();
        String contentLower = content.toLowerCase();
        int idx = contentLower.indexOf(termLower);

        if (idx == -1) return "";

        int start = Math.max(0, idx - size / 2);
        int end = Math.min(content.length(), idx + size / 2);

        // Ajustar para no cortar en medio de palabra
        if (start > 0) {
            while (start > 0 && " .,;:-".charAt(start - 1) != ' ') start--;
        }
        if (end < content.length()) {
            while (end < content.length() && " .,;:-".charAt(end) != ' ') end++;
        }

        return content.substring(start, end);
    }

    static String toTitleCase(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    static String toJson(Object obj) {
        try {
            return new java.io.StringWriter().toString(); // Fallback simple
        } catch (Exception e) {
            // Serialización JSON simple sin Jackson
            return serializeSimple(obj);
        }
    }

    static String serializeSimple(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String) return "\"" + escapeJson((String) obj) + "\"";
        if (obj instanceof Number) return obj.toString();
        if (obj instanceof Boolean) return obj.toString();
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append("\"").append(escapeJson(entry.getKey().toString())).append("\": ")
                        .append(serializeSimple(entry.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj instanceof Collection) {
            Collection<?> coll = (Collection<?>) obj;
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            boolean first = true;
            for (Object item : coll) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(serializeSimple(item));
            }
            sb.append("]");
            return sb.toString();
        }
        return "\"" + escapeJson(obj.toString()) + "\"";
    }

    static String escapeJson(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}