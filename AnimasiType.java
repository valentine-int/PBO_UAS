import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

/** Semua hal yang khusus untuk jenis Animasi berada di sini. */
public class AnimasiType extends JenisMediaBase<Animasi> {
    public static final double[][] CHORDS = {
            { 293.66, 369.99, 440.00, 587.33 }, // D
            { 246.94, 293.66, 369.99, 493.88 }, // Bm
            { 196.00, 246.94, 293.66, 440.00 }, // Gadd9
            { 220.00, 277.18, 329.63, 440.00 }  // A
    };

    public AnimasiType() {
        super("Animasi", Animasi.class);
    }

    @Override
    protected Animasi bacaJson(DataDasar d, Map<String, String> data) {
        return new Animasi(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                Integer.parseInt(data.get("durasi")),
                data.get("resolusi"),
                data.get("aspekRasio"),
                data.get("studio"),
                data.get("genre"),
                Integer.parseInt(data.get("jumlahEpisode")));
    }

    @Override
    protected Map<String, Object> tulisJson(Animasi a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("durasi", a.getDurasi());
        m.put("resolusi", a.getResolusi());
        m.put("aspekRasio", a.getAspekRasio());
        m.put("studio", a.getStudio());
        m.put("genre", a.getGenre());
        m.put("jumlahEpisode", a.getJumlahEpisode());
        return m;
    }

    @Override
    protected String buatDetailKartu(Animasi a) {
        return "Studio: " + a.getStudio() + " | " + a.getJumlahEpisode() + " eps | " + a.getResolusi()
                + (a.getJumlahEpisode() > 10 ? " (Diskon 20%)" : "");
    }

    @Override
    protected TemaArtwork buatTemaArtwork(Animasi a) {
        return new TemaArtwork(new Color(76, 88, 34), new Color(28, 30, 20),
                "ANIMASI  •  " + a.getJumlahEpisode() + " EPS",
                a.getStudio() + " • " + a.getGenre());
    }

    @Override
    public double[][] getChordAudio() {
        return CHORDS;
    }

    @Override
    public String getFormatDefault() { return "MKV"; }

    @Override
    public String[] getLabelAtribut() { return new String[] { "Resolusi:", "Genre:", "Jumlah Episode:" }; }

    @Override
    public String[] getNilaiDefaultAtribut() { return new String[] { "1080p", "Aksi", "12" }; }

    @Override
    public Media_Digital buatDariForm(DataDasar d, int durasi, String a1, String a2, String a3) {
        String resolusi = wajibIsi(a1, "Resolusi");
        String genre = wajibIsi(a2, "Genre");
        int jumlahEps = Integer.parseInt(a3.trim());
        if (jumlahEps <= 0) {
            throw new IllegalArgumentException("Jumlah episode harus lebih dari 0.");
        }
        return new Animasi(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                durasi, resolusi, "16:9", d.getPembuat(), genre, jumlahEps);
    }
}
