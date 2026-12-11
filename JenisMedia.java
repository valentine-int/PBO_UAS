/**
 * Gabungan semua "kemampuan" satu jenis media. Satu class per jenis (FilmType, MusikType, ...)
 * mengimplementasikan ini, lalu didaftarkan SEKALI di MediaTypeRegistry.
 * Konsumen (repository, GUI, audio) tidak memakai interface gabungan ini, melainkan
 * interface kecilnya masing-masing (ISP).
 */
public interface JenisMedia extends MediaJsonMapper, MediaTampilan, MediaTemaAudio, MediaFormFactory {
    /** Nama jenis, sama dengan Media_Digital.getJenis() (mis. "Film"). */
    String getJenis();
}
