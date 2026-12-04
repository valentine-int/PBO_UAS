
import java.util.HashMap;
import java.util.Map;

// Class ini bertanggung jawab mengelola katalog media
public class KatalogMedia {

    private Map<String, Media_Digital> katalog;

    // Constructor
    public KatalogMedia() {
        katalog = new HashMap<>();
    }

    // Menambahkan media ke katalog
    public void tambahMedia(Media_Digital media) {
        if (media != null) {
            katalog.put(media.getJudul(), media);
        }
    }

    // Mencari media berdasarkan judul
    public Media_Digital cariMedia(String judul) {
        return katalog.get(judul);
    }

    // Menampilkan jumlah media
    public int getJumlahMedia() {
        return katalog.size();
    }
}
