import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SRP: hanya mengurus transaksi pembelian dan riwayatnya.
 * (Dipisah dari KatalogService yang kini hanya mengurus katalog.)
 */
public class TransaksiService {
    private final ArrayList<Transaksi> riwayat = new ArrayList<>();

    // Constructor Overloading pada class Transaksi
    public Transaksi beliMedia(Media_Digital media, String metodePembayaran) {
        if (media == null) {
            throw new IllegalArgumentException("Media yang dibeli tidak boleh null.");
        }
        String id = "TRX-" + String.format("%03d", Transaksi.getJumlahTransaksi() + 1);
        Transaksi transaksi;
        if (metodePembayaran == null || metodePembayaran.trim().isEmpty()) {
            transaksi = new Transaksi(id, LocalDate.now(), media); // default Tunai
        } else {
            transaksi = new Transaksi(id, LocalDate.now(), media, metodePembayaran.trim());
        }
        riwayat.add(transaksi);
        return transaksi;
    }

    public List<Transaksi> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }

    public double getTotalPendapatan() {
        double total = 0;
        for (Transaksi t : riwayat) {
            total += t.getTotal();
        }
        return total;
    }
}
