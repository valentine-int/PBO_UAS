import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

/** Semua hal yang khusus untuk jenis Musik berada di sini. */
public class MusikType extends JenisMediaBase<Musik> {
    public static final double[][] CHORDS = {
            { 261.63, 329.63, 392.00, 493.88 }, // Cmaj7
            { 220.00, 261.63, 329.63, 392.00 }, // Am7
            { 174.61, 220.00, 261.63, 329.63 }, // Fmaj7
            { 196.00, 246.94, 293.66, 392.00 }  // G6
    };

    public MusikType() {
        super("Musik", Musik.class);
    }

    @Override
    protected Musik bacaJson(DataDasar d, Map<String, String> data) {
        return new Musik(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                Integer.parseInt(data.get("durasi")),
                Integer.parseInt(data.get("bitrate")),
                data.get("channel"),
                data.get("artis"),
                data.get("genre"),
                Integer.parseInt(data.get("tahunRilis")));
    }

    @Override
    protected Map<String, Object> tulisJson(Musik mu) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("durasi", mu.getDurasi());
        m.put("bitrate", mu.getBitrate());
        m.put("channel", mu.getChannel());
        m.put("artis", mu.getArtis());
        m.put("genre", mu.getGenre());
        m.put("tahunRilis", mu.getTahunRilis());
        return m;
    }

    @Override
    protected String buatDetailKartu(Musik mu) {
        return "Artis: " + mu.getArtis() + " | " + mu.getGenre() + " | " + mu.getBitrate()
                + " kbps | Royalti +10%";
    }

    @Override
    protected TemaArtwork buatTemaArtwork(Musik mu) {
        return new TemaArtwork(new Color(46, 86, 52), new Color(20, 32, 24),
                "MUSIK  •  " + mu.getBitrate() + " kbps",
                mu.getArtis() + " • " + mu.getGenre());
    }

    @Override
    public double[][] getChordAudio() {
        return CHORDS;
    }

    @Override
    public String getFormatDefault() { return "MP3"; }

    @Override
    public String[] getLabelAtribut() { return new String[] { "Bitrate (kbps):", "Genre:", "Tahun Rilis:" }; }

    @Override
    public String[] getNilaiDefaultAtribut() { return new String[] { "320", "Pop", "2026" }; }

    @Override
    public Media_Digital buatDariForm(DataDasar d, int durasi, String a1, String a2, String a3) {
        int bitrate = Integer.parseInt(a1.trim());
        String genre = wajibIsi(a2, "Genre");
        int tahun = Integer.parseInt(a3.trim());
        if (bitrate <= 0) {
            throw new IllegalArgumentException("Bitrate harus lebih dari 0.");
        }
        return new Musik(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                durasi, bitrate, "Stereo", d.getPembuat(), genre, tahun);
    }
}
