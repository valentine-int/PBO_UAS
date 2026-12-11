import java.time.LocalDate;
import java.util.ArrayList;

/** Data contoh yang dipakai saat media.json belum ada. Dipisah agar KatalogService tidak mengurus data seed. */
public final class DataAwalMedia {
    private DataAwalMedia() {
    }

    public static ArrayList<Media_Digital> buat() {
        ArrayList<Media_Digital> awal = new ArrayList<>();
        awal.add(new Film("Laskar Pelangi", "Riri Riza", 1800.5f, "MP4",
                LocalDate.of(2026, 3, 10), 35000f, 125, "1080p", "16:9", "Drama", 2008, 4.6f));
        awal.add(new Musik("Hati-Hati di Jalan", "Tulus", 8.2f, "MP3",
                LocalDate.of(2026, 4, 2), 12000f, 4, 320, "Stereo", "Tulus", "Pop", 2022));
        awal.add(new Animasi("Petualangan Nusantara", "Studio Garuda", 9000f, "MKV",
                LocalDate.of(2026, 2, 15), 5000f, 24, "1080p", "16:9", "Studio Garuda", "Aksi", 20));
        awal.add(new Podcast("Ngobrol Santai", "Budi Santoso", 45.5f, "MP3",
                LocalDate.of(2026, 1, 20), 10000f, 60, 128, "Stereo", "Budi Santoso", "Hiburan", 15));
        return awal;
    }
}
