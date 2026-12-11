import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

/**
* Dialog untuk menambahkan objek subclass Media_Digital baru (Film, Musik, Animasi, Podcast).
* Menerapkan Inheritance (extends JDialog), Polymorphism (return Media_Digital),
* serta Exception Handling (try-catch NumberFormatException & IllegalArgumentException).
*/
public class TambahMediaDialog extends JDialog {
   private static final Color BG_SOFT = new Color(246, 247, 243);
   private static final Color OLIVE_DARK = new Color(63, 77, 38);

   private final JComboBox<String> cbJenis;
   private final JTextField tfJudul = new JTextField(18);
   private final JTextField tfPembuat = new JTextField(18);
   private final JTextField tfUkuran = new JTextField("120.5", 18);
   private final JTextField tfHarga = new JTextField("25000", 18);
   private final JTextField tfDurasi = new JTextField("90", 18);
   private final JTextField tfFormat = new JTextField("MP4", 18);
   private final JTextField tfAtribut1 = new JTextField("1080p", 18);
   private final JTextField tfAtribut2 = new JTextField("Drama", 18);
   private final JTextField tfAtribut3 = new JTextField("4.6", 18);

   private final JLabel lblAtribut1 = new JLabel("Resolusi:");
   private final JLabel lblAtribut2 = new JLabel("Genre:");
   private final JLabel lblAtribut3 = new JLabel("Rating (0-5):");

   private Media_Digital hasilMedia;

   public TambahMediaDialog(JFrame parent) {
       super(parent, "Tambah Media Digital Baru", true);
       setSize(420, 460);
       setLocationRelativeTo(parent);
       setLayout(new BorderLayout(10, 10));
       getContentPane().setBackground(BG_SOFT);

       // OCP: pilihan jenis diambil dari registry, jenis baru otomatis muncul di sini
       List<String> namaJenis = MediaTypeRegistry.getNamaJenis();
       cbJenis = new JComboBox<>(namaJenis.toArray(new String[0]));
       cbJenis.addActionListener(e -> perbaruiLabelKhusus());

       JPanel form = new JPanel(new GridBagLayout());
       form.setBackground(BG_SOFT);
       form.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));

       GridBagConstraints gbc = new GridBagConstraints();
       gbc.insets = new Insets(5, 5, 5, 5);
       gbc.fill = GridBagConstraints.HORIZONTAL;
       gbc.anchor = GridBagConstraints.WEST;

       int row = 0;
       tambahBaris(form, gbc, row++, new JLabel("Jenis Subclass:"), cbJenis);
       tambahBaris(form, gbc, row++, new JLabel("Judul:"), tfJudul);
       tambahBaris(form, gbc, row++, new JLabel("Pembuat / Kreator:"), tfPembuat);
       tambahBaris(form, gbc, row++, new JLabel("Ukuran (MB):"), tfUkuran);
       tambahBaris(form, gbc, row++, new JLabel("Harga Dasar (Rp):"), tfHarga);
       tambahBaris(form, gbc, row++, new JLabel("Durasi (menit):"), tfDurasi);
       tambahBaris(form, gbc, row++, new JLabel("Format:"), tfFormat);
       tambahBaris(form, gbc, row++, lblAtribut1, tfAtribut1);
       tambahBaris(form, gbc, row++, lblAtribut2, tfAtribut2);
       tambahBaris(form, gbc, row++, lblAtribut3, tfAtribut3);

       JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
       tombolPanel.setBackground(BG_SOFT);

       JButton btnBatal = new JButton("Batal");
       btnBatal.addActionListener(e -> dispose());

       JButton btnSimpan = new JButton("Simpan Media");
       btnSimpan.setBackground(OLIVE_DARK);
       btnSimpan.setForeground(Color.WHITE);
       btnSimpan.setFocusPainted(false);
       btnSimpan.setFont(new Font("SansSerif", Font.BOLD, 12));
       btnSimpan.addActionListener(e -> simpanDenganValidasi());

       tombolPanel.add(btnBatal);
       tombolPanel.add(btnSimpan);

       add(form, BorderLayout.CENTER);
       add(tombolPanel, BorderLayout.SOUTH);
       perbaruiLabelKhusus();
   }

   private void tambahBaris(JPanel panel, GridBagConstraints gbc, int row, JLabel label, java.awt.Component field) {
       gbc.gridx = 0;
       gbc.gridy = row;
       gbc.weightx = 0.35;
       label.setFont(new Font("SansSerif", Font.PLAIN, 12));
       panel.add(label, gbc);

       gbc.gridx = 1;
       gbc.weightx = 0.65;
       panel.add(field, gbc);
   }

   private void perbaruiLabelKhusus() {
       MediaFormFactory pabrik = MediaTypeRegistry.formFactoryUntuk((String) cbJenis.getSelectedItem());
       if (pabrik == null) {
           return;
       }
       String[] label = pabrik.getLabelAtribut();
       String[] nilai = pabrik.getNilaiDefaultAtribut();
       tfFormat.setText(pabrik.getFormatDefault());
       lblAtribut1.setText(label[0]);
       tfAtribut1.setText(nilai[0]);
       lblAtribut2.setText(label[1]);
       tfAtribut2.setText(nilai[1]);
       lblAtribut3.setText(label[2]);
       tfAtribut3.setText(nilai[2]);
   }

   private void simpanDenganValidasi() {
       try {
           String judul = wajibIsi(tfJudul.getText(), "Judul");
           String pembuat = wajibIsi(tfPembuat.getText(), "Pembuat");
           String format = wajibIsi(tfFormat.getText(), "Format").toUpperCase();
           float ukuran = Float.parseFloat(tfUkuran.getText().trim());
           float harga = Float.parseFloat(tfHarga.getText().trim());
           int durasi = Integer.parseInt(tfDurasi.getText().trim());

           if (ukuran <= 0) {
               throw new IllegalArgumentException("Ukuran file harus lebih dari 0 MB.");
           }
           if (harga < 0) {
               throw new IllegalArgumentException("Harga tidak boleh negatif.");
           }
           if (durasi <= 0) {
               throw new IllegalArgumentException("Durasi harus lebih dari 0 menit.");
           }

           String jenis = (String) cbJenis.getSelectedItem();
           LocalDate hariIni = LocalDate.now();

           // OCP: pembuatan objek didelegasikan ke JenisMedia yang terdaftar (tanpa if/else per jenis)
           MediaFormFactory pabrik = MediaTypeRegistry.formFactoryUntuk(jenis);
           if (pabrik == null) {
               throw new IllegalArgumentException("Jenis media tidak dikenal: " + jenis);
           }
           DataDasar dasar = new DataDasar(judul, pembuat, ukuran, format, hariIni, harga);
           hasilMedia = pabrik.buatDariForm(dasar, durasi,
                   tfAtribut1.getText(), tfAtribut2.getText(), tfAtribut3.getText());

           dispose();
       } catch (NumberFormatException ex) {
           JOptionPane.showMessageDialog(this,
                   "Format angka tidak valid! Pastikan ukuran, harga, durasi, dan atribut numerik diisi angka.\nDetail: "
                           + ex.getMessage(),
                   "Exception Handling: NumberFormatException",
                   JOptionPane.ERROR_MESSAGE);
       } catch (IllegalArgumentException ex) {
           JOptionPane.showMessageDialog(this,
                   ex.getMessage(),
                   "Validasi Input (IllegalArgumentException)",
                   JOptionPane.WARNING_MESSAGE);
       }
   }

   private String wajibIsi(String nilai, String namaField) {
       if (nilai == null || nilai.trim().isEmpty()) {
           throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
       }
       return nilai.trim();
   }

   public Media_Digital getHasilMedia() {
       return hasilMedia;
   }
}
