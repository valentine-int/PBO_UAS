import java.util.Map;

/**
 * Kerangka dasar JenisMedia. Melakukan casting Media_Digital -> T sekali di sini,
 * sehingga class jenis konkret (FilmType, dst.) bekerja dengan tipe aslinya tanpa instanceof.
 */
public abstract class JenisMediaBase<T extends Media_Digital> implements JenisMedia {
    private final String jenis;
    private final Class<T> kelas;

    protected JenisMediaBase(String jenis, Class<T> kelas) {
        this.jenis = jenis;
        this.kelas = kelas;
    }

    @Override
    public final String getJenis() {
        return jenis;
    }

    @Override
    public final Media_Digital dariJson(DataDasar dasar, Map<String, String> data) {
        return bacaJson(dasar, data);
    }

    @Override
    public final Map<String, Object> keAtributJson(Media_Digital media) {
        return tulisJson(kelas.cast(media));
    }

    @Override
    public final String detailKartu(Media_Digital media) {
        return buatDetailKartu(kelas.cast(media));
    }

    @Override
    public final TemaArtwork temaArtwork(Media_Digital media) {
        return buatTemaArtwork(kelas.cast(media));
    }

    protected abstract T bacaJson(DataDasar dasar, Map<String, String> data);

    protected abstract Map<String, Object> tulisJson(T media);

    protected abstract String buatDetailKartu(T media);

    protected abstract TemaArtwork buatTemaArtwork(T media);
}
