/**
 * Kontrak kecil: hanya urusan form "Tambah Media" per jenis media.
 * Form menyediakan 3 kolom atribut khusus (label + nilai awal berbeda per jenis).
 */
public interface MediaFormFactory {
    String getFormatDefault();

    /** Tepat 3 label untuk kolom atribut khusus. */
    String[] getLabelAtribut();

    /** Tepat 3 nilai awal untuk kolom atribut khusus. */
    String[] getNilaiDefaultAtribut();

    /**
     * Membuat media dari input form. Boleh melempar NumberFormatException /
     * IllegalArgumentException; dialog yang menanganinya.
     */
    Media_Digital buatDariForm(DataDasar dasar, int durasi, String atribut1, String atribut2, String atribut3);

    /** Validasi teks wajib isi (dipakai oleh implementasi). */
    default String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return nilai.trim();
    }
}
