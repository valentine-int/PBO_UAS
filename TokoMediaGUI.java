import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Antarmuka GUI interaktif untuk Toko Media Digital berbasis Java Swing.
 * Menerapkan konsep PBO:
 * - Inheritance (extends JFrame)
 * - Composition (memiliki KatalogService, MediaCardPanel, TambahMediaDialog, SpotifyPlayerPanel)
 * - Interface & Polymorphism (MediaCardPanel.MediaActionListener, SpotifyPlayerPanel.PlayerStateListener & Media_Digital)
 * - Encapsulation & Collection melalui KatalogService
 */
public class TokoMediaGUI extends JFrame
        implements MediaCardPanel.MediaActionListener, SpotifyPlayerPanel.PlayerStateListener {

    // Palet warna mengikuti referensi (soft off-white, dark olive, lime accent, charcoal banner)
    private static final Color BG_PAGE = new Color(245, 246, 242);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(230, 232, 224);
    private static final Color OLIVE_DARK = new Color(63, 77, 38);
    private static final Color LIME_ACCENT = new Color(196, 214, 0);
    private static final Color HERO_DARK = new Color(30, 31, 27);
    private static final Color TEXT_PRIMARY = new Color(28, 32, 25);
    private static final Color TEXT_MUTED = new Color(118, 124, 113);

    private static final String[] KATEGORI = { "Semua", "Film", "Musik", "Animasi", "Podcast" };

    private final KatalogService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);

    // Komponen tab Beranda
    private final JTextField tfCari = new JTextField();
    private final JPanel listMediaContainer = new JPanel();
    private final JLabel lblJumlahMedia = new JLabel();
    private final JLabel lblStatusBar = new JLabel("Siap. Klik Putar, Unduh, Beli, atau Hapus pada kartu media.");
    private final Map<String, JButton> tombolFilter = new HashMap<>();
    private String filterAktif = "Semua";

    // Komponen tab Transaksi
    private final JPanel listTransaksiContainer = new JPanel();
    private final JLabel lblRingkasanTransaksi = new JLabel();

    // Komponen navigasi bawah & Spotify Player
    private final Map<String, JButton> tombolNav = new HashMap<>();
    private final SpotifyPlayerPanel playerPanel;
    private final JPanel miniPlayerBar = new JPanel(new BorderLayout(8, 4));
    private final JLabel lblMiniJudul = new JLabel("Tidak ada media diputar");
    private final JLabel lblMiniWaktu = new JLabel("00:00 / 00:00");
    private final JProgressBar miniProgress = new JProgressBar(0, 100);
    private final JButton btnMiniPlay = new JButton("Putar");
    private String tabAktif = "BERANDA";

    public TokoMediaGUI() {
        super("Toko Media Digital - PBO GUI");
        this.service = new KatalogService(Main.FILE_JSON);
        this.playerPanel = new SpotifyPlayerPanel(service, this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 820);
        setMinimumSize(new Dimension(430, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_PAGE);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                playerPanel.shutdown();
            }
        });

        add(buatHeader(), BorderLayout.NORTH);

        mainContentPanel.setBackground(BG_PAGE);
        mainContentPanel.add(buatTabBeranda(), "BERANDA");
        mainContentPanel.add(playerPanel, "PLAYER");
        mainContentPanel.add(buatTabTransaksi(), "TRANSAKSI");
        mainContentPanel.add(buatTabInfoOOP(), "INFO_OOP");
        add(mainContentPanel, BorderLayout.CENTER);

        JPanel southContainer = new JPanel(new BorderLayout());
        southContainer.setBackground(BG_PAGE);
        southContainer.add(buatMiniPlayerBar(), BorderLayout.NORTH);
        southContainer.add(buatBottomNav(), BorderLayout.SOUTH);
        add(southContainer, BorderLayout.SOUTH);

        pilihTab("BERANDA");
        muatUlangDaftarMedia();
        muatUlangTransaksi();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(BG_PAGE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 10, 16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Halo, Pengguna");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Toko Media Digital • Praktikum PBO");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        left.add(title);
        left.add(subtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        JButton btnReload = buatTombolBulat("Muat JSON", CARD_WHITE, TEXT_PRIMARY);
        btnReload.addActionListener(e -> {
            service.muatData();
            muatUlangDaftarMedia();
            tampilkanStatus("Data dimuat ulang dari " + Main.FILE_JSON + " (" + service.getDaftar().size() + " media).");
        });

        right.add(btnReload);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buatTabBeranda() {
        JPanel beranda = new JPanel(new BorderLayout(0, 10));
        beranda.setBackground(BG_PAGE);
        beranda.setBorder(BorderFactory.createEmptyBorder(0, 16, 8, 16));

        // Panel atas: Search bar + Hero Banner + Quick Actions + Filter Pills
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        topSection.add(buatSearchBar());
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(buatHeroBanner());
        topSection.add(Box.createVerticalStrut(12));
        topSection.add(buatQuickActions());
        topSection.add(Box.createVerticalStrut(14));
        topSection.add(buatSectionHeaderDanFilter());

        // Daftar media scrollable
        listMediaContainer.setBackground(BG_PAGE);
        listMediaContainer.setLayout(new BoxLayout(listMediaContainer, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listMediaContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Status bar ringkas untuk menampilkan output aksi OOP
        JPanel statusWrap = new JPanel(new BorderLayout());
        statusWrap.setBackground(new Color(236, 239, 228));
        statusWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        lblStatusBar.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblStatusBar.setForeground(OLIVE_DARK);
        statusWrap.add(lblStatusBar, BorderLayout.CENTER);

        beranda.add(topSection, BorderLayout.NORTH);
        beranda.add(scroll, BorderLayout.CENTER);
        beranda.add(statusWrap, BorderLayout.SOUTH);
        return beranda;
    }

    private JPanel buatSearchBar() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        tfCari.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tfCari.setBackground(CARD_WHITE);
        tfCari.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tfCari.setToolTipText("Cari judul atau pembuat media (Enter untuk mencari)");
        tfCari.addActionListener(e -> muatUlangDaftarMedia());

        JButton btnCari = new JButton("Cari");
        btnCari.setBackground(OLIVE_DARK);
        btnCari.setForeground(Color.WHITE);
        btnCari.setFocusPainted(false);
        btnCari.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCari.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnCari.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCari.addActionListener(e -> muatUlangDaftarMedia());

        panel.add(tfCari, BorderLayout.CENTER);
        panel.add(btnCari, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatHeroBanner() {
        JPanel banner = new RoundedPanel(20, HERO_DARK, HERO_DARK);
        banner.setLayout(new BorderLayout(10, 6));
        banner.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Putar, Unduh & Beli");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel desc = new JLabel("<html>Kelola Film, Musik, Animasi & Podcast<br>berbasis Polymorphism & Interface PBO.</html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        desc.setForeground(new Color(205, 208, 198));

        textWrap.add(title);
        textWrap.add(Box.createVerticalStrut(4));
        textWrap.add(desc);

        JButton btnCta = new JButton("Tambah Media");
        btnCta.setBackground(LIME_ACCENT);
        btnCta.setForeground(HERO_DARK);
        btnCta.setFocusPainted(false);
        btnCta.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCta.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btnCta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCta.addActionListener(e -> bukaDialogTambahMedia());

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        btnWrap.setOpaque(false);
        btnWrap.add(btnCta);

        banner.add(textWrap, BorderLayout.CENTER);
        banner.add(btnWrap, BorderLayout.SOUTH);
        return banner;
    }

    private JPanel buatQuickActions() {
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        row.add(buatKartuAksiCepat("Beli Cepat", "Transaksi baru", () -> beliCepat()));
        row.add(buatKartuAksiCepat("Tambah", "Objek baru", () -> bukaDialogTambahMedia()));
        row.add(buatKartuAksiCepat("Riwayat", "Lihat transaksi", () -> pilihTab("TRANSAKSI")));

        return row;
    }

    private JPanel buatKartuAksiCepat(String judul, String sub, Runnable aksi) {
        JPanel card = new RoundedPanel(16, CARD_WHITE, BORDER_SOFT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel l1 = new JLabel(judul);
        l1.setFont(new Font("SansSerif", Font.BOLD, 12));
        l1.setForeground(TEXT_PRIMARY);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l2 = new JLabel(sub);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        l2.setForeground(TEXT_MUTED);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(l1);
        card.add(Box.createVerticalStrut(3));
        card.add(l2);
        card.add(Box.createVerticalGlue());

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                aksi.run();
            }
        });
        return card;
    }

    private JPanel buatSectionHeaderDanFilter() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel judul = new JLabel("Katalog Media Digital");
        judul.setFont(new Font("SansSerif", Font.BOLD, 15));
        judul.setForeground(TEXT_PRIMARY);

        lblJumlahMedia.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJumlahMedia.setForeground(TEXT_MUTED);

        titleRow.add(judul, BorderLayout.WEST);
        titleRow.add(lblJumlahMedia, BorderLayout.EAST);

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pillRow.setOpaque(false);

        for (String kat : KATEGORI) {
            JButton pill = new JButton(kat);
            pill.setFocusPainted(false);
            pill.setFont(new Font("SansSerif", Font.BOLD, 11));
            pill.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            pill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pill.addActionListener(e -> {
                filterAktif = kat;
                perbaruiStyleFilter();
                muatUlangDaftarMedia();
            });
            tombolFilter.put(kat, pill);
            pillRow.add(pill);
        }
        perbaruiStyleFilter();

        wrap.add(titleRow);
        wrap.add(pillRow);
        return wrap;
    }

    private void perbaruiStyleFilter() {
        for (Map.Entry<String, JButton> entry : tombolFilter.entrySet()) {
            boolean aktif = entry.getKey().equals(filterAktif);
            JButton btn = entry.getValue();
            btn.setBackground(aktif ? OLIVE_DARK : CARD_WHITE);
            btn.setForeground(aktif ? Color.WHITE : TEXT_PRIMARY);
        }
    }

    private JPanel buatTabTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_PAGE);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));

        JPanel summary = new RoundedPanel(18, HERO_DARK, HERO_DARK);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel judul = new JLabel("Riwayat Transaksi");
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        judul.setForeground(Color.WHITE);

        lblRingkasanTransaksi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblRingkasanTransaksi.setForeground(LIME_ACCENT);

        summary.add(judul);
        summary.add(Box.createVerticalStrut(6));
        summary.add(lblRingkasanTransaksi);

        listTransaksiContainer.setBackground(BG_PAGE);
        listTransaksiContainer.setLayout(new BoxLayout(listTransaksiContainer, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(listTransaksiContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PAGE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabInfoOOP() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_PAGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 16, 12, 16));

        panel.add(buatKartuInfoOOP("1. Abstract Class & Inheritance",
                "Media_Digital (abstract) -> Video (abstract) -> Film, Animasi\n"
                        + "Media_Digital (abstract) -> Audio (abstract) -> Musik, Podcast"));
        panel.add(Box.createVerticalStrut(10));

        panel.add(buatKartuInfoOOP("2. Interface",
                "• Dapat_Diputar: diimplementasikan Video & Audio (semua media bisa diputar)\n"
                        + "• Dapat_Diunduh: hanya diimplementasikan Film & Musik\n"
                        + "• Animasi & Podcast bersifat Streaming Only"));
        panel.add(Box.createVerticalStrut(10));

        panel.add(buatKartuInfoOOP("3. Polymorphism (Override hitungHarga)",
                "• Film: +20% jika rating >= 4.5\n"
                        + "• Musik: +10% royalti artis\n"
                        + "• Animasi: harga × episode (diskon 20% jika > 10 eps)\n"
                        + "• Podcast: diskon 20%"));
        panel.add(Box.createVerticalStrut(10));

        panel.add(buatKartuInfoOOP("4. Encapsulation, Collection & Exception Handling",
                "• KatalogService mengenkapsulasi ArrayList, HashMap katalog, & HashMap per jenis\n"
                        + "• Constructor Overloading pada Transaksi (default 'Tunai')\n"
                        + "• Try-catch NumberFormatException & IllegalArgumentException pada form Tambah Media"));

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_PAGE);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_PAGE);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buatKartuInfoOOP(String judul, String isi) {
        JPanel card = new RoundedPanel(16, CARD_WHITE, BORDER_SOFT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(new Font("SansSerif", Font.BOLD, 13));
        lJudul.setForeground(OLIVE_DARK);

        JLabel lIsi = new JLabel("<html>" + isi.replace("\n", "<br>") + "</html>");
        lIsi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lIsi.setForeground(TEXT_PRIMARY);

        card.add(lJudul);
        card.add(Box.createVerticalStrut(6));
        card.add(lIsi);
        return card;
    }

    private JPanel buatMiniPlayerBar() {
        miniPlayerBar.setBackground(HERO_DARK);
        miniPlayerBar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        miniPlayerBar.setVisible(false);
        miniPlayerBar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        lblMiniJudul.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblMiniJudul.setForeground(Color.WHITE);

        lblMiniWaktu.setFont(new Font("Monospaced", Font.PLAIN, 10));
        lblMiniWaktu.setForeground(new Color(185, 190, 178));

        info.add(lblMiniJudul);
        info.add(lblMiniWaktu);
        info.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pilihTab("PLAYER");
            }
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);

        btnMiniPlay.setBackground(LIME_ACCENT);
        btnMiniPlay.setForeground(HERO_DARK);
        btnMiniPlay.setFocusPainted(false);
        btnMiniPlay.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnMiniPlay.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btnMiniPlay.addActionListener(e -> playerPanel.togglePlayPause());

        JButton btnMiniOpen = new JButton("Buka");
        btnMiniOpen.setBackground(new Color(52, 56, 46));
        btnMiniOpen.setForeground(Color.WHITE);
        btnMiniOpen.setFocusPainted(false);
        btnMiniOpen.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnMiniOpen.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btnMiniOpen.addActionListener(e -> pilihTab("PLAYER"));

        btns.add(btnMiniPlay);
        btns.add(btnMiniOpen);

        miniProgress.setPreferredSize(new Dimension(100, 4));
        miniProgress.setForeground(LIME_ACCENT);
        miniProgress.setBackground(new Color(58, 62, 52));
        miniProgress.setBorderPainted(false);

        miniPlayerBar.add(info, BorderLayout.CENTER);
        miniPlayerBar.add(btns, BorderLayout.EAST);
        miniPlayerBar.add(miniProgress, BorderLayout.SOUTH);
        return miniPlayerBar;
    }

    private JPanel buatBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, 4, 6, 0));
        nav.setBackground(CARD_WHITE);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SOFT),
                BorderFactory.createEmptyBorder(8, 12, 10, 12)));

        nav.add(buatTombolNav("Beranda", "BERANDA"));
        nav.add(buatTombolNav("Player", "PLAYER"));
        nav.add(buatTombolNav("Transaksi", "TRANSAKSI"));
        nav.add(buatTombolNav("Info OOP", "INFO_OOP"));
        return nav;
    }

    private JButton buatTombolNav(String label, String key) {
        JButton btn = new JButton(label);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> pilihTab(key));
        tombolNav.put(key, btn);
        return btn;
    }

    private void pilihTab(String key) {
        tabAktif = key;
        cardLayout.show(mainContentPanel, key);
        for (Map.Entry<String, JButton> entry : tombolNav.entrySet()) {
            boolean aktif = entry.getKey().equals(key);
            JButton btn = entry.getValue();
            btn.setBackground(aktif ? OLIVE_DARK : CARD_WHITE);
            btn.setForeground(aktif ? Color.WHITE : TEXT_MUTED);
        }
        if ("TRANSAKSI".equals(key)) {
            muatUlangTransaksi();
        }
        // Sembunyikan mini-player saat berada di tab Player penuh
        miniPlayerBar.setVisible(!"PLAYER".equals(key) && !"Tidak ada media diputar".equals(lblMiniJudul.getText()));
    }

    private void muatUlangDaftarMedia() {
        listMediaContainer.removeAll();
        List<Media_Digital> hasil = service.cariMedia(tfCari.getText(), filterAktif);
        lblJumlahMedia.setText(hasil.size() + " media");

        if (hasil.isEmpty()) {
            JLabel kosong = new JLabel("Media tidak ditemukan untuk filter/pencarian ini.");
            kosong.setFont(new Font("SansSerif", Font.ITALIC, 12));
            kosong.setForeground(TEXT_MUTED);
            kosong.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
            listMediaContainer.add(kosong);
        } else {
            for (Media_Digital media : hasil) {
                listMediaContainer.add(new MediaCardPanel(media, this));
                listMediaContainer.add(Box.createVerticalStrut(10));
            }
        }

        listMediaContainer.revalidate();
        listMediaContainer.repaint();
    }

    private void muatUlangTransaksi() {
        listTransaksiContainer.removeAll();
        List<Transaksi> riwayat = service.getRiwayat();
        lblRingkasanTransaksi.setText("Jumlah transaksi: " + riwayat.size()
                + "  •  Total pendapatan: Rp" + String.format("%,.0f", service.getTotalPendapatan()));

        if (riwayat.isEmpty()) {
            JLabel kosong = new JLabel("Belum ada transaksi. Silakan beli media dari tab Beranda.");
            kosong.setFont(new Font("SansSerif", Font.ITALIC, 12));
            kosong.setForeground(TEXT_MUTED);
            kosong.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
            listTransaksiContainer.add(kosong);
        } else {
            for (Transaksi t : riwayat) {
                JPanel card = new RoundedPanel(16, CARD_WHITE, BORDER_SOFT);
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

                JLabel l1 = new JLabel(t.getIdTransaksi() + "  •  " + t.getTanggal());
                l1.setFont(new Font("SansSerif", Font.BOLD, 12));
                l1.setForeground(OLIVE_DARK);

                JLabel l2 = new JLabel(t.getMedia().getJudul() + " (" + t.getMedia().getPembuat() + ")");
                l2.setFont(new Font("SansSerif", Font.BOLD, 14));
                l2.setForeground(TEXT_PRIMARY);

                JLabel l3 = new JLabel("Metode: " + t.getMetodePembayaran()
                        + "  •  Total: Rp" + String.format("%,.0f", t.getTotal()));
                l3.setFont(new Font("SansSerif", Font.PLAIN, 12));
                l3.setForeground(TEXT_MUTED);

                card.add(l1);
                card.add(Box.createVerticalStrut(3));
                card.add(l2);
                card.add(Box.createVerticalStrut(3));
                card.add(l3);

                listTransaksiContainer.add(card);
                listTransaksiContainer.add(Box.createVerticalStrut(10));
            }
        }

        listTransaksiContainer.revalidate();
        listTransaksiContainer.repaint();
    }

    private void bukaDialogTambahMedia() {
        TambahMediaDialog dialog = new TambahMediaDialog(this);
        dialog.setVisible(true);
        Media_Digital baru = dialog.getHasilMedia();
        if (baru != null) {
            service.tambahMedia(baru);
            muatUlangDaftarMedia();
            tampilkanStatus("Berhasil menambahkan " + baru.getClass().getSimpleName() + ": \"" + baru.getJudul() + "\".");
        }
    }

    private void beliCepat() {
        List<Media_Digital> daftar = service.getDaftar();
        if (daftar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Daftar media kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] opsi = new String[daftar.size()];
        for (int i = 0; i < daftar.size(); i++) {
            Media_Digital m = daftar.get(i);
            opsi[i] = (i + 1) + ". " + m.getJudul() + " (" + m.getClass().getSimpleName() + ")";
        }
        JComboBox<String> cb = new JComboBox<>(opsi);
        int res = JOptionPane.showConfirmDialog(this, cb, "Pilih Media untuk Dibeli", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION && cb.getSelectedIndex() >= 0) {
            onBeli(daftar.get(cb.getSelectedIndex()));
        }
    }

    // Implementasi Interface MediaCardPanel.MediaActionListener
    @Override
    public void onPutar(Media_Digital media) {
        playerPanel.playMedia(media);
        pilihTab("PLAYER");
    }

    // Implementasi Interface SpotifyPlayerPanel.PlayerStateListener
    @Override
    public void onStateChanged(Media_Digital currentMedia, boolean isPlaying, int elapsedSec, int totalSec, String oopLog) {
        tampilkanStatus(oopLog);
        if (currentMedia != null) {
            lblMiniJudul.setText(currentMedia.getJudul() + " • " + currentMedia.getPembuat());
            lblMiniWaktu.setText(SpotifyPlayerPanel.formatWaktu(elapsedSec)
                    + " / " + SpotifyPlayerPanel.formatWaktu(totalSec)
                    + (isPlaying ? "  [Memutar]" : "  [Jeda]"));
            miniProgress.setMaximum(Math.max(1, totalSec));
            miniProgress.setValue(elapsedSec);
            btnMiniPlay.setText(isPlaying ? "Jeda" : "Putar");
            miniPlayerBar.setVisible(!"PLAYER".equals(tabAktif));
        }
    }

    @Override
    public void onBackToHome() {
        pilihTab("BERANDA");
    }

    @Override
    public void onRequestDownload(Media_Digital media) {
        onUnduh(media);
    }

    @Override
    public void onUnduh(Media_Digital media) {
        String hasil = service.unduhMedia(media);
        tampilkanStatus(hasil);
        int tipePesan = (media instanceof Dapat_Diunduh)
                ? JOptionPane.INFORMATION_MESSAGE
                : JOptionPane.WARNING_MESSAGE;
        JOptionPane.showMessageDialog(this, hasil, "Interface Dapat_Diunduh", tipePesan);
    }

    @Override
    public void onBeli(Media_Digital media) {
        String metode = JOptionPane.showInputDialog(this,
                "Beli \"" + media.getJudul() + "\" seharga Rp" + String.format("%,.0f", media.hitungHarga())
                        + "\nMasukkan metode pembayaran (kosongkan = Tunai):",
                "Pembelian Media", JOptionPane.QUESTION_MESSAGE);
        if (metode == null) {
            return; // batal
        }
        Transaksi trx = service.beliMedia(media, metode);
        muatUlangTransaksi();
        String ringkas = "Transaksi " + trx.getIdTransaksi() + " berhasil! Total: Rp"
                + String.format("%,.0f", trx.getTotal()) + " (" + trx.getMetodePembayaran() + ")";
        tampilkanStatus(ringkas);
        JOptionPane.showMessageDialog(this,
                "ID Transaksi : " + trx.getIdTransaksi()
                        + "\nTanggal      : " + trx.getTanggal()
                        + "\nMedia        : " + trx.getMedia().getJudul()
                        + "\nMetode       : " + trx.getMetodePembayaran()
                        + "\nTotal        : Rp" + String.format("%,.0f", trx.getTotal()),
                "Transaksi Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onHapus(Media_Digital media) {
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus media \"" + media.getJudul() + "\" dari katalog dan media.json?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            service.hapusMedia(media);
            muatUlangDaftarMedia();
            tampilkanStatus("Media \"" + media.getJudul() + "\" berhasil dihapus.");
        }
    }

    private void tampilkanStatus(String teks) {
        lblStatusBar.setText(teks);
    }

    private JButton buatTombolBulat(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Inner class helper untuk panel bersudut melengkung
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            TokoMediaGUI gui = new TokoMediaGUI();
            gui.setVisible(true);
        });
    }
}
