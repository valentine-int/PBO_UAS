import java.awt.Color;

/** Data tampilan artwork pemutar (warna gradien + teks) untuk satu media. */
public class TemaArtwork {
    /** Tema bawaan: dipakai saat belum ada media atau jenis media belum terdaftar. */
    public static final TemaArtwork DEFAULT = new TemaArtwork(
            new Color(86, 108, 48), new Color(28, 32, 24),
            "TOKO MEDIA DIGITAL", "Siap memutar media");

    private final Color warnaAwal;
    private final Color warnaAkhir;
    private final String label;
    private final String subInfo;

    public TemaArtwork(Color warnaAwal, Color warnaAkhir, String label, String subInfo) {
        this.warnaAwal = warnaAwal;
        this.warnaAkhir = warnaAkhir;
        this.label = label;
        this.subInfo = subInfo;
    }

    public Color getWarnaAwal() { return warnaAwal; }
    public Color getWarnaAkhir() { return warnaAkhir; }
    public String getLabel() { return label; }
    public String getSubInfo() { return subInfo; }
}
