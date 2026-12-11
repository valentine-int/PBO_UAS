import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Antarmuka console. Hanya mengurus input/output menu; seluruh logika katalog, transaksi,
 * aksi media, dan penyimpanan JSON berada di class service/repository masing-masing (SRP).
 */
public class Main {

   static final String FILE_JSON = "media.json";

   public static void main(String[] args) {
       Scanner input = new Scanner(System.in);

       boolean fileSudahAda = new MediaJsonRepository(FILE_JSON).sudahAda();
       KatalogService katalogService = new KatalogService(new MediaJsonRepository(FILE_JSON));
       TransaksiService transaksiService = new TransaksiService();

       if (fileSudahAda) {
           System.out.println("Data dimuat dari " + FILE_JSON + " (" + katalogService.getDaftar().size() + " media).");
       } else {
           System.out.println("File " + FILE_JSON + " dibuat dengan data awal.");
       }

       // Daftar jenis untuk filter diambil dari registry (bukan hardcode) agar mengikuti jenis baru (OCP)
       List<String> daftarJenis = MediaTypeRegistry.getNamaJenis();

       int pilihan;
       do {
           System.out.println("\n===== TOKO MEDIA DIGITAL =====");
           System.out.println("1. Lihat daftar media");
           System.out.println("2. Putar media");
           System.out.println("3. Unduh media");
           System.out.println("4. Beli media");
           System.out.println("5. Lihat riwayat transaksi");
           System.out.println("6. Cari media");
           System.out.println("7. Tambah media baru");
           System.out.println("8. Hapus media");
           System.out.println("0. Keluar");
           System.out.print("Pilih menu: ");
           pilihan = bacaAngka(input);

           List<Media_Digital> daftar = katalogService.getDaftar();

           if (pilihan == 1) {
               System.out.println("\n--- Lihat Daftar Media ---");
               StringBuilder menuFilter = new StringBuilder("1. Semua");
               for (int i = 0; i < daftarJenis.size(); i++) {
                   menuFilter.append("  ").append(i + 2).append(". ").append(daftarJenis.get(i));
               }
               System.out.println(menuFilter);
               int filter = bacaIntRentang(input, "Pilih tampilan (1-" + (daftarJenis.size() + 1) + "): ",
                       1, daftarJenis.size() + 1);
               if (filter == 1) {
                   tampilDaftar(daftar);
               } else {
                   String jenisDipilih = daftarJenis.get(filter - 2);
                   tampilDaftarPerJenis(katalogService.getDaftarPerJenis(jenisDipilih), jenisDipilih);
               }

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
                   Transaksi t = transaksiService.beliMedia(daftar.get(no), metode);
                   System.out.println("\nTransaksi berhasil!");
                   t.tampilkanInfo();
               }

           } else if (pilihan == 5) {
               List<Transaksi> riwayat = transaksiService.getRiwayat();
               if (riwayat.isEmpty()) {
                   System.out.println("Belum ada transaksi.");
               } else {
                   for (Transaksi t : riwayat) {
                       System.out.println();
                       t.tampilkanInfo();
                   }
                   System.out.println("\nJumlah transaksi : " + riwayat.size());
                   System.out.println("Total pendapatan : Rp" + String.format("%,.0f", transaksiService.getTotalPendapatan()));
               }

           } else if (pilihan == 6) {
               System.out.print("Masukkan judul media: ");
               String judul = input.nextLine();

               Media_Digital hasil = katalogService.cariBerdasarkanJudul(judul);

               if (hasil != null) {
                   System.out.println("\nMedia ditemukan!");
                   hasil.tampilkanInfo();
               } else {
                   System.out.println("Media tidak ditemukan.");
               }

           } else if (pilihan == 7) {
               System.out.println("\n--- Tambah Media Baru ---");
               System.out.println("Pilih jenis media: 1. Film  2. Musik");
               int jenis = bacaIntRentang(input, "Pilihan (1/2): ", 1, 2);

               String judul = bacaTeks(input, "Judul: ");
               String kreator = bacaTeks(input, "Kreator: ");
               float ukuran = bacaFloat(input, "Ukuran File (MB): ", false);
               float harga = bacaFloat(input, "Harga (Rp): ", true);
               int durasi = bacaIntPositif(input, "Durasi (menit): ");

               if (jenis == 1) {
                   String format = bacaPilihanTeks(input, "Format (MP4/MOV): ", new String[] { "MP4", "MOV" }, true);
                   String resolusi = bacaPilihanTeks(input, "Resolusi (144p/360p/720p/1080p): ",
                           new String[] { "144p", "360p", "720p", "1080p" }, false);

                   Film filmBaru = new Film(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, resolusi,
                           "16:9", "Umum", 2026, 4.0f);
                   katalogService.tambahMedia(filmBaru);
                   System.out.println("Film baru berhasil ditambahkan!");

               } else if (jenis == 2) {
                   String format = bacaPilihanTeks(input, "Format (MP3/AAC): ", new String[] { "MP3", "AAC" }, true);
                   int bitrate = bacaIntPositif(input, "Bitrate (kbps): ");

                   Musik musikBaru = new Musik(judul, kreator, ukuran, format, LocalDate.now(), harga, durasi, bitrate,
                           "Stereo", kreator, "Pop", 2026);
                   katalogService.tambahMedia(musikBaru);
                   System.out.println("Musik baru berhasil ditambahkan!");
               }

           } else if (pilihan == 8) {
               // Logika Hapus Data
               if (daftar.isEmpty()) {
                   System.out.println("Daftar media kosong.");
               } else {
                   System.out.println("\n--- Hapus Media ---");
                   int no = pilihMedia(input, daftar);
                   if (no != -1) {
                       Media_Digital dihapus = daftar.get(no);
                       katalogService.hapusMedia(dihapus);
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

   // Membaca teks tidak kosong (ulang pertanyaan jika kosong)
   static String bacaTeks(Scanner input, String prompt) {
       while (true) {
           System.out.print(prompt);
           String teks = input.nextLine().trim();
           if (!teks.isEmpty()) {
               return teks;
           }
           System.out.println("Input tidak sesuai! Input tidak boleh kosong.");
       }
   }

   // Membaca teks sesuai pilihan yang valid (ulang pertanyaan jika tidak cocok)
   static String bacaPilihanTeks(Scanner input, String prompt, String[] pilihanValid, boolean uppercase) {
       while (true) {
           System.out.print(prompt);
           String teks = input.nextLine().trim();
           for (String opsi : pilihanValid) {
               if (teks.equalsIgnoreCase(opsi)) {
                   return uppercase ? opsi.toUpperCase() : opsi;
               }
           }
           System.out.println("Input tidak sesuai! Pilihan yang valid: " + String.join(", ", pilihanValid) + ".");
       }
   }

   // Membaca angka desimal/float (ulang pertanyaan jika format salah atau nilai
   // tidak valid)
   static float bacaFloat(Scanner input, String prompt, boolean bolehNol) {
       while (true) {
           System.out.print(prompt);
           String teks = input.nextLine().trim();
           try {
               float nilai = Float.parseFloat(teks);
               if (Float.isNaN(nilai) || Float.isInfinite(nilai)) {
                   System.out.println("Input tidak sesuai! Masukkan angka yang valid.");
               } else if (bolehNol ? nilai < 0 : nilai <= 0) {
                   System.out.println(bolehNol
                           ? "Input tidak sesuai! Nilai tidak boleh negatif."
                           : "Input tidak sesuai! Nilai harus lebih dari 0.");
               } else {
                   return nilai;
               }
           } catch (NumberFormatException e) {
               System.out.println("Input tidak sesuai! Masukkan angka yang valid (contoh: 1500 atau 1500.5).");
           }
       }
   }

   // Membaca bilangan bulat positif (ulang pertanyaan jika bukan bilangan bulat >
   // 0)
   static int bacaIntPositif(Scanner input, String prompt) {
       while (true) {
           System.out.print(prompt);
           String teks = input.nextLine().trim();
           try {
               int nilai = Integer.parseInt(teks);
               if (nilai > 0) {
                   return nilai;
               }
               System.out.println("Input tidak sesuai! Masukkan bilangan bulat lebih dari 0.");
           } catch (NumberFormatException e) {
               System.out.println("Input tidak sesuai! Masukkan bilangan bulat yang valid.");
           }
       }
   }

   // Membaca bilangan bulat dalam rentang tertentu (ulang pertanyaan jika di luar
   // rentang atau bukan angka)
   static int bacaIntRentang(Scanner input, String prompt, int min, int max) {
       while (true) {
           System.out.print(prompt);
           String teks = input.nextLine().trim();
           try {
               int nilai = Integer.parseInt(teks);
               if (nilai >= min && nilai <= max) {
                   return nilai;
               }
               System.out.println("Input tidak sesuai! Masukkan angka antara " + min + " sampai " + max + ".");
           } catch (NumberFormatException e) {
               System.out.println("Input tidak sesuai! Masukkan angka antara " + min + " sampai " + max + ".");
           }
       }
   }

   // Menampilkan daftar media beserta kemampuannya
   static void tampilDaftar(List<Media_Digital> daftar) {
       if (daftar.isEmpty()) {
           System.out.println("\nDaftar media kosong.");
           return;
       }
       System.out.println("\n--- Daftar Media ---");
       tampilItem(daftar);
   }

   // Menampilkan daftar media berdasarkan jenis
   static void tampilDaftarPerJenis(List<Media_Digital> hasil, String jenis) {
       if (hasil == null || hasil.isEmpty()) {
           System.out.println("\nBelum ada media untuk jenis " + jenis + ".");
           return;
       }
       System.out.println("\n--- Daftar Media (" + jenis + ") ---");
       tampilItem(hasil);
   }

   private static void tampilItem(List<Media_Digital> daftar) {
       for (int i = 0; i < daftar.size(); i++) {
           Media_Digital m = daftar.get(i);
           String fitur = "";
           if (m instanceof Dapat_Diputar)
               fitur += "[Putar] ";
           if (m instanceof Dapat_Diunduh)
               fitur += "[Unduh]";
           System.out.println((i + 1) + ". " + m.getJudul() + " " + fitur);
           m.tampilkanInfo();
           System.out.println();
       }
   }

   // Meminta pengguna memilih media, mengembalikan index (-1 jika tidak valid)
   static int pilihMedia(Scanner input, List<Media_Digital> daftar) {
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
