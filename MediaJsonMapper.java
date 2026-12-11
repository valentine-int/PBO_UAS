import java.util.Map;

/**
 * Kontrak kecil: hanya urusan konversi media <-> JSON.
 * Repository cukup bergantung pada interface ini (tidak perlu tahu soal GUI/audio).
 */
public interface MediaJsonMapper {
    /** Membuat objek media dari atribut umum + atribut khusus di JSON. */
    Media_Digital dariJson(DataDasar dasar, Map<String, String> data);

    /**
     * Atribut KHUSUS jenis ini untuk ditulis ke JSON (urutan dipertahankan).
     * Nilai Number ditulis tanpa tanda kutip, selain itu ditulis sebagai string.
     */
    Map<String, Object> keAtributJson(Media_Digital media);
}
