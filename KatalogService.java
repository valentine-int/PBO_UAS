import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class untuk mengelola katalog Media_Digital dan riwayat Transaksi.
 * Menerapkan Encapsulation, Collection (ArrayList & HashMap), Polymorphism,
 * Interface checking (Dapat_Diputar, Dapat_Diunduh), serta Exception Handling.
 */
public class KatalogService {
    private final String fileJson;
    private ArrayList<Media_Digital> daftar;
    private final Map<String, Media_Digital> katalog;
    private final Map<String, ArrayList<Media_Digital>> katalogPerJenis;
    private final ArrayList<Transaksi> riwayat;

    public KatalogService(String fileJson) {
        this.fileJson = fileJson;
        this.katalog = new HashMap<>();
        this.katalogPerJenis = new HashMap<>();
        this.riwayat = new ArrayList<>();
        muatData();
    }

    public void muatData() {
        if (Files.exists(Paths.get(fileJson))) {
            this.daftar = Main.muatDariJson(fileJson);
        } else {
            this.daftar = buatDataAwal();
            Main.simpanKeJson(daftar, fileJson);
        }
        sinkronkanMap();
    }

    private ArrayList<Media_Digital> buatDataAwal() {
        ArrayList<Media_Digital> awal = new ArrayList<>();
        awal.add(new Film("Laskar Pelangi", "Riri Riza", 1800.5f, "MP4",
                LocalDate.of(2026, 3, 10), 35000f, 125, "1080p", "16:9", "Drama", 2008, 4.6f));
        awal.add(new Musik("Hati-Hati di Jalan", "Tulus", 8.2f, "MP3",
                LocalDate.of(2026, 4, 2), 12000f, 4, 320, "Stereo", "Tulus", "Pop", 2022));
        awal.add(new Animasi("Petualangan Nusantara", "Studio Garuda", 9000f, "MKV",
                LocalDate.of(2026, 2, 15), 5000f, 24, "1080p", "16:9", "Studio Garuda", "Aksi", 20));
        awal.add(new Podcast("Ngobrol Santai", "Budi Santoso", 45.5f, "MP3",
                LocalDate.of(2026, 1, 20), 10000f, 60, 128, "Stereo", "Budi Santoso", "Hiburan", 15));
        return awal;
    }

    private void sinkronkanMap() {
        Main.updateKatalog(daftar, katalog);
        Main.updateKatalogPerJenis(daftar, katalogPerJenis);
    }

    public List<Media_Digital> getDaftar() {
        return Collections.unmodifiableList(daftar);
    }

    public List<Media_Digital> getDaftarPerJenis(String jenis) {
        if (jenis == null || jenis.equalsIgnoreCase("Semua")) {
            return getDaftar();
        }
        ArrayList<Media_Digital> hasil = katalogPerJenis.get(jenis);
        return hasil == null ? Collections.emptyList() : Collections.unmodifiableList(hasil);
    }

    /**
     * Pencarian media: cek exact match di HashMap terlebih dahulu (O(1)),
     * lalu fallback ke pencarian parsial (contains) agar interaktif di GUI.
     */
    public List<Media_Digital> cariMedia(String kataKunci, String filterJenis) {
        List<Media_Digital> sumber = getDaftarPerJenis(filterJenis);
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return sumber;
        }
        String query = kataKunci.trim();
        Media_Digital exact = katalog.get(query);
        if (exact != null && (filterJenis.equalsIgnoreCase("Semua")
                || exact.getClass().getSimpleName().equalsIgnoreCase(filterJenis))) {
            return Collections.singletonList(exact);
        }

        String lower = query.toLowerCase();
        ArrayList<Media_Digital> hasil = new ArrayList<>();
        for (Media_Digital m : sumber) {
            if (m.getJudul().toLowerCase().contains(lower)
                    || m.getPembuat().toLowerCase().contains(lower)
                    || m.getClass().getSimpleName().toLowerCase().contains(lower)) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    // Polymorphism: menerima objek subclass Media_Digital apa saja
    public void tambahMedia(Media_Digital media) {
        if (media == null) {
            throw new IllegalArgumentException("Objek media tidak boleh null.");
        }
        daftar.add(media);
        sinkronkanMap();
        Main.simpanKeJson(daftar, fileJson);
    }

    public boolean hapusMedia(Media_Digital media) {
        boolean terhapus = daftar.remove(media);
        if (terhapus) {
            sinkronkanMap();
            Main.simpanKeJson(daftar, fileJson);
        }
        return terhapus;
    }

    // Polymorphism & Interface Dapat_Diputar (memulai pemutaran tanpa langsung berhenti)
    public String mulaiPutar(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(pemutar::putar);
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Polymorphism & Interface Dapat_Diputar (menghentikan pemutaran)
    public String hentikanPutar(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(pemutar::berhenti);
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Ambil durasi media dalam detik dari subclass Video atau Audio
    public int getDurasiDetik(Media_Digital media) {
        if (media instanceof Video) {
            return Math.max(60, ((Video) media).getDurasi() * 60);
        } else if (media instanceof Audio) {
            return Math.max(60, ((Audio) media).getDurasi() * 60);
        }
        return 180;
    }

    // Polymorphism & Interface Dapat_Diputar (versi ringkas putar + berhenti)
    public String putarMedia(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(() -> {
                pemutar.putar();
                pemutar.berhenti();
            });
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Polymorphism & Interface Dapat_Diunduh
    public String unduhMedia(Media_Digital media) {
        if (media instanceof Dapat_Diunduh) {
            Dapat_Diunduh pengunduh = (Dapat_Diunduh) media;
            return tangkapOutput(pengunduh::unduh);
        }
        return "\"" + media.getJudul() + "\" hanya bisa di-streaming (tidak mengimplementasikan Dapat_Diunduh).";
    }

    // Constructor Overloading pada class Transaksi
    public Transaksi beliMedia(Media_Digital media, String metodePembayaran) {
        String id = "TRX-" + String.format("%03d", Transaksi.getJumlahTransaksi() + 1);
        Transaksi transaksi;
        if (metodePembayaran == null || metodePembayaran.trim().isEmpty()) {
            transaksi = new Transaksi(id, LocalDate.now(), media); // default Tunai
        } else {
            transaksi = new Transaksi(id, LocalDate.now(), media, metodePembayaran.trim());
        }
        riwayat.add(transaksi);
        return transaksi;
    }

    public List<Transaksi> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }

    public double getTotalPendapatan() {
        double total = 0;
        for (Transaksi t : riwayat) {
            total += t.getTotal();
        }
        return total;
    }

    public int getJumlahPerJenis(String jenis) {
        return getDaftarPerJenis(jenis).size();
    }

    // Helper untuk menangkap output System.out.println dari method OOP existing agar tampil di GUI
    private String tangkapOutput(Runnable aksi) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buffer)) {
            System.setOut(ps);
            aksi.run();
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString().trim();
    }
}
