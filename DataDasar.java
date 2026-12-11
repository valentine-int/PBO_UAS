import java.time.LocalDate;
import java.util.Map;

/**
 * Atribut umum yang dimiliki SEMUA Media_Digital (judul, pembuat, ukuran, format, tanggal, harga).
 * Dipakai oleh JenisMedia agar tiap jenis hanya mengurus atribut khususnya sendiri.
 */
public class DataDasar {
    private final String judul;
    private final String pembuat;
    private final float size;
    private final String format;
    private final LocalDate dateUpload;
    private final float harga;

    public DataDasar(String judul, String pembuat, float size, String format,
                     LocalDate dateUpload, float harga) {
        this.judul = judul;
        this.pembuat = pembuat;
        this.size = size;
        this.format = format;
        this.dateUpload = dateUpload;
        this.harga = harga;
    }

    /** Membaca atribut umum dari hasil parsing JSON. */
    public static DataDasar dariJson(Map<String, String> data) {
        return new DataDasar(
                data.get("judul"),
                data.get("pembuat"),
                Float.parseFloat(data.get("size")),
                data.get("format"),
                LocalDate.parse(data.get("dateUpload")),
                Float.parseFloat(data.get("harga")));
    }

    public String getJudul() { return judul; }
    public String getPembuat() { return pembuat; }
    public float getSize() { return size; }
    public String getFormat() { return format; }
    public LocalDate getDateUpload() { return dateUpload; }
    public float getHarga() { return harga; }
}
