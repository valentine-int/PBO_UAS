import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

/** Semua hal yang khusus untuk jenis Podcast berada di sini. */
public class PodcastType extends JenisMediaBase<Podcast> {
    public static final double[][] CHORDS = {
            { 196.00, 246.94, 293.66, 349.23 }, // G7 lembut
            { 164.81, 246.94, 293.66, 392.00 }, // Em7
            { 220.00, 261.63, 329.63, 392.00 }, // Am7
            { 146.83, 220.00, 261.63, 329.63 }  // D9
    };

    public PodcastType() {
        super("Podcast", Podcast.class);
    }

    @Override
    protected Podcast bacaJson(DataDasar d, Map<String, String> data) {
        return new Podcast(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                Integer.parseInt(data.get("durasi")),
                Integer.parseInt(data.get("bitrate")),
                data.get("channel"),
                data.get("host"),
                data.get("topik"),
                Integer.parseInt(data.get("episode")));
    }

    @Override
    protected Map<String, Object> tulisJson(Podcast p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("durasi", p.getDurasi());
        m.put("bitrate", p.getBitrate());
        m.put("channel", p.getChannel());
        m.put("host", p.getHost());
        m.put("topik", p.getTopik());
        m.put("episode", p.getEpisode());
        return m;
    }

    @Override
    protected String buatDetailKartu(Podcast p) {
        return "Host: " + p.getHost() + " | Topik: " + p.getTopik() + " | Eps " + p.getEpisode()
                + " (Diskon 20%)";
    }

    @Override
    protected TemaArtwork buatTemaArtwork(Podcast p) {
        return new TemaArtwork(new Color(56, 74, 62), new Color(22, 28, 26),
                "PODCAST  •  EPS " + p.getEpisode(),
                p.getHost() + " • " + p.getTopik());
    }

    @Override
    public double[][] getChordAudio() {
        return CHORDS;
    }

    @Override
    public String getFormatDefault() { return "MP3"; }

    @Override
    public String[] getLabelAtribut() { return new String[] { "Bitrate (kbps):", "Topik:", "Nomor Episode:" }; }

    @Override
    public String[] getNilaiDefaultAtribut() { return new String[] { "128", "Teknologi", "10" }; }

    @Override
    public Media_Digital buatDariForm(DataDasar d, int durasi, String a1, String a2, String a3) {
        int bitrate = Integer.parseInt(a1.trim());
        String topik = wajibIsi(a2, "Topik");
        int episode = Integer.parseInt(a3.trim());
        if (bitrate <= 0 || episode <= 0) {
            throw new IllegalArgumentException("Bitrate dan nomor episode harus lebih dari 0.");
        }
        return new Podcast(d.getJudul(), d.getPembuat(), d.getSize(), d.getFormat(), d.getDateUpload(), d.getHarga(),
                durasi, bitrate, "Stereo", d.getPembuat(), topik, episode);
    }
}
