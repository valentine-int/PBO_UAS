import java.util.List;

/** Kontrak penyimpanan katalog media. KatalogService hanya bergantung pada abstraksi ini. */
public interface MediaRepository {
    /** True jika sumber data (mis. file JSON) sudah ada. */
    boolean sudahAda();

    List<Media_Digital> muatSemua();

    void simpanSemua(List<Media_Digital> daftar);
}
