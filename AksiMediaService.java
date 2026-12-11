import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * SRP: hanya mengurus aksi pada media (putar, berhenti, unduh) lewat interface
 * Dapat_Diputar dan Dapat_Diunduh (ISP). Tidak tahu apa pun soal katalog atau transaksi.
 */
public class AksiMediaService {

    // Polymorphism & Interface Dapat_Diputar (memulai pemutaran tanpa langsung berhenti)
    public String mulaiPutar(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(pemutar::putar);
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Polymorphism & Interface Dapat_Diputar (menghentikan pemutaran)
    public String hentikanPutar(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(pemutar::berhenti);
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Polymorphism & Interface Dapat_Diputar (versi ringkas putar + berhenti)
    public String putarMedia(Media_Digital media) {
        if (media instanceof Dapat_Diputar) {
            Dapat_Diputar pemutar = (Dapat_Diputar) media;
            return tangkapOutput(() -> {
                pemutar.putar();
                pemutar.berhenti();
            });
        }
        return "\"" + media.getJudul() + "\" tidak mengimplementasikan interface Dapat_Diputar.";
    }

    // Polymorphism & Interface Dapat_Diunduh
    public String unduhMedia(Media_Digital media) {
        if (media instanceof Dapat_Diunduh) {
            Dapat_Diunduh pengunduh = (Dapat_Diunduh) media;
            return tangkapOutput(pengunduh::unduh);
        }
        return "\"" + media.getJudul() + "\" hanya bisa di-streaming (tidak mengimplementasikan Dapat_Diunduh).";
    }

    // Durasi dalam detik: tiap subclass menentukan sendiri lewat override (OCP, tanpa instanceof Video/Audio)
    public int getDurasiDetik(Media_Digital media) {
        return media.getDurasiDetik();
    }

    // Helper untuk menangkap output System.out.println dari method OOP existing agar tampil di GUI
    private String tangkapOutput(Runnable aksi) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(buffer)) {
            System.setOut(ps);
            aksi.run();
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString().trim();
    }
}
