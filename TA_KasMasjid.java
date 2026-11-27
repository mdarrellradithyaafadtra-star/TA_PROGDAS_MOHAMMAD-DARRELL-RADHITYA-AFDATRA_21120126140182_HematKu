import java.awt.BorderLayout;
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
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

class AkunPengurus {
    private final String username;
    private final String password;
    private final String namaPengurus;

    public AkunPengurus(String username, String password, String namaPengurus) {
        this.username = username;
        this.password = password;
        this.namaPengurus = namaPengurus;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaPengurus() {
        return namaPengurus;
    }

    public boolean autentikasi(String inputUser, String inputPass) {
        return username.equals(inputUser) && password.equals(inputPass);
    }
}

class Transaksi {
    private final String id;
    private final String tanggal;
    private final String bulan;
    private final String kategori;
    private final String keterangan;
    private final double nominal;

    public Transaksi(String id, String tanggal, String bulan, String kategori, String keterangan, double nominal) {
        this.id = id;
        this.tanggal = tanggal;
        this.bulan = bulan;
        this.kategori = kategori;
        this.keterangan = keterangan;
        this.nominal = nominal;
    }

    public String getId() {
        return id;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getBulan() {
        return bulan;
    }

    public String getKategori() {
        return kategori;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public double getNominal() {
        return nominal;
    }

    public String getJenis() {
        return "Transaksi";
    }

    public String formatNominalRupiah() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        return formatter.format(nominal);
    }
}

class KasMasuk extends Transaksi {
    public KasMasuk(String id, String tanggal, String bulan, String kategori, String keterangan, double nominal) {
        super(id, tanggal, bulan, kategori, keterangan, nominal);
    }

    @Override
    public String getJenis() {
        return "Uang Masuk";
    }
}

class KasKeluar extends Transaksi {
    public KasKeluar(String id, String tanggal, String bulan, String kategori, String keterangan, double nominal) {
        super(id, tanggal, bulan, kategori, keterangan, nominal);
    }

    @Override
    public String getJenis() {
        return "Uang Keluar";
    }
}

class ManajemenKas {
    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private int urutanId = 1;

    public static final String[] KATEGORI_MASUK = {
        "Infaq",
        "Shodaqoh",
        "Zakat",
        "Bantuan Pemerintah"
    };

    public static final String[] KATEGORI_KELUAR = {
        "Pengeluaran Rutin",
        "Pengeluaran Non Rutin"
    };

    public String generateId() {
        String id = String.format("TRX-%03d", urutanId);
        urutanId++;
        return id;
    }

    public void tambahTransaksi(Transaksi transaksi) {
        if (transaksi != null) {
            daftarTransaksi.add(transaksi);
        }
    }

    public boolean hapusTransaksiById(String id) {
        for (int i = 0; i < daftarTransaksi.size(); i++) {
            if (daftarTransaksi.get(i).getId().equals(id)) {
                daftarTransaksi.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Transaksi> getTransaksiByBulan(String bulan) {
        List<Transaksi> hasil = new ArrayList<>();
        boolean semuaBulan = (bulan == null || bulan.equalsIgnoreCase("Semua Bulan"));

        for (Transaksi trx : daftarTransaksi) {
            if (semuaBulan || trx.getBulan().equalsIgnoreCase(bulan)) {
                hasil.add(trx);
            }
        }
        return hasil;
    }

    public Map<String, Double> hitungRekapPerKategori(String bulan, boolean isUangMasuk) {
        Map<String, Double> rekap = new LinkedHashMap<>();
        String[] daftarKategori = isUangMasuk ? KATEGORI_MASUK : KATEGORI_KELUAR;

        for (String kat : daftarKategori) {
            rekap.put(kat, 0.0);
        }

        List<Transaksi> dataBulan = getTransaksiByBulan(bulan);
        for (Transaksi trx : dataBulan) {
            boolean cocokJenis = isUangMasuk ? (trx instanceof KasMasuk) : (trx instanceof KasKeluar);
            if (cocokJenis && rekap.containsKey(trx.getKategori())) {
                rekap.put(trx.getKategori(), rekap.get(trx.getKategori()) + trx.getNominal());
            }
        }
        return rekap;
    }

    public double hitungSubtotalMasuk(String bulan) {
        double total = 0.0;
        for (Transaksi trx : getTransaksiByBulan(bulan)) {
            if (trx instanceof KasMasuk) {
                total += trx.getNominal();
            }
        }
        return total;
    }

    public double hitungSubtotalKeluar(String bulan) {
        double total = 0.0;
        for (Transaksi trx : getTransaksiByBulan(bulan)) {
            if (trx instanceof KasKeluar) {
                total += trx.getNominal();
            }
        }
        return total;
    }

    public double hitungSaldoKas(String bulan) {
        return hitungSubtotalMasuk(bulan) - hitungSubtotalKeluar(bulan);
    }
}

class RoundedBorder extends AbstractBorder {
    private final Color warnaBorder;
    private final int radius;

    public RoundedBorder(Color warnaBorder, int radius) {
        this.warnaBorder = warnaBorder;
        this.radius = radius;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warnaBorder);
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2.dispose();
    }
}

class DialogLogin extends JDialog {
    private static final Color HIJAU_UTAMA = new Color(27, 79, 44);
    private static final Color HIJAU_AKSEN = new Color(26, 118, 66);
    private static final Color ABU_TEKS = new Color(110, 118, 114);
    private static final Color BORDER_HALUS = new Color(218, 224, 220);

    private boolean loginBerhasil = false;
    private AkunPengurus akunTerautentikasi;
    private final List<AkunPengurus> daftarAkun = new ArrayList<>();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private char echoAsli;
    private boolean passwordTerlihat = false;

    public DialogLogin(JFrame parent) {
        super(parent, "Masuk - Sistem Kas Masjid", true);
        setSize(450, 560);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        daftarAkun.add(new AkunPengurus("bendahara", "dkm123", "Bendahara DKM"));
        daftarAkun.add(new AkunPengurus("admin", "admin123", "Admin Pengurus"));

        inisialisasiKomponen();
    }

    private void inisialisasiKomponen() {
        JPanel utama = new JPanel();
        utama.setLayout(new BoxLayout(utama, BoxLayout.Y_AXIS));
        utama.setBackground(Color.WHITE);
        utama.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        // Judul & Subjudul gaya modern
        JLabel lblJudul = new JLabel("Masuk");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblJudul.setForeground(new Color(20, 26, 23));
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Gunakan akun yang telah diberikan kepada Anda.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(ABU_TEKS);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Label & Input Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUser.setForeground(new Color(30, 36, 33));
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel boxUser = new JPanel(new BorderLayout(8, 0));
        boxUser.setBackground(Color.WHITE);
        boxUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        boxUser.setPreferredSize(new Dimension(0, 46));
        boxUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        boxUser.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_HALUS, 12),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        JLabel iconUser = new JLabel("👤");
        iconUser.setFont(new Font("SansSerif", Font.PLAIN, 14));
        iconUser.setForeground(ABU_TEKS);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtUsername.setBorder(null);
        txtUsername.setBackground(Color.WHITE);

        boxUser.add(iconUser, BorderLayout.WEST);
        boxUser.add(txtUsername, BorderLayout.CENTER);

        // Label & Input Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPass.setForeground(new Color(30, 36, 33));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel boxPass = new JPanel(new BorderLayout(8, 0));
        boxPass.setBackground(Color.WHITE);
        boxPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        boxPass.setPreferredSize(new Dimension(0, 46));
        boxPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        boxPass.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_HALUS, 12),
            BorderFactory.createEmptyBorder(6, 12, 6, 10)
        ));

        JLabel iconPass = new JLabel("🔑");
        iconPass.setFont(new Font("SansSerif", Font.PLAIN, 13));
        iconPass.setForeground(ABU_TEKS);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtPassword.setBorder(null);
        txtPassword.setBackground(Color.WHITE);
        echoAsli = txtPassword.getEchoChar();

        JButton btnTogglePass = new JButton("👁");
        btnTogglePass.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnTogglePass.setForeground(ABU_TEKS);
        btnTogglePass.setBackground(Color.WHITE);
        btnTogglePass.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 4));
        btnTogglePass.setFocusPainted(false);
        btnTogglePass.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTogglePass.setToolTipText("Tampilkan / sembunyikan password");
        btnTogglePass.addActionListener(e -> {
            passwordTerlihat = !passwordTerlihat;
            txtPassword.setEchoChar(passwordTerlihat ? (char) 0 : echoAsli);
        });

        boxPass.add(iconPass, BorderLayout.WEST);
        boxPass.add(txtPassword, BorderLayout.CENTER);
        boxPass.add(btnTogglePass, BorderLayout.EAST);

        // Info Akun Demo + Tombol Isi Cepat
        JPanel panelDemo = new JPanel(new BorderLayout(8, 6));
        panelDemo.setBackground(new Color(243, 248, 245));
        panelDemo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        panelDemo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDemo.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(198, 222, 207), 10),
            BorderFactory.createEmptyBorder(8, 12, 8, 10)
        ));

        JLabel lblInfoDemo = new JLabel(
            "<html><span style='color:#1b4f2c'><b>Akun Demo:</b></span><br>"
            + "Bendahara: <b>bendahara</b> / <b>dkm123</b><br>"
            + "Admin: <b>admin</b> / <b>admin123</b></html>"
        );
        lblInfoDemo.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JButton btnIsiDemo = new JButton("Isi Demo");
        btnIsiDemo.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnIsiDemo.setForeground(HIJAU_UTAMA);
        btnIsiDemo.setBackground(Color.WHITE);
        btnIsiDemo.setFocusPainted(false);
        btnIsiDemo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnIsiDemo.addActionListener(e -> {
            txtUsername.setText("bendahara");
            txtPassword.setText("dkm123");
        });

        panelDemo.add(lblInfoDemo, BorderLayout.CENTER);
        panelDemo.add(btnIsiDemo, BorderLayout.EAST);

        // Tombol Masuk utama
        JButton btnMasuk = new JButton("Masuk  →");
        btnMasuk.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnMasuk.setForeground(Color.WHITE);
        btnMasuk.setBackground(HIJAU_UTAMA);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnMasuk.setPreferredSize(new Dimension(0, 46));
        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.setFocusPainted(false);
        btnMasuk.setBorderPainted(false);
        btnMasuk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMasuk.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());

        // Footer "Belum punya akun? Daftar"
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        footer.setBackground(Color.WHITE);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblBelum = new JLabel("Belum punya akun?");
        lblBelum.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblBelum.setForeground(ABU_TEKS);

        JButton btnDaftar = new JButton("Daftar");
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDaftar.setForeground(HIJAU_AKSEN);
        btnDaftar.setBackground(Color.WHITE);
        btnDaftar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        btnDaftar.setContentAreaFilled(false);
        btnDaftar.setFocusPainted(false);
        btnDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDaftar.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "Mode Demo: Pendaftaran akun baru dikelola oleh pengurus DKM.\n"
            + "Silakan gunakan akun demo:\n"
            + "• bendahara / dkm123\n"
            + "• admin / admin123",
            "Informasi Akun Demo",
            JOptionPane.INFORMATION_MESSAGE
        ));

        footer.add(lblBelum);
        footer.add(btnDaftar);

        utama.add(lblJudul);
        utama.add(Box.createVerticalStrut(4));
        utama.add(lblSub);
        utama.add(Box.createVerticalStrut(20));
        utama.add(lblUser);
        utama.add(Box.createVerticalStrut(6));
        utama.add(boxUser);
        utama.add(Box.createVerticalStrut(14));
        utama.add(lblPass);
        utama.add(Box.createVerticalStrut(6));
        utama.add(boxPass);
        utama.add(Box.createVerticalStrut(14));
        utama.add(panelDemo);
        utama.add(Box.createVerticalStrut(18));
        utama.add(btnMasuk);
        utama.add(Box.createVerticalStrut(12));
        utama.add(footer);

        add(utama);
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi.",
                "Input Kosong",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        for (AkunPengurus akun : daftarAkun) {
            if (akun.autentikasi(user, pass)) {
                loginBerhasil = true;
                akunTerautentikasi = akun;
                dispose();
                return;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "Username atau password salah!",
            "Login Gagal",
            JOptionPane.ERROR_MESSAGE
        );
        txtPassword.setText("");
        txtPassword.requestFocus();
    }

    public boolean isLoginBerhasil() {
        return loginBerhasil;
    }

    public AkunPengurus getAkunTerautentikasi() {
        return akunTerautentikasi;
    }
}

public class TA_KasMasjid extends JFrame {
    private final ManajemenKas manajemenKas = new ManajemenKas();
    private final String namaPetugas;

    private static final Color WARNA_HEADER = new Color(27, 79, 44);
    private static final Color WARNA_BG = new Color(245, 248, 246);
    private static final Color WARNA_KARTU = Color.WHITE;
    private static final Color WARNA_ACCENT_HIJAU = new Color(26, 118, 66);
    private static final Color WARNA_ACCENT_MERAH = new Color(180, 48, 48);
    private static final Color WARNA_BORDER = new Color(216, 224, 220);

    private static final String[] BULAN_TRANSAKSI = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private static final String[] BULAN_FILTER = {
        "Semua Bulan", "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private JTextField txtNamaDKM;
    private JLabel lblJudulLembaga;

    private JComboBox<String> cmbJenis;
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbBulanInput;
    private JTextField txtTanggal;
    private JTextField txtKeterangan;
    private JTextField txtNominal;
    private DefaultTableModel tableModel;
    private JTable tblTransaksi;

    private JComboBox<String> cmbBulanLaporan;
    private JLabel lblRincianMasuk;
    private JLabel lblSubtotalMasuk;
    private JLabel lblRincianKeluar;
    private JLabel lblSubtotalKeluar;
    private JLabel lblSaldoKasDashboard;

    public TA_KasMasjid(String namaPetugas) {
        this.namaPetugas = (namaPetugas == null || namaPetugas.isEmpty()) ? "Pengurus" : namaPetugas;

        setTitle("Sistem Manajemen Infaq, Shodaqoh & Kas Masjid");
        setSize(1020, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(WARNA_BG);

        inisialisasiKomponen();
        muatDataAwal();
        refreshSemuaTampilan();
    }

    private JButton buatTombolAksi(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(bg.darker(), 8),
            BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    private void inisialisasiKomponen() {
        setLayout(new BorderLayout(0, 6));
        add(buatHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.addTab("  Catat & Riwayat Kas  ", buatPanelTransaksi());
        tabbedPane.addTab("  Laporan Keuangan Bulanan (Dashboard)  ", buatPanelDashboard());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(WARNA_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 3));
        kiri.setOpaque(false);

        JLabel lblApp = new JLabel("SISTEM MANAJEMEN INFAQ, SHODAQOH & KAS MASJID");
        lblApp.setForeground(Color.WHITE);
        lblApp.setFont(new Font("SansSerif", Font.BOLD, 17));

        lblJudulLembaga = new JLabel("DKM / Majelis Taklim: DKM \"Nurul Hidayah\"   •   Petugas: " + namaPetugas);
        lblJudulLembaga.setForeground(new Color(206, 238, 219));
        lblJudulLembaga.setFont(new Font("SansSerif", Font.PLAIN, 13));

        kiri.add(lblApp);
        kiri.add(lblJudulLembaga);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        kanan.setOpaque(false);

        JLabel lblEdit = new JLabel("Nama DKM/Majelis:");
        lblEdit.setForeground(Color.WHITE);
        lblEdit.setFont(new Font("SansSerif", Font.BOLD, 12));

        txtNamaDKM = new JTextField("DKM \"Nurul Hidayah\"", 18);
        txtNamaDKM.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtNamaDKM.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(Color.WHITE, 8),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JButton btnTerapkanNama = buatTombolAksi("Terapkan", WARNA_ACCENT_HIJAU, new Color(20, 26, 23));
        btnTerapkanNama.addActionListener(e -> perbaruiNamaLembaga());

        kanan.add(lblEdit);
        kanan.add(txtNamaDKM);
        kanan.add(btnTerapkanNama);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelTransaksi() {
        JPanel utama = new JPanel(new BorderLayout(12, 12));
        utama.setBackground(WARNA_BG);
        utama.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JPanel kartuForm = new JPanel(new BorderLayout(10, 10));
        kartuForm.setBackground(WARNA_KARTU);
        kartuForm.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(WARNA_BORDER, 12),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel judulForm = new JLabel("Form Pencatatan Uang Masuk & Uang Keluar");
        judulForm.setFont(new Font("SansSerif", Font.BOLD, 15));
        judulForm.setForeground(WARNA_HEADER);

        JPanel gridInput = new JPanel(new GridLayout(3, 4, 12, 10));
        gridInput.setOpaque(false);

        cmbJenis = new JComboBox<>(new String[]{"Uang Masuk", "Uang Keluar"});
        cmbKategori = new JComboBox<>(ManajemenKas.KATEGORI_MASUK);
        cmbBulanInput = new JComboBox<>(BULAN_TRANSAKSI);
        cmbBulanInput.setSelectedItem("November");

        txtTanggal = new JTextField("27/11/2026");
        txtKeterangan = new JTextField();
        txtNominal = new JTextField();

        Font fontInput = new Font("SansSerif", Font.PLAIN, 13);
        cmbJenis.setFont(fontInput);
        cmbKategori.setFont(fontInput);
        cmbBulanInput.setFont(fontInput);
        txtTanggal.setFont(fontInput);
        txtKeterangan.setFont(fontInput);
        txtNominal.setFont(fontInput);

        cmbJenis.addActionListener(e -> perbaruiKategori());

        gridInput.add(new JLabel("Jenis Transaksi:"));
        gridInput.add(cmbJenis);
        gridInput.add(new JLabel("Kategori:"));
        gridInput.add(cmbKategori);

        gridInput.add(new JLabel("Bulan Laporan:"));
        gridInput.add(cmbBulanInput);
        gridInput.add(new JLabel("Tanggal (dd/MM/yyyy):"));
        gridInput.add(txtTanggal);

        gridInput.add(new JLabel("Keterangan / Sumber / Tujuan:"));
        gridInput.add(txtKeterangan);
        gridInput.add(new JLabel("Nominal (Rp):"));
        gridInput.add(txtNominal);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        panelTombol.setOpaque(false);

        JButton btnSimpan = buatTombolAksi("Simpan Transaksi", WARNA_HEADER, new Color(20, 26, 23));
        JButton btnReset = buatTombolAksi("Reset Form", new Color(238, 242, 240), new Color(35, 42, 38));
        JButton btnHapus = buatTombolAksi("Hapus Baris Terpilih", new Color(253, 237, 237), WARNA_ACCENT_MERAH);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnReset.addActionListener(e -> resetForm());
        btnHapus.addActionListener(e -> hapusTransaksiTerpilih());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnReset);
        panelTombol.add(btnHapus);

        kartuForm.add(judulForm, BorderLayout.NORTH);
        kartuForm.add(gridInput, BorderLayout.CENTER);
        kartuForm.add(panelTombol, BorderLayout.SOUTH);

        String[] kolom = {"ID", "Tanggal", "Bulan", "Jenis", "Kategori", "Keterangan", "Nominal"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblTransaksi = new JTable(tableModel);
        tblTransaksi.setRowHeight(28);
        tblTransaksi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tblTransaksi.setGridColor(new Color(232, 237, 234));
        tblTransaksi.setSelectionBackground(new Color(216, 238, 224));
        tblTransaksi.setSelectionForeground(new Color(18, 32, 24));
        tblTransaksi.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tblTransaksi.getTableHeader().setBackground(new Color(237, 243, 239));
        tblTransaksi.getTableHeader().setForeground(WARNA_HEADER);

        DefaultTableCellRenderer kananRenderer = new DefaultTableCellRenderer();
        kananRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblTransaksi.getColumnModel().getColumn(6).setCellRenderer(kananRenderer);

        JPanel kartuTabel = new JPanel(new BorderLayout(8, 8));
        kartuTabel.setBackground(WARNA_KARTU);
        kartuTabel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(WARNA_BORDER, 12),
            BorderFactory.createEmptyBorder(12, 14, 14, 14)
        ));

        JLabel judulTabel = new JLabel("Riwayat Pencatatan Kas");
        judulTabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        judulTabel.setForeground(WARNA_HEADER);

        JScrollPane scrollTabel = new JScrollPane(tblTransaksi);
        scrollTabel.setBorder(BorderFactory.createLineBorder(new Color(224, 230, 226)));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        kartuTabel.add(judulTabel, BorderLayout.NORTH);
        kartuTabel.add(scrollTabel, BorderLayout.CENTER);

        utama.add(kartuForm, BorderLayout.NORTH);
        utama.add(kartuTabel, BorderLayout.CENTER);
        return utama;
    }

    private JPanel buatPanelDashboard() {
        JPanel utama = new JPanel(new BorderLayout(12, 12));
        utama.setBackground(WARNA_BG);
        utama.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JPanel barAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        barAtas.setBackground(WARNA_KARTU);
        barAtas.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(WARNA_BORDER, 12),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        JLabel lblFilter = new JLabel("Periode Laporan Keuangan:");
        lblFilter.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblFilter.setForeground(WARNA_HEADER);

        cmbBulanLaporan = new JComboBox<>(BULAN_FILTER);
        cmbBulanLaporan.setSelectedItem("November");
        cmbBulanLaporan.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cmbBulanLaporan.addActionListener(e -> refreshDashboard());

        barAtas.add(lblFilter);
        barAtas.add(cmbBulanLaporan);

        JPanel gridTengah = new JPanel(new GridLayout(1, 2, 14, 0));
        gridTengah.setOpaque(false);

        JPanel panelMasuk = new JPanel(new BorderLayout(8, 8));
        panelMasuk.setBackground(WARNA_KARTU);
        panelMasuk.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(190, 224, 204), 12),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleMasuk = new JLabel("UANG MASUK");
        titleMasuk.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleMasuk.setForeground(WARNA_ACCENT_HIJAU);

        lblRincianMasuk = new JLabel();
        lblRincianMasuk.setVerticalAlignment(SwingConstants.TOP);
        lblRincianMasuk.setFont(new Font("SansSerif", Font.PLAIN, 13));

        lblSubtotalMasuk = new JLabel("SUBTOTAL UANG MASUK: Rp0,00");
        lblSubtotalMasuk.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSubtotalMasuk.setForeground(WARNA_ACCENT_HIJAU);
        lblSubtotalMasuk.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panelMasuk.add(titleMasuk, BorderLayout.NORTH);
        panelMasuk.add(lblRincianMasuk, BorderLayout.CENTER);
        panelMasuk.add(lblSubtotalMasuk, BorderLayout.SOUTH);

        JPanel panelKeluar = new JPanel(new BorderLayout(8, 8));
        panelKeluar.setBackground(WARNA_KARTU);
        panelKeluar.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(235, 198, 198), 12),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleKeluar = new JLabel("UANG KELUAR");
        titleKeluar.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleKeluar.setForeground(WARNA_ACCENT_MERAH);

        lblRincianKeluar = new JLabel();
        lblRincianKeluar.setVerticalAlignment(SwingConstants.TOP);
        lblRincianKeluar.setFont(new Font("SansSerif", Font.PLAIN, 13));

        lblSubtotalKeluar = new JLabel("SUBTOTAL UANG KELUAR: Rp0,00");
        lblSubtotalKeluar.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSubtotalKeluar.setForeground(WARNA_ACCENT_MERAH);
        lblSubtotalKeluar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panelKeluar.add(titleKeluar, BorderLayout.NORTH);
        panelKeluar.add(lblRincianKeluar, BorderLayout.CENTER);
        panelKeluar.add(lblSubtotalKeluar, BorderLayout.SOUTH);

        gridTengah.add(panelMasuk);
        gridTengah.add(panelKeluar);

        JPanel panelSaldo = new JPanel(new BorderLayout());
        panelSaldo.setBackground(new Color(238, 247, 241));
        panelSaldo.setPreferredSize(new Dimension(0, 74));
        panelSaldo.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(172, 208, 186), 12),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        lblSaldoKasDashboard = new JLabel("SALDO KAS: Rp0,00");
        lblSaldoKasDashboard.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblSaldoKasDashboard.setForeground(WARNA_HEADER);

        panelSaldo.add(lblSaldoKasDashboard, BorderLayout.WEST);

        utama.add(barAtas, BorderLayout.NORTH);
        utama.add(gridTengah, BorderLayout.CENTER);
        utama.add(panelSaldo, BorderLayout.SOUTH);
        return utama;
    }

    private void perbaruiNamaLembaga() {
        String nama = txtNamaDKM.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama DKM / Majelis Taklim tidak boleh kosong.");
            return;
        }
        lblJudulLembaga.setText("DKM / Majelis Taklim: " + nama + "   •   Petugas: " + namaPetugas);
    }

    private void perbaruiKategori() {
        String jenis = (String) cmbJenis.getSelectedItem();
        cmbKategori.removeAllItems();

        String[] daftar = "Uang Masuk".equals(jenis)
            ? ManajemenKas.KATEGORI_MASUK
            : ManajemenKas.KATEGORI_KELUAR;

        for (String item : daftar) {
            cmbKategori.addItem(item);
        }
    }

    private void simpanTransaksi() {
        String jenis = (String) cmbJenis.getSelectedItem();
        String kategori = (String) cmbKategori.getSelectedItem();
        String bulan = (String) cmbBulanInput.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();
        String keterangan = txtKeterangan.getText().trim();
        String nominalRaw = txtNominal.getText().trim().replace(".", "").replace(",", ".");

        if (tanggal.isEmpty() || keterangan.isEmpty() || nominalRaw.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Tanggal, keterangan, dan nominal wajib diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        double nominal;
        try {
            nominal = Double.parseDouble(nominalRaw);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Nominal harus berupa angka yang valid.",
                "Error Input",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (nominal <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "Nominal harus lebih besar dari 0.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String id = manajemenKas.generateId();
        Transaksi trx = "Uang Masuk".equals(jenis)
            ? new KasMasuk(id, tanggal, bulan, kategori, keterangan, nominal)
            : new KasKeluar(id, tanggal, bulan, kategori, keterangan, nominal);

        manajemenKas.tambahTransaksi(trx);
        resetForm();
        refreshSemuaTampilan();
    }

    private void hapusTransaksiTerpilih() {
        int row = tblTransaksi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi yang ingin dihapus terlebih dahulu.");
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus transaksi " + id + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            manajemenKas.hapusTransaksiById(id);
            refreshSemuaTampilan();
        }
    }

    private void resetForm() {
        txtKeterangan.setText("");
        txtNominal.setText("");
        txtKeterangan.requestFocus();
    }

    private void muatDataAwal() {
        manajemenKas.tambahTransaksi(new KasMasuk(
            manajemenKas.generateId(), "03/11/2026", "November",
            "Infaq", "Infaq jamaah & majelis taklim", 5000000
        ));
        manajemenKas.tambahTransaksi(new KasMasuk(
            manajemenKas.generateId(), "07/11/2026", "November",
            "Shodaqoh", "Shodaqoh sukarela jamaah", 1000000
        ));
        manajemenKas.tambahTransaksi(new KasMasuk(
            manajemenKas.generateId(), "11/11/2026", "November",
            "Zakat", "Zakat jamaah", 4000000
        ));
        manajemenKas.tambahTransaksi(new KasMasuk(
            manajemenKas.generateId(), "14/11/2026", "November",
            "Bantuan Pemerintah", "Bantuan dana sosial & anak yatim", 3000000
        ));
        manajemenKas.tambahTransaksi(new KasKeluar(
            manajemenKas.generateId(), "18/11/2026", "November",
            "Pengeluaran Rutin", "Honor marbot, listrik, sampah & kebersihan", 2000000
        ));
        manajemenKas.tambahTransaksi(new KasKeluar(
            manajemenKas.generateId(), "22/11/2026", "November",
            "Pengeluaran Non Rutin", "Santunan anak yatim & bantuan dhuafa", 3500000
        ));
    }

    private void refreshSemuaTampilan() {
        refreshTabel();
        refreshDashboard();
    }

    private void refreshTabel() {
        tableModel.setRowCount(0);
        List<Transaksi> list = manajemenKas.getTransaksiByBulan("Semua Bulan");

        for (Transaksi trx : list) {
            tableModel.addRow(new Object[]{
                trx.getId(),
                trx.getTanggal(),
                trx.getBulan(),
                trx.getJenis(),
                trx.getKategori(),
                trx.getKeterangan(),
                trx.formatNominalRupiah()
            });
        }
    }

    private void refreshDashboard() {
        String bulan = (String) cmbBulanLaporan.getSelectedItem();
        if (bulan == null) {
            bulan = "Semua Bulan";
        }

        Map<String, Double> rekapMasuk = manajemenKas.hitungRekapPerKategori(bulan, true);
        Map<String, Double> rekapKeluar = manajemenKas.hitungRekapPerKategori(bulan, false);

        StringBuilder sbMasuk = new StringBuilder("<html><table cellpadding='5'>");
        int noMasuk = 1;
        for (Map.Entry<String, Double> e : rekapMasuk.entrySet()) {
            sbMasuk.append("<tr>")
                   .append("<td>").append(noMasuk++).append(". <b>").append(e.getKey()).append("</b></td>")
                   .append("<td align='right'>&nbsp;&nbsp;&nbsp;").append(formatRupiah(e.getValue())).append("</td>")
                   .append("</tr>");
        }
        sbMasuk.append("</table></html>");
        lblRincianMasuk.setText(sbMasuk.toString());

        StringBuilder sbKeluar = new StringBuilder("<html><table cellpadding='5'>");
        int noKeluar = 1;
        for (Map.Entry<String, Double> e : rekapKeluar.entrySet()) {
            sbKeluar.append("<tr>")
                    .append("<td>").append(noKeluar++).append(". <b>").append(e.getKey()).append("</b></td>")
                    .append("<td align='right'>&nbsp;&nbsp;&nbsp;").append(formatRupiah(e.getValue())).append("</td>")
                    .append("</tr>");
        }
        sbKeluar.append("</table></html>");
        lblRincianKeluar.setText(sbKeluar.toString());

        double subMasuk = manajemenKas.hitungSubtotalMasuk(bulan);
        double subKeluar = manajemenKas.hitungSubtotalKeluar(bulan);
        double saldo = manajemenKas.hitungSaldoKas(bulan);

        lblSubtotalMasuk.setText("SUBTOTAL UANG MASUK: " + formatRupiah(subMasuk));
        lblSubtotalKeluar.setText("SUBTOTAL UANG KELUAR: " + formatRupiah(subKeluar));
        lblSaldoKasDashboard.setText("SALDO KAS (" + bulan.toUpperCase() + "): " + formatRupiah(saldo));
        lblSaldoKasDashboard.setForeground(saldo < 0 ? WARNA_ACCENT_MERAH : WARNA_HEADER);
    }

    private String formatRupiah(double nominal) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        return formatter.format(nominal);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            DialogLogin dialogLogin = new DialogLogin(null);
            dialogLogin.setVisible(true);

            if (dialogLogin.isLoginBerhasil()) {
                String petugas = dialogLogin.getAkunTerautentikasi().getNamaPengurus();
                TA_KasMasjid app = new TA_KasMasjid(petugas);
                app.setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}