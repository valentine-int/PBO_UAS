import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

/** Semua hal yang khusus untuk jenis Film berada di sini (JSON, kartu, artwork, audio, form). */
public class FilmType extends JenisMediaBase<Film> {
    public static final double[][] CHORDS = {
            { 146.83, 220.00, 293.66, 349.23 }, // Dm
            { 174.61, 220.00, 261.63, 349.23 }, // F
            { 130.81, 196.00, 261.63, 329.63 }, // C
            { 196.00, 246.94, 293.66, 392.00 }  // G
    };

    public FilmType() {
        super("Film", Film.class);
    }

    @Override
    protected Film bacaJson(DataDasar d, Map<String, String> data) {
        return new Film(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                Integer.parseInt(data.get("durasi")),
                data.get("resolusi"),
                data.get("aspekRasio"),
                data.get("genre"),
                Integer.parseInt(data.get("tahunRilis")),
                Float.parseFloat(data.get("rating")));
    }

    @Override
    protected Map<String, Object> tulisJson(Film f) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("durasi", f.getDurasi());
        m.put("resolusi", f.getResolusi());
        m.put("aspekRasio", f.getAspekRasio());
        m.put("genre", f.getGenre());
        m.put("tahunRilis", f.getTahunRilis());
        m.put("rating", f.getRating());
        return m;
    }

    @Override
    protected String buatDetailKartu(Film f) {
        return "Genre: " + f.getGenre() + " | " + f.getDurasi() + " mnt | " + f.getResolusi()
                + " | Rating: " + f.getRating() + (f.getRating() >= 4.5f ? " (+20%)" : "");
    }

    @Override
    protected TemaArtwork buatTemaArtwork(Film f) {
        return new TemaArtwork(new Color(64, 78, 38), new Color(24, 28, 22),
                "FILM  •  " + f.getResolusi(),
                f.getGenre() + " • Rating " + f.getRating());
    }

    @Override
    public double[][] getChordAudio() {
        return CHORDS;
    }

    @Override
    public String getFormatDefault() { return "MP4"; }

    @Override
    public String[] getLabelAtribut() { return new String[] { "Resolusi:", "Genre:", "Rating (0-5):" }; }

    @Override
    public String[] getNilaiDefaultAtribut() { return new String[] { "1080p", "Drama", "4.6" }; }

    @Override
    public Media_Digital buatDariForm(DataDasar d, int durasi, String a1, String a2, String a3) {
        String resolusi = wajibIsi(a1, "Resolusi");
        String genre = wajibIsi(a2, "Genre");
        float rating = Float.parseFloat(a3.trim());
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating harus di antara 0.0 sampai 5.0.");
        }
        return new Film(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                durasi, resolusi, "16:9", genre, d.getDateUpload().getYear(), rating);
    }
}
