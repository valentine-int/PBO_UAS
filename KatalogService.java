import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SRP: hanya mengelola KATALOG media di memori (daftar, HashMap per judul & per jenis, cari,
 * tambah, hapus). Penyimpanan didelegasikan ke MediaRepository; transaksi ke TransaksiService;
 * putar/unduh ke AksiMediaService.
 * Menerapkan Encapsulation, Collection (ArrayList & HashMap), dan Polymorphism.
 */
public class KatalogService {
    private final MediaRepository repository;
    private ArrayList<Media_Digital> daftar;
    private final Map<String, Media_Digital> katalog;
    private final Map<String, ArrayList<Media_Digital>> katalogPerJenis;

    public KatalogService(MediaRepository repository) {
        this.repository = repository;
        this.katalog = new HashMap<>();
        this.katalogPerJenis = new HashMap<>();
        muatData();
    }

    /** Kompatibilitas: membuat service dengan penyimpanan file JSON. */
    public KatalogService(String fileJson) {
        this(new MediaJsonRepository(fileJson));
    }

    public void muatData() {
        if (repository.sudahAda()) {
            this.daftar = new ArrayList<>(repository.muatSemua());
        } else {
            this.daftar = DataAwalMedia.buat();
            repository.simpanSemua(daftar);
        }
        sinkronkanMap();
    }

    private void sinkronkanMap() {
        katalog.clear();
        katalogPerJenis.clear();
        for (Media_Digital media : daftar) {
            katalog.put(media.getJudul(), media);
            katalogPerJenis.computeIfAbsent(media.getJenis(), k -> new ArrayList<>()).add(media);
        }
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

    /** Pencarian exact berdasarkan judul lewat HashMap (O(1)); null jika tidak ada. */
    public Media_Digital cariBerdasarkanJudul(String judul) {
        return katalog.get(judul);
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
                || exact.getJenis().equalsIgnoreCase(filterJenis))) {
            return Collections.singletonList(exact);
        }

        String lower = query.toLowerCase();
        ArrayList<Media_Digital> hasil = new ArrayList<>();
        for (Media_Digital m : sumber) {
            if (m.getJudul().toLowerCase().contains(lower)
                    || m.getPembuat().toLowerCase().contains(lower)
                    || m.getJenis().toLowerCase().contains(lower)) {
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
        repository.simpanSemua(daftar);
    }

    public boolean hapusMedia(Media_Digital media) {
        boolean terhapus = daftar.remove(media);
        if (terhapus) {
            sinkronkanMap();
            repository.simpanSemua(daftar);
        }
        return terhapus;
    }

    public int getJumlahPerJenis(String jenis) {
        return getDaftarPerJenis(jenis).size();
    }
}
