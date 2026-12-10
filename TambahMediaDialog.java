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

        cbJenis = new JComboBox<>(new String[] { "Film", "Musik", "Animasi", "Podcast" });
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
        String jenis = (String) cbJenis.getSelectedItem();
        if ("Film".equals(jenis)) {
            tfFormat.setText("MP4");
            lblAtribut1.setText("Resolusi:");
            tfAtribut1.setText("1080p");
            lblAtribut2.setText("Genre:");
            tfAtribut2.setText("Drama");
            lblAtribut3.setText("Rating (0-5):");
            tfAtribut3.setText("4.6");
        } else if ("Musik".equals(jenis)) {
            tfFormat.setText("MP3");
            lblAtribut1.setText("Bitrate (kbps):");
            tfAtribut1.setText("320");
            lblAtribut2.setText("Genre:");
            tfAtribut2.setText("Pop");
            lblAtribut3.setText("Tahun Rilis:");
            tfAtribut3.setText("2026");
        } else if ("Animasi".equals(jenis)) {
            tfFormat.setText("MKV");
            lblAtribut1.setText("Resolusi:");
            tfAtribut1.setText("1080p");
            lblAtribut2.setText("Genre:");
            tfAtribut2.setText("Aksi");
            lblAtribut3.setText("Jumlah Episode:");
            tfAtribut3.setText("12");
        } else if ("Podcast".equals(jenis)) {
            tfFormat.setText("MP3");
            lblAtribut1.setText("Bitrate (kbps):");
            tfAtribut1.setText("128");
            lblAtribut2.setText("Topik:");
            tfAtribut2.setText("Teknologi");
            lblAtribut3.setText("Nomor Episode:");
            tfAtribut3.setText("10");
        }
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

            if ("Film".equals(jenis)) {
                String resolusi = wajibIsi(tfAtribut1.getText(), "Resolusi");
                String genre = wajibIsi(tfAtribut2.getText(), "Genre");
                float rating = Float.parseFloat(tfAtribut3.getText().trim());
                if (rating < 0 || rating > 5) {
                    throw new IllegalArgumentException("Rating harus di antara 0.0 sampai 5.0.");
                }
                hasilMedia = new Film(judul, pembuat, ukuran, format, hariIni, harga,
                        durasi, resolusi, "16:9", genre, hariIni.getYear(), rating);

            } else if ("Musik".equals(jenis)) {
                int bitrate = Integer.parseInt(tfAtribut1.getText().trim());
                String genre = wajibIsi(tfAtribut2.getText(), "Genre");
                int tahun = Integer.parseInt(tfAtribut3.getText().trim());
                if (bitrate <= 0) {
                    throw new IllegalArgumentException("Bitrate harus lebih dari 0.");
                }
                hasilMedia = new Musik(judul, pembuat, ukuran, format, hariIni, harga,
                        durasi, bitrate, "Stereo", pembuat, genre, tahun);

            } else if ("Animasi".equals(jenis)) {
                String resolusi = wajibIsi(tfAtribut1.getText(), "Resolusi");
                String genre = wajibIsi(tfAtribut2.getText(), "Genre");
                int jumlahEps = Integer.parseInt(tfAtribut3.getText().trim());
                if (jumlahEps <= 0) {
                    throw new IllegalArgumentException("Jumlah episode harus lebih dari 0.");
                }
                hasilMedia = new Animasi(judul, pembuat, ukuran, format, hariIni, harga,
                        durasi, resolusi, "16:9", pembuat, genre, jumlahEps);

            } else if ("Podcast".equals(jenis)) {
                int bitrate = Integer.parseInt(tfAtribut1.getText().trim());
                String topik = wajibIsi(tfAtribut2.getText(), "Topik");
                int episode = Integer.parseInt(tfAtribut3.getText().trim());
                if (bitrate <= 0 || episode <= 0) {
                    throw new IllegalArgumentException("Bitrate dan nomor episode harus lebih dari 0.");
                }
                hasilMedia = new Podcast(judul, pembuat, ukuran, format, hariIni, harga,
                        durasi, bitrate, "Stereo", pembuat, topik, episode);
            }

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
