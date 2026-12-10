import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Komponen kartu media berbasis OOP (Inheritance: extends JPanel,
 * Polymorphism: menerima referensi abstrak Media_Digital,
 * Interface: MediaActionListener untuk aksi interaktif).
 */
public class MediaCardPanel extends JPanel {

    public interface MediaActionListener {
        void onPutar(Media_Digital media);
        void onUnduh(Media_Digital media);
        void onBeli(Media_Digital media);
        void onHapus(Media_Digital media);
    }

    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(230, 232, 224);
    private static final Color OLIVE_DARK = new Color(63, 77, 38);
    private static final Color OLIVE_SOFT = new Color(237, 241, 229);
    private static final Color TEXT_PRIMARY = new Color(30, 34, 27);
    private static final Color TEXT_MUTED = new Color(115, 121, 110);
    private static final Color DANGER_TEXT = new Color(166, 52, 52);
    private static final Color DANGER_BG = new Color(252, 238, 238);

    public MediaCardPanel(Media_Digital media, MediaActionListener listener) {
        setOpaque(false);
        setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 152));

        // Bagian atas: Badge tipe & kemampuan interface + Harga polimorfik
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgePanel.setOpaque(false);

        String tipe = media.getClass().getSimpleName().toUpperCase();
        badgePanel.add(buatBadge(tipe, OLIVE_SOFT, OLIVE_DARK));

        if (media instanceof Dapat_Diputar) {
            badgePanel.add(buatBadge("Dapat_Diputar", new Color(235, 243, 248), new Color(36, 92, 128)));
        }
        if (media instanceof Dapat_Diunduh) {
            badgePanel.add(buatBadge("Dapat_Diunduh", new Color(243, 247, 226), new Color(82, 102, 24)));
        } else {
            badgePanel.add(buatBadge("Streaming Only", new Color(242, 242, 240), TEXT_MUTED));
        }

        // Polymorphism: hitungHarga() memanggil implementasi override masing-masing subclass
        JLabel hargaLabel = new JLabel("Rp" + String.format("%,.0f", media.hitungHarga()));
        hargaLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        hargaLabel.setForeground(OLIVE_DARK);

        topRow.add(badgePanel, BorderLayout.WEST);
        topRow.add(hargaLabel, BorderLayout.EAST);

        // Bagian tengah: Judul, pembuat, dan detail khusus subclass
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel judulLabel = new JLabel(media.getJudul());
        judulLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        judulLabel.setForeground(TEXT_PRIMARY);

        JLabel subLabel = new JLabel(media.getPembuat() + "  •  " + media.getFormat()
                + "  •  " + media.getSize() + " MB");
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setForeground(TEXT_MUTED);

        JLabel detailLabel = new JLabel(ambilDetailKhusus(media));
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        detailLabel.setForeground(new Color(95, 102, 90));

        infoPanel.add(judulLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(subLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(detailLabel);

        // Bagian bawah: Tombol aksi interaktif
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actionPanel.setOpaque(false);

        JButton btnPutar = buatTombolAksi("Putar", OLIVE_SOFT, OLIVE_DARK);
        btnPutar.addActionListener(e -> listener.onPutar(media));

        JButton btnUnduh = buatTombolAksi(
                (media instanceof Dapat_Diunduh) ? "Unduh" : "Unduh (N/A)",
                (media instanceof Dapat_Diunduh) ? new Color(243, 247, 226) : new Color(243, 243, 241),
                (media instanceof Dapat_Diunduh) ? OLIVE_DARK : TEXT_MUTED);
        btnUnduh.addActionListener(e -> listener.onUnduh(media));

        JButton btnBeli = buatTombolAksi("Beli", OLIVE_DARK, Color.WHITE);
        btnBeli.addActionListener(e -> listener.onBeli(media));

        JButton btnHapus = buatTombolAksi("Hapus", DANGER_BG, DANGER_TEXT);
        btnHapus.addActionListener(e -> listener.onHapus(media));

        actionPanel.add(btnPutar);
        actionPanel.add(btnUnduh);
        actionPanel.add(btnBeli);
        actionPanel.add(btnHapus);

        add(topRow, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private String ambilDetailKhusus(Media_Digital m) {
        if (m instanceof Film) {
            Film f = (Film) m;
            return "Genre: " + f.getGenre() + " | " + f.getDurasi() + " mnt | " + f.getResolusi()
                    + " | Rating: " + f.getRating() + (f.getRating() >= 4.5f ? " (+20%)" : "");
        } else if (m instanceof Musik) {
            Musik mu = (Musik) m;
            return "Artis: " + mu.getArtis() + " | " + mu.getGenre() + " | " + mu.getBitrate()
                    + " kbps | Royalti +10%";
        } else if (m instanceof Animasi) {
            Animasi a = (Animasi) m;
            return "Studio: " + a.getStudio() + " | " + a.getJumlahEpisode() + " eps | " + a.getResolusi()
                    + (a.getJumlahEpisode() > 10 ? " (Diskon 20%)" : "");
        } else if (m instanceof Podcast) {
            Podcast p = (Podcast) m;
            return "Host: " + p.getHost() + " | Topik: " + p.getTopik() + " | Eps " + p.getEpisode()
                    + " (Diskon 20%)";
        }
        return "Tanggal upload: " + m.getDateUpload();
    }

    private JLabel buatBadge(String teks, Color bg, Color fg) {
        JLabel badge = new JLabel(teks);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        return badge;
    }

    private JButton buatTombolAksi(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 11, 5, 11));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(CARD_BG);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(BORDER_COLOR);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}
