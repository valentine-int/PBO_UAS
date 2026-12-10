import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Dialog GUI interaktif untuk fitur Unduh Media berbasis OOP.
 * Menerapkan:
 * - Inheritance (extends JDialog)
 * - Polymorphism & Interface checking (instanceof Dapat_Diunduh)
 * - Callback interface (Runnable onPlayNow) untuk integrasi langsung ke SpotifyPlayerPanel
 */
public class DownloadDialog extends JDialog {

    private static final Color BG_PAGE = new Color(245, 246, 242);
    private static final Color HERO_DARK = new Color(30, 31, 27);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(230, 232, 224);
    private static final Color OLIVE_DARK = new Color(63, 77, 38);
    private static final Color LIME_ACCENT = new Color(196, 214, 0);
    private static final Color TEXT_PRIMARY = new Color(28, 32, 25);
    private static final Color TEXT_MUTED = new Color(118, 124, 113);
    private static final Color WARN_BG = new Color(74, 54, 24);
    private static final Color WARN_ACCENT = new Color(245, 198, 72);

    private final Media_Digital media;
    private final KatalogService service;
    private final Runnable onPlayNow;

    private JProgressBar progressBar;
    private JLabel lblPersen;
    private JLabel lblTransferInfo;
    private JLabel lblLogOop;
    private JButton btnPauseResume;
    private JButton btnUtama;
    private Timer downloadTimer;

    private int progress = 0;
    private boolean paused = false;
    private boolean selesai = false;
    private String hasilLog = "";

    public DownloadDialog(JFrame parent, Media_Digital media, KatalogService service, Runnable onPlayNow) {
        super(parent, "Unduh Media Digital", true);
        this.media = media;
        this.service = service;
        this.onPlayNow = onPlayNow;

        setSize(430, (media instanceof Dapat_Diunduh) ? 380 : 310);
        setResizable(false);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(BG_PAGE);
        setLayout(new BorderLayout(0, 12));

        JPanel content = new JPanel();
        content.setBackground(BG_PAGE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        if (media instanceof Dapat_Diunduh) {
            bangunTampilanUnduh(content);
        } else {
            bangunTampilanStreamingOnly(content);
        }

        add(content, BorderLayout.CENTER);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (downloadTimer != null) {
                    downloadTimer.stop();
                }
            }
        });
    }

    private void bangunTampilanUnduh(JPanel content) {
        // Header gelap seperti banner aplikasi
        JPanel header = new RoundedCard(18, HERO_DARK, HERO_DARK);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel badge = new JLabel(media.getClass().getSimpleName().toUpperCase() + "  •  INTERFACE Dapat_Diunduh");
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setForeground(LIME_ACCENT);

        JLabel judul = new JLabel(media.getJudul());
        judul.setFont(new Font("SansSerif", Font.BOLD, 17));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel(media.getPembuat() + "  •  " + media.getFormat() + "  •  " + media.getSize() + " MB");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(195, 200, 188));

        header.add(badge);
        header.add(Box.createVerticalStrut(4));
        header.add(judul);
        header.add(Box.createVerticalStrut(2));
        header.add(sub);

        // Kartu Progress Bar
        JPanel progressCard = new RoundedCard(16, CARD_WHITE, BORDER_SOFT);
        progressCard.setLayout(new BoxLayout(progressCard, BoxLayout.Y_AXIS));
        progressCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        progressCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        JPanel topProg = new JPanel(new BorderLayout());
        topProg.setOpaque(false);
        JLabel lblStatus = new JLabel("Mengunduh file...");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setForeground(TEXT_PRIMARY);

        lblPersen = new JLabel("0%");
        lblPersen.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblPersen.setForeground(OLIVE_DARK);

        topProg.add(lblStatus, BorderLayout.WEST);
        topProg.add(lblPersen, BorderLayout.EAST);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setForeground(OLIVE_DARK);
        progressBar.setBackground(new Color(232, 236, 224));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(350, 14));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));

        lblTransferInfo = new JLabel("0.0 MB / " + media.getSize() + " MB  •  Menghubungkan...");
        lblTransferInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTransferInfo.setForeground(TEXT_MUTED);
        lblTransferInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressCard.add(topProg);
        progressCard.add(Box.createVerticalStrut(10));
        progressCard.add(progressBar);
        progressCard.add(Box.createVerticalStrut(8));
        progressCard.add(lblTransferInfo);

        // Kotak Log Interface Dapat_Diunduh
        JPanel logBox = new RoundedCard(12, new Color(237, 241, 229), BORDER_SOFT);
        logBox.setLayout(new BorderLayout());
        logBox.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        logBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        lblLogOop = new JLabel("Menunggu unduhan selesai untuk memanggil Dapat_Diunduh.unduh()...");
        lblLogOop.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lblLogOop.setForeground(OLIVE_DARK);
        logBox.add(lblLogOop, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel tombolRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolRow.setOpaque(false);
        tombolRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnPauseResume = buatTombol("Jeda", CARD_WHITE, TEXT_PRIMARY);
        btnPauseResume.addActionListener(e -> {
            if (selesai) {
                return;
            }
            paused = !paused;
            btnPauseResume.setText(paused ? "Lanjutkan" : "Jeda");
            lblStatus.setText(paused ? "Unduhan dijeda" : "Mengunduh file...");
        });

        btnUtama = buatTombol("Batal", new Color(252, 238, 238), new Color(166, 52, 52));
        btnUtama.addActionListener(e -> {
            if (downloadTimer != null) {
                downloadTimer.stop();
            }
            if (selesai && onPlayNow != null) {
                dispose();
                onPlayNow.run();
            } else {
                hasilLog = "Unduhan \"" + media.getJudul() + "\" dibatalkan.";
                dispose();
            }
        });

        JButton btnTutup = buatTombol("Tutup", OLIVE_DARK, Color.WHITE);
        btnTutup.setVisible(false);
        btnTutup.addActionListener(e -> dispose());

        tombolRow.add(btnPauseResume);
        tombolRow.add(btnUtama);
        tombolRow.add(btnTutup);

        content.add(header);
        content.add(Box.createVerticalStrut(12));
        content.add(progressCard);
        content.add(Box.createVerticalStrut(10));
        content.add(logBox);
        content.add(Box.createVerticalStrut(14));
        content.add(tombolRow);

        // Timer simulasi progres unduhan interaktif
        downloadTimer = new Timer(60, e -> {
            if (paused || selesai) {
                return;
            }
            int step = (media.getSize() > 500) ? 3 : 6;
            progress = Math.min(100, progress + step);
            progressBar.setValue(progress);
            lblPersen.setText(progress + "%");

            float downloadedMb = media.getSize() * (progress / 100f);
            float speedMb = (media.getSize() > 500) ? 48.5f : 12.4f;
            lblTransferInfo.setText(String.format("%.1f MB / %.1f MB  •  %.1f MB/s",
                    downloadedMb, media.getSize(), speedMb));

            if (progress >= 100) {
                selesai = true;
                downloadTimer.stop();
                lblStatus.setText("Unduhan selesai!");
                lblTransferInfo.setText(String.format("%.1f MB / %.1f MB  •  Tersimpan (Offline Ready)",
                        media.getSize(), media.getSize()));

                // Panggil method OOP Dapat_Diunduh.unduh() secara nyata
                hasilLog = service.unduhMedia(media);
                lblLogOop.setText("<html><b>[unduh()]</b> " + hasilLog + "</html>");

                btnPauseResume.setVisible(false);
                btnUtama.setText("Putar Sekarang");
                btnUtama.setBackground(LIME_ACCENT);
                btnUtama.setForeground(HERO_DARK);
                btnTutup.setVisible(true);
            }
        });
        downloadTimer.start();
    }

    private void bangunTampilanStreamingOnly(JPanel content) {
        JPanel header = new RoundedCard(18, WARN_BG, WARN_BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel badge = new JLabel(media.getClass().getSimpleName().toUpperCase() + "  •  STREAMING ONLY");
        badge.setFont(new Font("SansSerif", Font.BOLD, 10));
        badge.setForeground(WARN_ACCENT);

        JLabel judul = new JLabel(media.getJudul());
        judul.setFont(new Font("SansSerif", Font.BOLD, 17));
        judul.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Tidak mengimplementasikan interface Dapat_Diunduh");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(235, 224, 200));

        header.add(badge);
        header.add(Box.createVerticalStrut(4));
        header.add(judul);
        header.add(Box.createVerticalStrut(2));
        header.add(sub);

        hasilLog = service.unduhMedia(media);

        JPanel infoCard = new RoundedCard(16, CARD_WHITE, BORDER_SOFT);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JLabel penjelasan = new JLabel("<html><b>Konteks PBO:</b> Class <code>"
                + media.getClass().getSimpleName()
                + "</code> hanya mewarisi <code>Dapat_Diputar</code> dan tidak mengimplementasikan <code>Dapat_Diunduh</code>, sehingga hanya bisa di-streaming.</html>");
        penjelasan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        penjelasan.setForeground(TEXT_PRIMARY);
        infoCard.add(penjelasan);

        JPanel tombolRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombolRow.setOpaque(false);

        JButton btnTutup = buatTombol("Tutup", CARD_WHITE, TEXT_PRIMARY);
        btnTutup.addActionListener(e -> dispose());

        JButton btnStream = buatTombol("Putar Streaming", OLIVE_DARK, Color.WHITE);
        btnStream.addActionListener(e -> {
            dispose();
            if (onPlayNow != null) {
                onPlayNow.run();
            }
        });

        tombolRow.add(btnTutup);
        tombolRow.add(btnStream);

        content.add(header);
        content.add(Box.createVerticalStrut(12));
        content.add(infoCard);
        content.add(Box.createVerticalStrut(14));
        content.add(tombolRow);
    }

    public String getHasilLog() {
        return hasilLog;
    }

    private JButton buatTombol(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static class RoundedCard extends JPanel {
        private final int radius;
        private final Color bg;
        private final Color border;

        RoundedCard(int radius, Color bg, Color border) {
            this.radius = radius;
            this.bg = bg;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
