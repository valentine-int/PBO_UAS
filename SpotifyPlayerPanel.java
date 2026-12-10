import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Random;

/**
 * Panel pemutar media bergaya Spotify (Now Playing) berbasis OOP.
 * Menerapkan:
 * - Inheritance (extends JPanel)
 * - Polymorphism (memutar semua subclass Media_Digital yang implements Dapat_Diputar)
 * - Composition (menggunakan KatalogService & AudioSynthEngine)
 * - Observer / Interface callback (PlayerStateListener untuk sinkronisasi mini-player)
 */
public class SpotifyPlayerPanel extends JPanel {

    public interface PlayerStateListener {
        void onStateChanged(Media_Digital currentMedia, boolean isPlaying, int elapsedSec, int totalSec, String oopLog);
        void onBackToHome();
        void onRequestDownload(Media_Digital media);
    }

    private static final Color BG_DARK = new Color(22, 24, 20);
    private static final Color CARD_DARK = new Color(34, 37, 30);
    private static final Color LIME_SPOTIFY = new Color(196, 214, 0);
    private static final Color OLIVE_ACCENT = new Color(86, 108, 48);
    private static final Color TEXT_WHITE = Color.WHITE;
    private static final Color TEXT_MUTED = new Color(172, 178, 165);

    private final KatalogService service;
    private final AudioSynthEngine audioEngine;
    private final PlayerStateListener listener;

    private Media_Digital currentMedia;
    private boolean playing = false;
    private int elapsedSeconds = 0;
    private int totalSeconds = 180;
    private boolean updatingSlider = false;
    private String lastOopLog = "Pilih media dari Beranda lalu klik Putar.";

    // Komponen UI
    private final JLabel lblTipeHeader = new JLabel("TIDAK ADA MEDIA");
    private final JLabel lblJudul = new JLabel("Belum ada media diputar");
    private final JLabel lblSubJudul = new JLabel("Klik tombol Putar pada salah satu kartu media");
    private final JLabel lblElapsed = new JLabel("00:00");
    private final JLabel lblTotal = new JLabel("00:00");
    private final JSlider sliderProgress = new JSlider(0, 180, 0);
    private final JButton btnPlayPause = new JButton("PUTAR");
    private final JButton btnMute = new JButton("Suara: ON");
    private final JButton btnUnduh = new JButton("Unduh");
    private final JSlider sliderVolume = new JSlider(0, 100, 45);
    private final JLabel lblOopLog = new JLabel(" ");
    private final EqualizerArtworkPanel artworkPanel = new EqualizerArtworkPanel();

    private final Timer progressTimer;
    private final Timer visualizerTimer;

    public SpotifyPlayerPanel(KatalogService service, PlayerStateListener listener) {
        this.service = service;
        this.listener = listener;
        this.audioEngine = new AudioSynthEngine();

        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));

        add(buatTopBar(), BorderLayout.NORTH);
        add(buatCenterPlayer(), BorderLayout.CENTER);
        add(buatOopLogBox(), BorderLayout.SOUTH);

        // Timer detik untuk progress bar seperti Spotify
        progressTimer = new Timer(1000, e -> {
            if (playing && currentMedia != null) {
                if (elapsedSeconds < totalSeconds) {
                    elapsedSeconds++;
                    sinkronkanProgressUI();
                    notifyState();
                } else {
                    nextTrack();
                }
            }
        });

        // Timer animasi equalizer visualizer (60ms)
        visualizerTimer = new Timer(65, e -> artworkPanel.tick(playing));
        visualizerTimer.start();
    }

    private JPanel buatTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JButton btnBack = new JButton("< Beranda");
        btnBack.setBackground(CARD_DARK);
        btnBack.setForeground(TEXT_WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnBack.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> listener.onBackToHome());

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel sub = new JLabel("SEDANG DIPUTAR", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.BOLD, 10));
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblTipeHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTipeHeader.setForeground(LIME_SPOTIFY);
        lblTipeHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(sub);
        center.add(lblTipeHeader);

        btnUnduh.setBackground(CARD_DARK);
        btnUnduh.setForeground(TEXT_WHITE);
        btnUnduh.setFocusPainted(false);
        btnUnduh.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnUnduh.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        btnUnduh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnUnduh.addActionListener(e -> {
            if (currentMedia != null) {
                listener.onRequestDownload(currentMedia);
            }
        });

        top.add(btnBack, BorderLayout.WEST);
        top.add(center, BorderLayout.CENTER);
        top.add(btnUnduh, BorderLayout.EAST);
        return top;
    }

    private JPanel buatCenterPlayer() {
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        artworkPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        artworkPanel.setPreferredSize(new Dimension(380, 210));
        artworkPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        // Judul & Kreator
        JPanel infoWrap = new JPanel();
        infoWrap.setOpaque(false);
        infoWrap.setLayout(new BoxLayout(infoWrap, BoxLayout.Y_AXIS));
        infoWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblJudul.setForeground(TEXT_WHITE);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSubJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubJudul.setForeground(TEXT_MUTED);
        lblSubJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoWrap.add(lblJudul);
        infoWrap.add(Box.createVerticalStrut(3));
        infoWrap.add(lblSubJudul);

        // Progress Slider + Waktu
        JPanel progressWrap = new JPanel(new BorderLayout(0, 2));
        progressWrap.setOpaque(false);
        progressWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        sliderProgress.setOpaque(false);
        sliderProgress.setForeground(LIME_SPOTIFY);
        sliderProgress.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sliderProgress.addChangeListener(e -> {
            if (!updatingSlider && currentMedia != null) {
                elapsedSeconds = sliderProgress.getValue();
                lblElapsed.setText(formatWaktu(elapsedSeconds));
                notifyState();
            }
        });

        JPanel timeRow = new JPanel(new BorderLayout());
        timeRow.setOpaque(false);
        lblElapsed.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblElapsed.setForeground(TEXT_MUTED);
        lblTotal.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblTotal.setForeground(TEXT_MUTED);
        timeRow.add(lblElapsed, BorderLayout.WEST);
        timeRow.add(lblTotal, BorderLayout.EAST);

        progressWrap.add(sliderProgress, BorderLayout.CENTER);
        progressWrap.add(timeRow, BorderLayout.SOUTH);

        // Tombol Kontrol Utama ala Spotify: Prev | -15s | PLAY/PAUSE | +15s | Next
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        controls.setOpaque(false);
        controls.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JButton btnPrev = buatTombolKontrol("|<", CARD_DARK, TEXT_WHITE, 12);
        btnPrev.setToolTipText("Media sebelumnya");
        btnPrev.addActionListener(e -> prevTrack());

        JButton btnRew = buatTombolKontrol("-15s", CARD_DARK, TEXT_WHITE, 11);
        btnRew.addActionListener(e -> seekBy(-15));

        btnPlayPause.setBackground(LIME_SPOTIFY);
        btnPlayPause.setForeground(BG_DARK);
        btnPlayPause.setFocusPainted(false);
        btnPlayPause.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPlayPause.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        btnPlayPause.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPlayPause.addActionListener(e -> togglePlayPause());

        JButton btnFwd = buatTombolKontrol("+15s", CARD_DARK, TEXT_WHITE, 11);
        btnFwd.addActionListener(e -> seekBy(15));

        JButton btnNext = buatTombolKontrol(">|", CARD_DARK, TEXT_WHITE, 12);
        btnNext.setToolTipText("Media berikutnya");
        btnNext.addActionListener(e -> nextTrack());

        controls.add(btnPrev);
        controls.add(btnRew);
        controls.add(btnPlayPause);
        controls.add(btnFwd);
        controls.add(btnNext);

        // Baris sekunder: Stop (berhenti) + Volume + Mute
        JPanel secondary = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        secondary.setOpaque(false);
        secondary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JButton btnStop = buatTombolKontrol("Stop", new Color(88, 38, 38), Color.WHITE, 11);
        btnStop.setToolTipText("Panggil Dapat_Diputar.berhenti() & reset ke 00:00");
        btnStop.addActionListener(e -> stopPlayback());

        btnMute.setBackground(CARD_DARK);
        btnMute.setForeground(TEXT_WHITE);
        btnMute.setFocusPainted(false);
        btnMute.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnMute.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btnMute.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMute.addActionListener(e -> {
            boolean mutedNow = !audioEngine.isMuted();
            audioEngine.setMuted(mutedNow);
            btnMute.setText(mutedNow ? "Suara: MUTE" : "Suara: ON");
        });

        sliderVolume.setOpaque(false);
        sliderVolume.setPreferredSize(new Dimension(110, 24));
        sliderVolume.setToolTipText("Volume Audio");
        sliderVolume.addChangeListener(e -> audioEngine.setVolume(sliderVolume.getValue() / 100f));

        secondary.add(btnStop);
        secondary.add(btnMute);
        secondary.add(sliderVolume);

        body.add(Box.createVerticalStrut(8));
        body.add(artworkPanel);
        body.add(Box.createVerticalStrut(14));
        body.add(infoWrap);
        body.add(Box.createVerticalStrut(10));
        body.add(progressWrap);
        body.add(Box.createVerticalStrut(6));
        body.add(controls);
        body.add(Box.createVerticalStrut(4));
        body.add(secondary);
        return body;
    }

    private JPanel buatOopLogBox() {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(CARD_DARK);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 56, 46)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        JLabel title = new JLabel("Log Interface Dapat_Diputar:");
        title.setFont(new Font("SansSerif", Font.BOLD, 10));
        title.setForeground(LIME_SPOTIFY);

        lblOopLog.setFont(new Font("Monospaced", Font.PLAIN, 11));
        lblOopLog.setForeground(TEXT_WHITE);
        lblOopLog.setText(lastOopLog);

        box.add(title, BorderLayout.NORTH);
        box.add(lblOopLog, BorderLayout.CENTER);
        return box;
    }

    /**
     * Memuat dan langsung memutar media yang dipilih (Polymorphism + Interface Dapat_Diputar).
     */
    public void playMedia(Media_Digital media) {
        if (media == null) {
            return;
        }
        if (currentMedia != null && playing) {
            service.hentikanPutar(currentMedia);
        }

        this.currentMedia = media;
        this.totalSeconds = service.getDurasiDetik(media);
        this.elapsedSeconds = 0;

        String log = service.mulaiPutar(media);
        this.lastOopLog = "[putar()] " + log;

        this.playing = (media instanceof Dapat_Diputar);
        if (playing) {
            progressTimer.start();
            audioEngine.start(media);
        } else {
            progressTimer.stop();
            audioEngine.stop();
        }

        perbaruiTampilanMedia();
        notifyState();
    }

    public void togglePlayPause() {
        if (currentMedia == null) {
            List<Media_Digital> daftar = service.getDaftar();
            if (!daftar.isEmpty()) {
                playMedia(daftar.get(0));
            }
            return;
        }
        if (playing) {
            playing = false;
            progressTimer.stop();
            audioEngine.stop();
            String log = service.hentikanPutar(currentMedia);
            lastOopLog = "[berhenti() / Pause] " + log;
        } else {
            playing = true;
            progressTimer.start();
            audioEngine.start(currentMedia);
            String log = service.mulaiPutar(currentMedia);
            lastOopLog = "[putar() / Resume] " + log;
        }
        perbaruiTampilanMedia();
        notifyState();
    }

    public void stopPlayback() {
        if (currentMedia == null) {
            return;
        }
        playing = false;
        progressTimer.stop();
        audioEngine.stop();
        elapsedSeconds = 0;
        String log = service.hentikanPutar(currentMedia);
        lastOopLog = "[berhenti() / Stop] " + log;
        perbaruiTampilanMedia();
        notifyState();
    }

    public void shutdown() {
        playing = false;
        progressTimer.stop();
        visualizerTimer.stop();
        audioEngine.stop();
    }

    private void seekBy(int deltaSeconds) {
        if (currentMedia == null) {
            return;
        }
        elapsedSeconds = Math.max(0, Math.min(totalSeconds, elapsedSeconds + deltaSeconds));
        sinkronkanProgressUI();
        notifyState();
    }

    private void nextTrack() {
        List<Media_Digital> daftar = service.getDaftar();
        if (daftar.isEmpty()) {
            return;
        }
        int idx = currentMedia == null ? -1 : daftar.indexOf(currentMedia);
        int nextIdx = (idx + 1) % daftar.size();
        playMedia(daftar.get(nextIdx));
    }

    private void prevTrack() {
        List<Media_Digital> daftar = service.getDaftar();
        if (daftar.isEmpty()) {
            return;
        }
        int idx = currentMedia == null ? 0 : daftar.indexOf(currentMedia);
        int prevIdx = (idx - 1 + daftar.size()) % daftar.size();
        playMedia(daftar.get(prevIdx));
    }

    private void perbaruiTampilanMedia() {
        if (currentMedia == null) {
            lblTipeHeader.setText("TIDAK ADA MEDIA");
            lblJudul.setText("Belum ada media diputar");
            lblSubJudul.setText("Klik tombol Putar pada salah satu kartu media");
            btnPlayPause.setText("PUTAR");
            return;
        }

        String tipe = currentMedia.getClass().getSimpleName().toUpperCase();
        lblTipeHeader.setText(tipe + " • Dapat_Diputar");
        lblJudul.setText(currentMedia.getJudul());
        lblSubJudul.setText(currentMedia.getPembuat() + "  •  " + currentMedia.getFormat()
                + "  •  " + currentMedia.getSize() + " MB");
        btnPlayPause.setText(playing ? "JEDA" : "PUTAR");
        btnUnduh.setText((currentMedia instanceof Dapat_Diunduh) ? "Unduh" : "Stream");
        lblOopLog.setText(lastOopLog);
        artworkPanel.setMedia(currentMedia);

        sinkronkanProgressUI();
    }

    private void sinkronkanProgressUI() {
        updatingSlider = true;
        sliderProgress.setMaximum(totalSeconds);
        sliderProgress.setValue(elapsedSeconds);
        lblElapsed.setText(formatWaktu(elapsedSeconds));
        lblTotal.setText(formatWaktu(totalSeconds));
        updatingSlider = false;
    }

    private void notifyState() {
        if (listener != null) {
            listener.onStateChanged(currentMedia, playing, elapsedSeconds, totalSeconds, lastOopLog);
        }
    }

    private JButton buatTombolKontrol(String teks, Color bg, Color fg, int fontSize) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static String formatWaktu(int detikTotal) {
        int jam = detikTotal / 3600;
        int menit = (detikTotal % 3600) / 60;
        int detik = detikTotal % 60;
        if (jam > 0) {
            return String.format("%d:%02d:%02d", jam, menit, detik);
        }
        return String.format("%02d:%02d", menit, detik);
    }

    /**
     * Panel artwork bergaya Spotify dengan animasi bar equalizer real-time.
     */
    private static class EqualizerArtworkPanel extends JPanel {
        private final float[] bars = new float[18];
        private final Random random = new Random();
        private Media_Digital media;

        EqualizerArtworkPanel() {
            setOpaque(false);
            for (int i = 0; i < bars.length; i++) {
                bars[i] = 0.15f;
            }
        }

        void setMedia(Media_Digital media) {
            this.media = media;
            repaint();
        }

        void tick(boolean active) {
            for (int i = 0; i < bars.length; i++) {
                float target = active ? (0.20f + random.nextFloat() * 0.78f) : 0.12f;
                bars[i] = bars[i] * 0.55f + target * 0.45f;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Gradien berbeda untuk tiap subclass Media_Digital
            Color c1 = OLIVE_ACCENT;
            Color c2 = new Color(28, 32, 24);
            String labelTipe = "TOKO MEDIA DIGITAL";
            String subInfo = "Siap memutar media";

            if (media instanceof Film) {
                Film f = (Film) media;
                c1 = new Color(64, 78, 38);
                c2 = new Color(24, 28, 22);
                labelTipe = "FILM  •  " + f.getResolusi();
                subInfo = f.getGenre() + " • Rating " + f.getRating();
            } else if (media instanceof Musik) {
                Musik m = (Musik) media;
                c1 = new Color(46, 86, 52);
                c2 = new Color(20, 32, 24);
                labelTipe = "MUSIK  •  " + m.getBitrate() + " kbps";
                subInfo = m.getArtis() + " • " + m.getGenre();
            } else if (media instanceof Animasi) {
                Animasi a = (Animasi) media;
                c1 = new Color(76, 88, 34);
                c2 = new Color(28, 30, 20);
                labelTipe = "ANIMASI  •  " + a.getJumlahEpisode() + " EPS";
                subInfo = a.getStudio() + " • " + a.getGenre();
            } else if (media instanceof Podcast) {
                Podcast p = (Podcast) media;
                c1 = new Color(56, 74, 62);
                c2 = new Color(22, 28, 26);
                labelTipe = "PODCAST  •  EPS " + p.getEpisode();
                subInfo = p.getHost() + " • " + p.getTopik();
            }

            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 24, 24);

            // Badge teks di bagian atas artwork
            g2.setColor(LIME_SPOTIFY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(labelTipe, 20, 34);

            g2.setColor(new Color(225, 230, 218));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(subInfo, 20, 54);

            // Equalizer bars di bagian bawah artwork
            int padX = 22;
            int maxBarH = h - 92;
            int baseY = h - 20;
            int totalBarArea = w - (padX * 2);
            int gap = 6;
            int barW = Math.max(6, (totalBarArea - gap * (bars.length - 1)) / bars.length);

            for (int i = 0; i < bars.length; i++) {
                int barH = Math.max(8, (int) (bars[i] * maxBarH));
                int x = padX + i * (barW + gap);
                int y = baseY - barH;
                g2.setColor(i % 3 == 0 ? LIME_SPOTIFY : new Color(165, 190, 95, 210));
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
            }

            g2.dispose();
        }
    }
}
