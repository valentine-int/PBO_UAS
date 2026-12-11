import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SRP: satu-satunya class yang tahu cara menyimpan/membaca media ke file JSON.
 * Atribut khusus tiap jenis diserahkan ke MediaJsonMapper (lewat MediaTypeRegistry),
 * sehingga class ini tidak perlu diubah ketika ada jenis media baru (OCP).
 */
public class MediaJsonRepository implements MediaRepository {
    private final String namaFile;

    public MediaJsonRepository(String namaFile) {
        this.namaFile = namaFile;
    }

    @Override
    public boolean sudahAda() {
        return Files.exists(Paths.get(namaFile));
    }

    // Membaca daftar media dari file JSON
    @Override
    public List<Media_Digital> muatSemua() {
        ArrayList<Media_Digital> daftar = new ArrayList<>();
        try {
            Path path = Paths.get(namaFile);
            String isi = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            ArrayList<Map<String, String>> objekList = parseJsonArray(isi);

            for (Map<String, String> data : objekList) {
                try {
                    Media_Digital media = jsonKeMedia(data);
                    if (media != null) {
                        daftar.add(media);
                    }
                } catch (Exception e) {
                    System.out.println("Melewati data JSON tidak valid: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file JSON: " + e.getMessage());
        }
        return daftar;
    }

    // Menyimpan seluruh daftar media ke file JSON
    @Override
    public void simpanSemua(List<Media_Digital> daftar) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < daftar.size(); i++) {
            sb.append(mediaKeJson(daftar.get(i)));
            if (i < daftar.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]\n");

        try {
            Path path = Paths.get(namaFile);
            Files.write(path, sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data ke JSON: " + e.getMessage());
        }
    }

    // Mengubah 1 objek Media_Digital menjadi teks objek JSON
    private String mediaKeJson(Media_Digital m) {
        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"tipe\": \"").append(escapeJson(m.getJenis())).append("\",\n");
        sb.append("    \"judul\": \"").append(escapeJson(m.getJudul())).append("\",\n");
        sb.append("    \"pembuat\": \"").append(escapeJson(m.getPembuat())).append("\",\n");
        sb.append("    \"size\": ").append(m.getSize()).append(",\n");
        sb.append("    \"format\": \"").append(escapeJson(m.getFormat())).append("\",\n");
        sb.append("    \"dateUpload\": \"").append(m.getDateUpload().toString()).append("\",\n");
        sb.append("    \"harga\": ").append(m.getHarga());

        // Atribut khusus diserahkan ke mapper milik jenis media tersebut (tanpa instanceof)
        for (Map.Entry<String, Object> e : MediaTypeRegistry.jsonMapperUntuk(m).keAtributJson(m).entrySet()) {
            sb.append(",\n    \"").append(e.getKey()).append("\": ");
            if (e.getValue() instanceof Number) {
                sb.append(e.getValue());
            } else {
                sb.append("\"").append(escapeJson(String.valueOf(e.getValue()))).append("\"");
            }
        }
        sb.append("\n  }");
        return sb.toString();
    }

    // Mengubah 1 Map hasil parsing JSON menjadi objek subclass Media_Digital
    private Media_Digital jsonKeMedia(Map<String, String> data) {
        String tipe = data.get("tipe");
        if (!MediaTypeRegistry.terdaftar(tipe)) {
            return null; // jenis tidak dikenal: dilewati
        }
        DataDasar dasar = DataDasar.dariJson(data);
        return MediaTypeRegistry.jsonMapperUntuk(tipe).dariJson(dasar, data);
    }

    // Parser sederhana untuk JSON array berisi objek-objek flat
    private ArrayList<Map<String, String>> parseJsonArray(String json) {
        ArrayList<Map<String, String>> hasil = new ArrayList<>();
        int i = 0;
        int n = json.length();

        while (i < n) {
            while (i < n && json.charAt(i) != '{') {
                i++;
            }
            if (i >= n) {
                break;
            }
            i++; // lewati '{'

            Map<String, String> obj = new HashMap<>();
            while (i < n) {
                while (i < n && (Character.isWhitespace(json.charAt(i)) || json.charAt(i) == ',')) {
                    i++;
                }
                if (i >= n || json.charAt(i) == '}') {
                    i++; // lewati '}'
                    break;
                }

                if (json.charAt(i) != '"') {
                    i++;
                    continue;
                }
                int[] pos = new int[] { i };
                String key = bacaJsonString(json, pos);
                i = pos[0];

                while (i < n && (Character.isWhitespace(json.charAt(i)) || json.charAt(i) == ':')) {
                    i++;
                }

                String value;
                if (i < n && json.charAt(i) == '"') {
                    pos[0] = i;
                    value = bacaJsonString(json, pos);
                    i = pos[0];
                } else {
                    int start = i;
                    while (i < n && json.charAt(i) != ',' && json.charAt(i) != '}'
                            && !Character.isWhitespace(json.charAt(i))) {
                        i++;
                    }
                    value = json.substring(start, i);
                }
                obj.put(key, value);
            }

            if (!obj.isEmpty()) {
                hasil.add(obj);
            }
        }
        return hasil;
    }

    // Membaca string JSON berpetik beserta karakter escape (\n, \", \\, dll.)
    private String bacaJsonString(String json, int[] pos) {
        StringBuilder sb = new StringBuilder();
        int i = pos[0] + 1; // lewati '"' pembuka
        int n = json.length();
        while (i < n) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < n) {
                char next = json.charAt(i + 1);
                if (next == '"') {
                    sb.append('"');
                } else if (next == '\\') {
                    sb.append('\\');
                } else if (next == 'n') {
                    sb.append('\n');
                } else if (next == 'r') {
                    sb.append('\r');
                } else if (next == 't') {
                    sb.append('\t');
                } else {
                    sb.append(next);
                }
                i += 2;
            } else if (c == '"') {
                i++; // lewati '"' penutup
                break;
            } else {
                sb.append(c);
                i++;
            }
        }
        pos[0] = i;
        return sb.toString();
    }

    // Mengamankan karakter khusus agar teks valid di dalam JSON
    private String escapeJson(String teks) {
        if (teks == null) {
            return "";
        }
        return teks.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
