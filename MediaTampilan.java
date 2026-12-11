/** Kontrak kecil: hanya urusan tampilan GUI per jenis media. */
public interface MediaTampilan {
    /** Teks detail khusus pada kartu media. */
    String detailKartu(Media_Digital media);

    /** Warna + teks artwork pada pemutar. */
    TemaArtwork temaArtwork(Media_Digital media);
}
