import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pusat pendaftaran jenis media (OCP).
 *
 * Menambah jenis media baru (mis. "Ebook"):
 *   1. buat class model  : Ebook extends Media_Digital ...
 *   2. buat class jenis  : EbookType extends JenisMediaBase<Ebook> ...
 *   3. daftarkan 1 baris : daftarkan(new EbookType()) di blok static di bawah.
 * Repository JSON, kartu media, artwork pemutar, tema audio, filter kategori, dan form
 * "Tambah Media" otomatis ikut mengenali jenis baru tersebut tanpa mengubah kode lama.
 */
public final class MediaTypeRegistry {
    private static final Map<String, JenisMedia> JENIS = new LinkedHashMap<>();

    // Perilaku bawaan untuk jenis yang belum terdaftar (null-object, tanpa if/instanceof di pemanggil)
    private static final MediaTampilan TAMPILAN_DEFAULT = new MediaTampilan() {
        @Override
        public String detailKartu(Media_Digital media) {
            return "Tanggal upload: " + media.getDateUpload();
        }

        @Override
        public TemaArtwork temaArtwork(Media_Digital media) {
            return TemaArtwork.DEFAULT;
        }
    };
    private static final MediaTemaAudio AUDIO_DEFAULT = () -> MusikType.CHORDS;
    private static final MediaJsonMapper JSON_KOSONG = new MediaJsonMapper() {
        @Override
        public Media_Digital dariJson(DataDasar dasar, Map<String, String> data) {
            return null;
        }

        @Override
        public Map<String, Object> keAtributJson(Media_Digital media) {
            return Collections.emptyMap();
        }
    };

    static {
        daftarkan(new FilmType());
        daftarkan(new MusikType());
        daftarkan(new AnimasiType());
        daftarkan(new PodcastType());
    }

    private MediaTypeRegistry() {
    }

    public static void daftarkan(JenisMedia jenis) {
        JENIS.put(jenis.getJenis(), jenis);
    }

    /** Nama semua jenis terdaftar sesuai urutan pendaftaran. */
    public static List<String> getNamaJenis() {
        return new ArrayList<>(JENIS.keySet());
    }

    public static boolean terdaftar(String jenis) {
        return JENIS.containsKey(jenis);
    }

    public static MediaJsonMapper jsonMapperUntuk(String jenis) {
        JenisMedia j = JENIS.get(jenis);
        return j != null ? j : JSON_KOSONG;
    }

    public static MediaJsonMapper jsonMapperUntuk(Media_Digital media) {
        return jsonMapperUntuk(media.getJenis());
    }

    public static MediaTampilan tampilanUntuk(Media_Digital media) {
        JenisMedia j = JENIS.get(media.getJenis());
        return j != null ? j : TAMPILAN_DEFAULT;
    }

    public static MediaTemaAudio temaAudioUntuk(Media_Digital media) {
        JenisMedia j = JENIS.get(media.getJenis());
        return j != null ? j : AUDIO_DEFAULT;
    }

    /** Pabrik form untuk jenis tertentu; null jika jenis tidak terdaftar. */
    public static MediaFormFactory formFactoryUntuk(String jenis) {
        return JENIS.get(jenis);
    }
}
