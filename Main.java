import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Menggunakan ArrayList agar data bisa ditambah dan dihapus secara dinamis
        ArrayList<Media_Digital> daftar = new ArrayList<>();

        // Memasukkan data awal
        daftar.add(new Film("Laskar Pelangi", "Riri Riza", 1800.5f, "MP4",
                LocalDate.of(2026, 3, 10), 35000f, 125, "1080p", "16:9", "Drama", 2008, 4.6f));
        daftar.add(new Musik("Hati-Hati di Jalan", "Tulus", 8.2f, "MP3",
                LocalDate.of(2026, 4, 2), 12000f, 4, 320, "Stereo", "Tulus", "Pop", 2022));
        daftar.add(new Animasi("Petualangan Nusantara", "Studio Garuda", 9000f, "MKV",
                LocalDate.of(2026, 2, 15), 5000f, 24, "1080p", "16:9", "Studio Garuda", "Aksi", 20));
        daftar.add(new Podcast("Ngobrol Santai", "Budi Santoso", 45.5f, "MP3",
                LocalDate.of(2026, 1, 20), 10000f, 60, 128, "Stereo", "Budi Santoso", "Hiburan", 15));

        ArrayList<Transaksi> riwayat = new ArrayList<>();
        Map<String, Media_Digital> katalog = new HashMap<>();

        // Sinkronisasi awal ke HashMap katalog
        updateKatalog(daftar, katalog);

        int pilihan;
        do {
            System.out.println("\n===== TOKO MEDIA DIGITAL =====");
            System.out.println("1. Lihat daftar media");
            System.out.println("2. Putar media      (interface Dapat_Diputar)");
            System.out.println("3. Unduh media      (interface Dapat_Diunduh)");
            System.out.println("4. Beli media");
            System.out.println("5. Lihat riwayat transaksi");
            System.out.println("6. Cari media");
            System.out.println("7. Tambah media baru"); // Menu baru tambah data
            System.out.println("8. Hapus media");      // Menu baru hapus data
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");
            pilihan = bacaAngka(input);

            if (pilihan == 1) {
                tampilDaftar(daftar);

            } else if (pilihan == 2) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    Media_Digital m = daftar.get(no);
                    if (m instanceof Dapat_Diputar) {
                        Dapat_Diputar p = (Dapat_Diputar) m;
                        p.putar();
                        p.berhenti();
                    } else {
                        System.out.println("Media ini tidak bisa diputar.");
                    }
                }

            } else if (pilihan == 3) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    Media_Digital m = daftar.get(no);
                    if (m instanceof Dapat_Diunduh) {
                        ((Dapat_Diunduh) m).unduh();
                    } else {
                        System.out.println("\"" + m.getJudul() + "\" hanya bisa di-streaming, tidak bisa diunduh.");
                    }
                }

            } else if (pilihan == 4) {
                int no = pilihMedia(input, daftar);
                if (no != -1) {
                    System.out.print("Metode pembayaran (kosongkan = Tunai): ");
                    String metode = input.nextLine().trim();
                    String id = "TRX-" + String.format("%03d", Transaksi.getJumlahTransaksi() + 1);

                    Transaksi t;
                    if (metode.isEmpty()) {
                        t = new Transaksi(id, LocalDate.now(), daftar.get(no));
                    } else {
                        t = new Transaksi(id, LocalDate.now(), daftar.get(no), metode);
                    }
                    riwayat.add(t);
                    System.out.println("\nTransaksi berhasil!");
                    t.tampilkanInfo();
                }

            } else if (pilihan == 5) {
                if (riwayat.isEmpty()) {
                    System.out.println("Belum ada transaksi.");
                } else {
                    double totalSemua = 0;
                    for (Transaksi t : riwayat) {
                        System.out.println();
                        t.tampilkanInfo();
                        totalSemua += t.getTotal();
                    }
                    System.out.println("\nJumlah transaksi : " + riwayat.size());
                    System.out.println("Total pendapatan : Rp" + String.format("%,.0f", totalSemua));
                }

            } else if (pilihan == 6) {
                System.out.print("Masukkan judul media: ");
                String judul = input.nextLine();

                Media_Digital hasil = katalog.get(judul);

                if (hasil != null) {
                    System.out.println("\nMedia ditemukan!");
                    hasil.tampilkanInfo();
                } else {
                    System.out.println("Media tidak ditemukan.");
                }

            } else if (pilihan == 7) {
                // Logika Tambah Data (Contoh sederhana menambahkan Film/Musik baru)
                System.out.println("\n--- Tambah Media Baru ---");
                System.out.println("Pilih jenis media: 1. Film  2. Musik");
                System.out.print("Pilihan (1/2): ");
                int jenis = bacaAngka(input);

                System.out.print("Judul: ");
                String judul = input.nextLine();
                System.out.print("Kreator/Artis: ");
                String kreator = input.nextLine();
                System.out.print("Ukuran File (MB): ");
                float ukuran = input.nextFloat();
                input.nextLine();
                System.out.print("Format (contoh: MP4/MP3/MOV): ");
                String format = input.nextLine();
                System.out.print("Harga (Rp): ");
                float harga = input.nextFloat();
                input.nextLine();

                if (jenis == 1) {
                    System.out.print("Durasi (menit): ");
                    int durasi = bacaAngka(input);
                    System.out.print("Resolusi (contoh: 1080p): ");
                    String resolusi = input.nextLine();

                    Film filmBaru = new Film(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, resolusi, "16:9", "Umum", 2026, 4.0f);
                    daftar.add(filmBaru);
                    System.out.println("Film baru berhasil ditambahkan!");
                } else if (jenis == 2) {
                    System.out.print("Durasi (menit): ");
                    int durasi = bacaAngka(input);
                    System.out.print("Bitrate (kbps): ");
                    int bitrate = bacaAngka(input);

                    Musik musikBaru = new Musik(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, bitrate, "Stereo", kreator, "Pop", 2026);
                    daftar.add(musikBaru);
                    System.out.println("Musik baru berhasil ditambahkan!");
                } else {
                    System.out.println("Jenis media tidak valid.");
                }
                updateKatalog(daftar, katalog); // Perbarui katalog Hash Map

            } else if (pilihan == 8) {
                // Logika Hapus Data
                if (daftar.isEmpty()) {
                    System.out.println("Daftar media kosong.");
                } else {
                    System.out.println("\n--- Hapus Media ---");
                    int no = pilihMedia(input, daftar);
                    if (no != -1) {
                        Media_Digital dihapus = daftar.remove(no);
                        updateKatalog(daftar, katalog); // Perbarui katalog Hash Map
                        System.out.println("Media \"" + dihapus.getJudul() + "\" berhasil dihapus.");
                    }
                }

            } else if (pilihan != 0) {
                System.out.println("Menu tidak tersedia.");
            }

        } while (pilihan != 0);

        System.out.println("Terima kasih!");
        input.close();
    }

    // Method pembantu untuk memperbarui HashMap katalog
    static void updateKatalog(ArrayList<Media_Digital> daftar, Map<String, Media_Digital> katalog) {
        katalog.clear();
        for (Media_Digital media : daftar) {
            katalog.put(media.getJudul(), media);
        }
    }

    // Membaca angka dari pengguna (ulang sampai benar-benar angka)
    static int bacaAngka(Scanner input) {
        while (!input.hasNextInt()) {
            System.out.print("Masukkan angka: ");
            input.next();
        }
        int angka = input.nextInt();
        input.nextLine();
        return angka;
    }

    // Menampilkan daftar media beserta kemampuannya (disesuaikan untuk ArrayList)
    static void tampilDaftar(ArrayList<Media_Digital> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("\nDaftar media kosong.");
            return;
        }
        System.out.println("\n--- Daftar Media ---");
        for (int i = 0; i < daftar.size(); i++) {
            Media_Digital m = daftar.get(i);
            String fitur = "";
            if (m instanceof Dapat_Diputar) fitur += "[Putar] ";
            if (m instanceof Dapat_Diunduh) fitur += "[Unduh]";
            System.out.println((i + 1) + ". " + m.getJudul() + " " + fitur);
            m.tampilkanInfo();
            System.out.println();
        }
    }

    // Meminta pengguna memilih media, mengembalikan index (-1 jika tidak valid)
    static int pilihMedia(Scanner input, ArrayList<Media_Digital> daftar) {
        for (int i = 0; i < daftar.size(); i++) {
            System.out.println((i + 1) + ". " + daftar.get(i).getJudul());
        }
        System.out.print("Pilih nomor media: ");
        int no = bacaAngka(input);
        if (no < 1 || no > daftar.size()) {
            System.out.println("Nomor media tidak valid.");
            return -1;
        }
        return no - 1;
    }
}