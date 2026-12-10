import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class Main {

    static final String FILE_JSON = "media.json";

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Menggunakan ArrayList agar data bisa ditambah dan dihapus secara dinamis
        ArrayList<Media_Digital> daftar;

        // Muat data dari file JSON jika sudah ada; jika belum, buat data awal dan
        // simpan
        if (Files.exists(Paths.get(FILE_JSON))) {
            daftar = muatDariJson(FILE_JSON);
            System.out.println("Data dimuat dari " + FILE_JSON + " (" + daftar.size() + " media).");
        } else {
            daftar = new ArrayList<>();
            // Memasukkan data awal
            daftar.add(new Film("Laskar Pelangi", "Riri Riza", 1800.5f, "MP4",
                    LocalDate.of(2026, 3, 10), 35000f, 125, "1080p", "16:9", "Drama", 2008, 4.6f));
            daftar.add(new Musik("Hati-Hati di Jalan", "Tulus", 8.2f, "MP3",
                    LocalDate.of(2026, 4, 2), 12000f, 4, 320, "Stereo", "Tulus", "Pop", 2022));
            daftar.add(new Animasi("Petualangan Nusantara", "Studio Garuda", 9000f, "MKV",
                    LocalDate.of(2026, 2, 15), 5000f, 24, "1080p", "16:9", "Studio Garuda", "Aksi", 20));
            daftar.add(new Podcast("Ngobrol Santai", "Budi Santoso", 45.5f, "MP3",
                    LocalDate.of(2026, 1, 20), 10000f, 60, 128, "Stereo", "Budi Santoso", "Hiburan", 15));
            simpanKeJson(daftar, FILE_JSON);
            System.out.println("File " + FILE_JSON + " dibuat dengan data awal.");
        }

        ArrayList<Transaksi> riwayat = new ArrayList<>();
        Map<String, Media_Digital> katalog = new HashMap<>();
        Map<String, ArrayList<Media_Digital>> katalogPerJenis = new HashMap<>();

        // Sinkronisasi awal ke HashMap katalog dan katalogPerJenis
        updateKatalog(daftar, katalog);
        updateKatalogPerJenis(daftar, katalogPerJenis);

        int pilihan;
        do {
            System.out.println("\n===== TOKO MEDIA DIGITAL =====");
            System.out.println("1. Lihat daftar media");
            System.out.println("2. Putar media");
            System.out.println("3. Unduh media");
            System.out.println("4. Beli media");
            System.out.println("5. Lihat riwayat transaksi");
            System.out.println("6. Cari media");
            System.out.println("7. Tambah media baru");
            System.out.println("8. Hapus media");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            pilihan = bacaAngka(input);

            if (pilihan == 1) {
                System.out.println("\n--- Lihat Daftar Media ---");
                System.out.println("1. Semua  2. Film  3. Musik  4. Animasi  5. Podcast");
                int filter = bacaIntRentang(input, "Pilih tampilan (1-5): ", 1, 5);
                if (filter == 1) {
                    tampilDaftar(daftar);
                } else {
                    String[] daftarJenis = { "Film", "Musik", "Animasi", "Podcast" };
                    String jenisDipilih = daftarJenis[filter - 2];
                    tampilDaftarPerJenis(katalogPerJenis, jenisDipilih);
                }

            } else if (pilihan == 2) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    Media_Digital m = daftar.get(no);
                    if (m instanceof Dapat_Diputar) {
                        Dapat_Diputar p = (Dapat_Diputar) m;
                        p.putar();
                        p.berhenti();
                    } else {
                        System.out.println("Media ini tidak bisa diputar.");
                    }
                }

            } else if (pilihan == 3) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    Media_Digital m = daftar.get(no);
                    if (m instanceof Dapat_Diunduh) {
                        ((Dapat_Diunduh) m).unduh();
                    } else {
                        System.out.println("\"" + m.getJudul() + "\" hanya bisa di-streaming, tidak bisa diunduh.");
                    }
                }

            } else if (pilihan == 4) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    System.out.print("Metode pembayaran (kosongkan = Tunai): ");
                    String metode = input.nextLine().trim();
                    String id = "TRX-" + String.format("%03d", Transaksi.getJumlahTransaksi() + 1);

                    Transaksi t;
                    if (metode.isEmpty()) {
                        t = new Transaksi(id, LocalDate.now(), daftar.get(no));
                    } else {
                        t = new Transaksi(id, LocalDate.now(), daftar.get(no), metode);
                    }
                    riwayat.add(t);
                    System.out.println("\nTransaksi berhasil!");
                    t.tampilkanInfo();
                }

            } else if (pilihan == 5) {
                if (riwayat.isEmpty()) {
                    System.out.println("Belum ada transaksi.");
                } else {
                    double totalSemua = 0;
                    for (Transaksi t : riwayat) {
                        System.out.println();
                        t.tampilkanInfo();
                        totalSemua += t.getTotal();
                    }
                    System.out.println("\nJumlah transaksi : " + riwayat.size());
                    System.out.println("Total pendapatan : Rp" + String.format("%,.0f", totalSemua));
                }

            } else if (pilihan == 6) {
                System.out.print("Masukkan judul media: ");
                String judul = input.nextLine();

                Media_Digital hasil = katalog.get(judul);

                if (hasil != null) {
                    System.out.println("\nMedia ditemukan!");
                    hasil.tampilkanInfo();
                } else {
                    System.out.println("Media tidak ditemukan.");
                }

            } else if (pilihan == 7) {
                System.out.println("\n--- Tambah Media Baru ---");
                System.out.println("Pilih jenis media: 1. Film  2. Musik");
                int jenis = bacaIntRentang(input, "Pilihan (1/2): ", 1, 2);

                String judul = bacaTeks(input, "Judul: ");
                String kreator = bacaTeks(input, "Kreator: ");
                float ukuran = bacaFloat(input, "Ukuran File (MB): ", false);
                float harga = bacaFloat(input, "Harga (Rp): ", true);
                int durasi = bacaIntPositif(input, "Durasi (menit): ");

                if (jenis == 1) {
                    String format = bacaPilihanTeks(input, "Format (MP4/MOV): ", new String[] { "MP4", "MOV" }, true);
                    String resolusi = bacaPilihanTeks(input, "Resolusi (144p/360p/720p/1080p): ",
                            new String[] { "144p", "360p", "720p", "1080p" }, false);

                    Film filmBaru = new Film(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, resolusi,
                            "16:9", "Umum", 2026, 4.0f);
                    daftar.add(filmBaru);
                    System.out.println("Film baru berhasil ditambahkan!");

                } else if (jenis == 2) {
                    String format = bacaPilihanTeks(input, "Format (MP3/AAC): ", new String[] { "MP3", "AAC" }, true);
                    int bitrate = bacaIntPositif(input, "Bitrate (kbps): ");

                    Musik musikBaru = new Musik(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, bitrate,
                            "Stereo", kreator, "Pop", 2026);
                    daftar.add(musikBaru);
                    System.out.println("Musik baru berhasil ditambahkan!");
                }
                updateKatalog(daftar, katalog); // Perbarui Hash Map
                updateKatalogPerJenis(daftar, katalogPerJenis); // Perbarui HashMap per jenis
                simpanKeJson(daftar, FILE_JSON); // Simpan perubahan ke file JSON

            } else if (pilihan == 8) {
                // Logika Hapus Data
                if (daftar.isEmpty()) {
                    System.out.println("Daftar media kosong.");
                } else {
                    System.out.println("\n--- Hapus Media ---");
                    int no = pilihMedia(input, daftar);
                    if (no != -1) {
                        Media_Digital dihapus = daftar.remove(no);
                        updateKatalog(daftar, katalog); // Perbarui Hash Map
                        updateKatalogPerJenis(daftar, katalogPerJenis); // Perbarui HashMap per jenis
                        simpanKeJson(daftar, FILE_JSON); // Simpan perubahan ke file JSON
                        System.out.println("Media \"" + dihapus.getJudul() + "\" berhasil dihapus.");
                    }
                }

            } else if (pilihan != 0) {
                System.out.println("Menu tidak tersedia.");
            }

        } while (pilihan != 0);

        System.out.println("Terima kasih!");
        input.close();
    }

    // Method untuk memperbarui HashMap
    static void updateKatalog(ArrayList<Media_Digital> daftar, Map<String, Media_Digital> katalog) {
        katalog.clear();
        for (Media_Digital media : daftar) {
            katalog.put(media.getJudul(), media);
        }
    }

    // Method untuk mengelompokkan media ke HashMap berdasarkan jenis kelasnya
    static void updateKatalogPerJenis(ArrayList<Media_Digital> daftar,
            Map<String, ArrayList<Media_Digital>> katalogPerJenis) {
        katalogPerJenis.clear();
        for (Media_Digital media : daftar) {
            String jenis = media.getClass().getSimpleName();
            if (!katalogPerJenis.containsKey(jenis)) {
                katalogPerJenis.put(jenis, new ArrayList<>());
            }
            katalogPerJenis.get(jenis).add(media);
        }
    }

    // Membaca angka dari pengguna (ulang sampai benar-benar angka)
    static int bacaAngka(Scanner input) {
        while (!input.hasNextInt()) {
            System.out.print("Masukkan angka: ");
            input.next();
        }
        int angka = input.nextInt();
        input.nextLine();
        return angka;
    }

    // Membaca teks tidak kosong (ulang pertanyaan jika kosong)
    static String bacaTeks(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("Input tidak sesuai! Input tidak boleh kosong.");
        }
    }

    // Membaca teks sesuai pilihan yang valid (ulang pertanyaan jika tidak cocok)
    static String bacaPilihanTeks(Scanner input, String prompt, String[] pilihanValid, boolean uppercase) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            for (String opsi : pilihanValid) {
                if (teks.equalsIgnoreCase(opsi)) {
                    return uppercase ? opsi.toUpperCase() : opsi;
                }
            }
            System.out.println("Input tidak sesuai! Pilihan yang valid: " + String.join(", ", pilihanValid) + ".");
        }
    }

    // Membaca angka desimal/float (ulang pertanyaan jika format salah atau nilai
    // tidak valid)
    static float bacaFloat(Scanner input, String prompt, boolean bolehNol) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            try {
                float nilai = Float.parseFloat(teks);
                if (Float.isNaN(nilai) || Float.isInfinite(nilai)) {
                    System.out.println("Input tidak sesuai! Masukkan angka yang valid.");
                } else if (bolehNol ? nilai < 0 : nilai <= 0) {
                    System.out.println(bolehNol
                            ? "Input tidak sesuai! Nilai tidak boleh negatif."
                            : "Input tidak sesuai! Nilai harus lebih dari 0.");
                } else {
                    return nilai;
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak sesuai! Masukkan angka yang valid (contoh: 1500 atau 1500.5).");
            }
        }
    }

    // Membaca bilangan bulat positif (ulang pertanyaan jika bukan bilangan bulat >
    // 0)
    static int bacaIntPositif(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            try {
                int nilai = Integer.parseInt(teks);
                if (nilai > 0) {
                    return nilai;
                }
                System.out.println("Input tidak sesuai! Masukkan bilangan bulat lebih dari 0.");
            } catch (NumberFormatException e) {
                System.out.println("Input tidak sesuai! Masukkan bilangan bulat yang valid.");
            }
        }
    }

    // Membaca bilangan bulat dalam rentang tertentu (ulang pertanyaan jika di luar
    // rentang atau bukan angka)
    static int bacaIntRentang(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            try {
                int nilai = Integer.parseInt(teks);
                if (nilai >= min && nilai <= max) {
                    return nilai;
                }
                System.out.println("Input tidak sesuai! Masukkan angka antara " + min + " sampai " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Input tidak sesuai! Masukkan angka antara " + min + " sampai " + max + ".");
            }
        }
    }

    // Menampilkan daftar media beserta kemampuannya (disesuaikan untuk ArrayList)
    static void tampilDaftar(ArrayList<Media_Digital> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("\nDaftar media kosong.");
            return;
        }
        System.out.println("\n--- Daftar Media ---");
        for (int i = 0; i < daftar.size(); i++) {
            Media_Digital m = daftar.get(i);
            String fitur = "";
            if (m instanceof Dapat_Diputar)
                fitur += "[Putar] ";
            if (m instanceof Dapat_Diunduh)
                fitur += "[Unduh]";
            System.out.println((i + 1) + ". " + m.getJudul() + " " + fitur);
            m.tampilkanInfo();
            System.out.println();
        }
    }

    // Menampilkan daftar media berdasarkan jenis dari HashMap
    static void tampilDaftarPerJenis(Map<String, ArrayList<Media_Digital>> katalogPerJenis, String jenis) {
        ArrayList<Media_Digital> hasil = katalogPerJenis.get(jenis);
        if (hasil == null || hasil.isEmpty()) {
            System.out.println("\nBelum ada media untuk jenis " + jenis + ".");
            return;
        }
        System.out.println("\n--- Daftar Media (" + jenis + ") ---");
        for (int i = 0; i < hasil.size(); i++) {
            Media_Digital m = hasil.get(i);
            String fitur = "";
            if (m instanceof Dapat_Diputar)
                fitur += "[Putar] ";
            if (m instanceof Dapat_Diunduh)
                fitur += "[Unduh]";
            System.out.println((i + 1) + ". " + m.getJudul() + " " + fitur);
            m.tampilkanInfo();
            System.out.println();
        }
    }

    // Meminta pengguna memilih media, mengembalikan index (-1 jika tidak valid)
    static int pilihMedia(Scanner input, ArrayList<Media_Digital> daftar) {
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println((i + 1) + ". " + daftar.get(i).getJudul());
        }
        System.out.print("Pilih nomor media: ");
        int no = bacaAngka(input);
        if (no < 1 || no > daftar.size()) {
            System.out.println("Nomor media tidak valid.");
            return -1;
        }
        return no - 1;
    }

    // Menyimpan seluruh daftar media ke file JSON
    static void simpanKeJson(ArrayList<Media_Digital> daftar, String namaFile) {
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

    // Membaca daftar media dari file JSON
    static ArrayList<Media_Digital> muatDariJson(String namaFile) {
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

    // Mengubah 1 objek Media_Digital menjadi teks objek JSON
    static String mediaKeJson(Media_Digital m) {
        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"tipe\": \"").append(escapeJson(m.getClass().getSimpleName())).append("\",\n");
        sb.append("    \"judul\": \"").append(escapeJson(m.getJudul())).append("\",\n");
        sb.append("    \"pembuat\": \"").append(escapeJson(m.getPembuat())).append("\",\n");
        sb.append("    \"size\": ").append(m.getSize()).append(",\n");
        sb.append("    \"format\": \"").append(escapeJson(m.getFormat())).append("\",\n");
        sb.append("    \"dateUpload\": \"").append(m.getDateUpload().toString()).append("\",\n");
        sb.append("    \"harga\": ").append(m.getHarga());

        if (m instanceof Film) {
            Film f = (Film) m;
            sb.append(",\n");
            sb.append("    \"durasi\": ").append(f.getDurasi()).append(",\n");
            sb.append("    \"resolusi\": \"").append(escapeJson(f.getResolusi())).append("\",\n");
            sb.append("    \"aspekRasio\": \"").append(escapeJson(f.getAspekRasio())).append("\",\n");
            sb.append("    \"genre\": \"").append(escapeJson(f.getGenre())).append("\",\n");
            sb.append("    \"tahunRilis\": ").append(f.getTahunRilis()).append(",\n");
            sb.append("    \"rating\": ").append(f.getRating());
        } else if (m instanceof Musik) {
            Musik mu = (Musik) m;
            sb.append(",\n");
            sb.append("    \"durasi\": ").append(mu.getDurasi()).append(",\n");
            sb.append("    \"bitrate\": ").append(mu.getBitrate()).append(",\n");
            sb.append("    \"channel\": \"").append(escapeJson(mu.getChannel())).append("\",\n");
            sb.append("    \"artis\": \"").append(escapeJson(mu.getArtis())).append("\",\n");
            sb.append("    \"genre\": \"").append(escapeJson(mu.getGenre())).append("\",\n");
            sb.append("    \"tahunRilis\": ").append(mu.getTahunRilis());
        } else if (m instanceof Animasi) {
            Animasi a = (Animasi) m;
            sb.append(",\n");
            sb.append("    \"durasi\": ").append(a.getDurasi()).append(",\n");
            sb.append("    \"resolusi\": \"").append(escapeJson(a.getResolusi())).append("\",\n");
            sb.append("    \"aspekRasio\": \"").append(escapeJson(a.getAspekRasio())).append("\",\n");
            sb.append("    \"studio\": \"").append(escapeJson(a.getStudio())).append("\",\n");
            sb.append("    \"genre\": \"").append(escapeJson(a.getGenre())).append("\",\n");
            sb.append("    \"jumlahEpisode\": ").append(a.getJumlahEpisode());
        } else if (m instanceof Podcast) {
            Podcast p = (Podcast) m;
            sb.append(",\n");
            sb.append("    \"durasi\": ").append(p.getDurasi()).append(",\n");
            sb.append("    \"bitrate\": ").append(p.getBitrate()).append(",\n");
            sb.append("    \"channel\": \"").append(escapeJson(p.getChannel())).append("\",\n");
            sb.append("    \"host\": \"").append(escapeJson(p.getHost())).append("\",\n");
            sb.append("    \"topik\": \"").append(escapeJson(p.getTopik())).append("\",\n");
            sb.append("    \"episode\": ").append(p.getEpisode());
        }
        sb.append("\n  }");
        return sb.toString();
    }

    // Mengubah 1 Map hasil parsing JSON menjadi objek subclass Media_Digital
    static Media_Digital jsonKeMedia(Map<String, String> data) {
        String tipe = data.get("tipe");
        String judul = data.get("judul");
        String pembuat = data.get("pembuat");
        float size = Float.parseFloat(data.get("size"));
        String format = data.get("format");
        LocalDate dateUpload = LocalDate.parse(data.get("dateUpload"));
        float harga = Float.parseFloat(data.get("harga"));

        if ("Film".equals(tipe)) {
            return new Film(judul, pembuat, size, format, dateUpload, harga,
                    Integer.parseInt(data.get("durasi")),
                    data.get("resolusi"),
                    data.get("aspekRasio"),
                    data.get("genre"),
                    Integer.parseInt(data.get("tahunRilis")),
                    Float.parseFloat(data.get("rating")));
        } else if ("Musik".equals(tipe)) {
            return new Musik(judul, pembuat, size, format, dateUpload, harga,
                    Integer.parseInt(data.get("durasi")),
                    Integer.parseInt(data.get("bitrate")),
                    data.get("channel"),
                    data.get("artis"),
                    data.get("genre"),
                    Integer.parseInt(data.get("tahunRilis")));
        } else if ("Animasi".equals(tipe)) {
            return new Animasi(judul, pembuat, size, format, dateUpload, harga,
                    Integer.parseInt(data.get("durasi")),
                    data.get("resolusi"),
                    data.get("aspekRasio"),
                    data.get("studio"),
                    data.get("genre"),
                    Integer.parseInt(data.get("jumlahEpisode")));
        } else if ("Podcast".equals(tipe)) {
            return new Podcast(judul, pembuat, size, format, dateUpload, harga,
                    Integer.parseInt(data.get("durasi")),
                    Integer.parseInt(data.get("bitrate")),
                    data.get("channel"),
                    data.get("host"),
                    data.get("topik"),
                    Integer.parseInt(data.get("episode")));
        }
        return null;
    }

    // Parser sederhana untuk JSON array berisi objek-objek flat
    static ArrayList<Map<String, String>> parseJsonArray(String json) {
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
    static String bacaJsonString(String json, int[] pos) {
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
    static String escapeJson(String teks) {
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