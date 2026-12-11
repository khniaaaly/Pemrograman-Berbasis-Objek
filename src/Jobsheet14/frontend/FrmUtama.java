
package Jobsheet14.frontend;

import Jobsheet14.backend.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FrmUtama extends JFrame {

    static final int LAMA_PINJAM = 5;
    static final int DENDA_PER_HARI = 1000;
    static final int BATAS_PERINGATAN = 2;

    // Warna dan font
    static final Color BIRU = new Color(37, 99, 235);
    static final Color NAVY = new Color(30, 41, 59);
    static final Color NAVY_AKTIF = new Color(51, 65, 85);
    static final Color NAVY_HOVER = new Color(41, 53, 72);
    static final Color LATAR = new Color(241, 245, 249);
    static final Color GARIS = new Color(203, 213, 225);
    static final Color ABU = new Color(100, 116, 139);
    static final Color MERAH = new Color(220, 38, 38);
    static final Color ORANYE = new Color(217, 119, 6);
    static final Color TEKS = new Color(15, 23, 42);

    static final Font FONT = new Font("SansSerif", Font.PLAIN, 13);
    static final Font FONT_TEBAL = new Font("SansSerif", Font.BOLD, 13);

    static {
        UIManager.put("Label.font", FONT);
        UIManager.put("TextField.font", FONT);
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("Table.font", FONT);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT);
    }

    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern(
                    "EEEE, dd MMMM yyyy   HH:mm:ss",
                    Locale.forLanguageTag("id-ID")
            );
            
    private final CardLayout tataLetak = new CardLayout();
    private final JPanel isi = new JPanel(tataLetak);
    private final JPanel sidebar = new JPanel();

    private final JLabel lblJudul = new JLabel();
    private final JLabel lblJam = new JLabel();

    private final Map<String, ItemMenu> menu = new LinkedHashMap<>();
    private final Map<String, JPanel> halaman = new HashMap<>();

    public FrmUtama() {
        setTitle("Sistem Informasi Perpustakaan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        // Sidebar
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(22, 10, 16, 10)
        );
        JLabel logo = new JLabel("Perpustakaan");
        logo.setFont(new Font("Britannic Bold", Font.BOLD, 19));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        JLabel sub = new JLabel("Sistem Informasi");
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        sidebar.add(logo);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(24));

        // Menu
        tambahMenu("Dashboard", new HalDashboard());
        tambahMenu("Kategori", new HalKategori());
        tambahMenu("Anggota", new HalAnggota());
        tambahMenu("Buku", new HalBuku());
        tambahMenu("Peminjaman", new HalPeminjaman());
        sidebar.add(Box.createVerticalGlue());

        ItemMenu keluar = new ItemMenu("Keluar");
        keluar.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(
                    this,
                    "Keluar dari aplikasi?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        sidebar.add(keluar);
        // Header
        lblJudul.setFont(
                new Font("Franklin Gothic Heavy", Font.BOLD, 20)
        );
        lblJudul.setForeground(TEKS);
        lblJam.setForeground(ABU);
        lblJam.setText(FORMAT_JAM.format(LocalDateTime.now()));

        new javax.swing.Timer(1000, e ->
                lblJam.setText(FORMAT_JAM.format(LocalDateTime.now()))
        ).start();
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)
        ));
        header.add(lblJudul, BorderLayout.WEST);
        header.add(lblJam, BorderLayout.EAST);
        isi.setBackground(LATAR);

        JPanel kanan = new JPanel(new BorderLayout());
        kanan.add(header, BorderLayout.NORTH);
        kanan.add(isi, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        buka("Dashboard");
    }

    // Menambahkan menu
    private void tambahMenu(String nama, JPanel h) {
        isi.add(h, nama);
        halaman.put(nama, h);

        ItemMenu item = new ItemMenu(nama);
        item.addActionListener(e -> buka(nama));

        menu.put(nama, item);
        sidebar.add(item);
        sidebar.add(Box.createVerticalStrut(4));
    }

    // Berpindah halaman
    private void buka(String nama) {
        tataLetak.show(isi, nama);
        JPanel h = halaman.get(nama);
        if (h instanceof Halaman) {
            ((Halaman) h).muatUlang();
        } else if (h instanceof HalDashboard) {
            ((HalDashboard) h).muatUlang();
        }
        lblJudul.setText(nama);
        for (Map.Entry<String, ItemMenu> e : menu.entrySet()) {
            e.getValue().setAktif(e.getKey().equals(nama));
        }
    }

    // DASHBOARD
    static class HalDashboard extends JPanel {
        private final JLabel lblAnggota = new JLabel("0");
        private final JLabel lblBuku = new JLabel("0");
        private final JLabel lblDipinjam = new JLabel("0");
        private String s(String nilai) {
            return nilai == null ? "" : nilai;
        }
        HalDashboard() {
            setLayout(new BorderLayout(15, 15));
            setBackground(LATAR);
            setBorder(
                    BorderFactory.createEmptyBorder(25, 25, 25, 25)
            );
            JLabel judul = new JLabel(
                    "Selamat Datang di Perpustakaan"
            );
            judul.setFont(new Font("SansSerif", Font.BOLD, 20));
            judul.setForeground(TEKS);
            JLabel subjudul = new JLabel(
                    "Ringkasan informasi data perpustakaan."
            );
            subjudul.setForeground(ABU);
            JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
            header.setOpaque(false);
            header.add(judul);
            header.add(subjudul);

            JPanel kartu = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
            kartu.setOpaque(false);
            kartu.setPreferredSize(new Dimension(700, 150));
            kartu.add(buatKartu(
                    "Total Anggota",
                    lblAnggota,
                    BIRU
            ));
            kartu.add(buatKartu(
                    "Judul Buku",
                    lblBuku,
                    new Color(22, 163, 74)
            ));
            kartu.add(buatKartu(
                    "Buku Dipinjam",
                    lblDipinjam,
                    ORANYE
            ));
            add(header, BorderLayout.NORTH);
            add(kartu, BorderLayout.CENTER);
            muatUlang();
        }

        private JPanel buatKartu(
                String nama,
                JLabel angka,
                Color warna
        ) {
            JPanel p = panelKartu();
            p.setLayout(new BorderLayout(0, 12));

            JLabel label = new JLabel(nama);
            label.setFont(FONT_TEBAL);
            label.setForeground(ABU);

            angka.setFont(
                    new Font("SansSerif", Font.BOLD, 32)
            );
            angka.setForeground(warna);

            p.add(label, BorderLayout.NORTH);
            p.add(angka, BorderLayout.CENTER);
            return p;
        }

        void muatUlang() {
            int totalAnggota = new Anggota().getAll().size(); // Total anggota   
            Set<String> judulBuku = new HashSet<>(); // Total judul per buku 
            for (Buku b : new Buku().getAll()) {
                judulBuku.add(
                        s(b.getJudul()).trim().toLowerCase(Locale.ROOT)
                );
            }
            Set<Integer> bukuDipinjam = new HashSet<>(); // Total buku yang sedang dipinjam
            for (Peminjaman p : new Peminjaman().getAll()) {
                if (!sudahKembali(p)) {
                    bukuDipinjam.add(p.getBuku().getIdbuku());
                }
            }
            lblAnggota.setText(String.valueOf(totalAnggota));
            lblBuku.setText(String.valueOf(judulBuku.size()));
            lblDipinjam.setText(String.valueOf(bukuDipinjam.size()));
        }
    }

    // KERANGKA HALAMAN
    abstract static class Halaman extends JPanel {

        final DefaultTableModel model;
        final JTable tabel = new JTable();
        final JTextField txtCari = new JTextField(20);

        private final JPanel form = new JPanel(new GridBagLayout());
        private final JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        private int barisForm = 0;
        private boolean mengisi = false;

        Halaman(String[] kolom) {
            setLayout(new BorderLayout(0, 14));
            setBackground(LATAR);
            setBorder(
                    BorderFactory.createEmptyBorder(18, 20, 18, 20)
            );
            model = new DefaultTableModel(kolom, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
                @Override
                public Class<?> getColumnClass(int c) {
                    return getRowCount() > 0
                            && getValueAt(0, c) != null
                            ? getValueAt(0, c).getClass()
                            : Object.class;
                }
            };
            tabel.setModel(model);
            tabel.setAutoCreateRowSorter(true);
            gayaTabel(tabel);
            tabel.setSelectionMode(
                    ListSelectionModel.SINGLE_SELECTION
            );
            tabel.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()
                        && !mengisi
                        && idTerpilih() > 0) {
                    isiForm(idTerpilih());
                }
            });
            DefaultTableCellRenderer warna =
                    new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel,
                        boolean fokus, int baris, int kolom
                ) {
                    super.getTableCellRendererComponent(
                            t, v, sel, false, baris, kolom
                    );
                    setBorder(
                            BorderFactory.createEmptyBorder(0, 10, 0, 10)
                    );
                    setForeground(TEKS);

                    setHorizontalAlignment(
                            v instanceof Integer
                                    ? SwingConstants.CENTER
                                    : SwingConstants.LEFT
                    );
                    if (!sel) {
                        Color c = warnaBaris(
                                t.convertRowIndexToModel(baris)
                        );
                        setBackground(
                                c != null
                                        ? c
                                        : (baris % 2 == 0
                                                ? Color.WHITE
                                                : new Color(248, 250, 252))
                        );
                    }
                    return this;
                }
            };
            tabel.setDefaultRenderer(Object.class, warna);
            tabel.setDefaultRenderer(Integer.class, warna);

            Tombol btnSimpan = new Tombol("Simpan", BIRU);
            Tombol btnBaru = new Tombol("Tambah Baru", ABU);
            Tombol btnHapus = new Tombol("Hapus", MERAH);

            btnSimpan.addActionListener(e -> simpan());
            btnBaru.addActionListener(e -> baru());
            btnHapus.addActionListener(e -> hapus());

            tombol.add(btnSimpan);
            tombol.add(btnBaru);
            tombol.add(btnHapus);

            JPanel kartuForm = panelKartu();
            kartuForm.setLayout(new BorderLayout(0, 10));

            form.setOpaque(false);
            tombol.setOpaque(false);

            kartuForm.add(form, BorderLayout.CENTER);
            kartuForm.add(tombol, BorderLayout.SOUTH);

            gayaField(txtCari);

            Tombol btnCari = new Tombol("Cari", BIRU);
            Tombol btnSemua = new Tombol("Tampilkan Semua", ABU);

            btnCari.addActionListener(e -> muatUlang());
            txtCari.addActionListener(e -> muatUlang());

            btnSemua.addActionListener(e -> {
                txtCari.setText("");
                muatUlang();
            });
            JLabel lblCari = new JLabel("Cari:");
            lblCari.setFont(FONT_TEBAL);

            JPanel cari = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 8, 0)
            );
            cari.setOpaque(false);
            cari.add(lblCari);
            cari.add(txtCari);
            cari.add(btnCari);
            cari.add(btnSemua);

            JScrollPane gulir = new JScrollPane(tabel);
            gulir.setBorder(BorderFactory.createLineBorder(GARIS));
            gulir.getViewport().setBackground(Color.WHITE);

            JPanel kartuTabel = panelKartu();
            kartuTabel.setLayout(new BorderLayout(0, 10));

            kartuTabel.add(cari, BorderLayout.NORTH);
            kartuTabel.add(gulir, BorderLayout.CENTER);

            add(kartuForm, BorderLayout.NORTH);
            add(kartuTabel, BorderLayout.CENTER);
        }
        abstract List<Object[]> data(String kata);
        abstract void isiForm(int id);
        abstract void simpan();
        abstract void hapus();
        abstract void baru();

        Color warnaBaris(int barisModel) {
            return null;
        }

        void tambahTombol(JButton b) {
            tombol.add(b);
        }

        void field(String label, JComponent isi) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridy = barisForm++;
            g.insets = new Insets(3, 3, 3, 8);
            g.anchor = GridBagConstraints.WEST;
            g.gridx = 0;
            JLabel lbl = new JLabel(label);
            lbl.setForeground(ABU);
            lbl.setPreferredSize(new Dimension(110, 28));
            form.add(lbl, g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            if (isi instanceof JTextField) {
                gayaField((JTextField) isi);
            }
            form.add(isi, g);
        }

        void muatUlang() {
            tampil(data(txtCari.getText().trim()));
        }

        void tampil(List<Object[]> baris) {
            int pilihan = idTerpilih();

            mengisi = true;
            model.setRowCount(0);
            for (Object[] b : baris) {
                model.addRow(b);
            }
            mengisi = false;
            if (pilihan > 0) {
                pilihId(pilihan);
            }
        }

        void pilihId(int id) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (String.valueOf(model.getValueAt(i, 0))
                        .equals(String.valueOf(id))) {

                    int v = tabel.convertRowIndexToView(i);
                    mengisi = true;
                    tabel.setRowSelectionInterval(v, v);
                    tabel.scrollRectToVisible(
                            tabel.getCellRect(v, 0, true)
                    );
                    mengisi = false;
                    return;
                }
            }
        }

        int idTerpilih() {
            int v = tabel.getSelectedRow();
            return v < 0
                    ? -1
                    : Integer.parseInt(
                            String.valueOf(
                                    model.getValueAt(
                                            tabel.convertRowIndexToModel(v), 0
                                    )
                            )
                    );
        }

        void salah(String teks) {
            JOptionPane.showMessageDialog(
                    this, teks, "Perhatian",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        boolean tanya(String teks) {
            return JOptionPane.showConfirmDialog(
                    this, teks, "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION;
        }

        static String s(String x) {
            return x == null ? "" : x;
        }

        static JTextField idField() {
            JTextField f = new JTextField();
            f.setEnabled(false);
            return f;
        }
    }

    // KOMPONEN TAMPILAN
    static JPanel panelKartu() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        return p;
    }

    static void gayaField(JTextField f) {
        f.setDisabledTextColor(ABU);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    static void gayaTabel(JTable t) {
        t.setRowHeight(28);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(new Color(191, 219, 254));
        t.setSelectionForeground(TEKS);
        t.setFillsViewportHeight(true);

        DefaultTableCellRenderer judul =
                new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tb, Object v, boolean sel,
                    boolean fokus, int baris, int kolom
            ) {
                super.getTableCellRendererComponent(
                        tb, v, false, false, baris, kolom
                );
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(FONT_TEBAL);
                setBorder(
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                );
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        };
        t.getTableHeader().setDefaultRenderer(judul);
        t.getTableHeader().setPreferredSize(new Dimension(0, 32));
        t.getTableHeader().setReorderingAllowed(false);
    }

    static class Tombol extends JButton {
        private final Color warna;
        Tombol(String teks, Color warna) {
            super(teks);
            this.warna = warna;

            setFont(FONT_TEBAL);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
            setBorder(
                    BorderFactory.createEmptyBorder(7, 16, 7, 16)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            Color c = getModel().isPressed()
                    ? warna.darker().darker()
                    : getModel().isRollover()
                            ? warna.darker()
                            : warna;
            g2.setColor(c);
            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 10, 10
            );
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class ItemMenu extends JButton {
        private boolean aktif = false;
        ItemMenu(String teks) {

            super(teks);
            setFont(FONT_TEBAL);
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );
            setBorder(
                    BorderFactory.createEmptyBorder(10, 16, 10, 16)
            );
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            repaint();
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            if (aktif) {
                g2.setColor(NAVY_AKTIF);
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 10, 10
                );
                g2.setColor(BIRU);
                g2.fillRoundRect(
                        0, 8, 4, getHeight() - 16, 4, 4
                );
            } else if (getModel().isRollover()) {
                g2.setColor(NAVY_HOVER);
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 10, 10
                );
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // KATEGORI
    static class HalKategori extends Halaman {
        private final JTextField txtId = idField();
        private final JTextField txtNama = new JTextField();
        private final JTextField txtKet = new JTextField();

        HalKategori() {
            super(new String[]{"ID", "Nama", "Keterangan"});

            field("ID Kategori", txtId);
            field("Nama Kategori", txtNama);
            field("Keterangan", txtKet);
            baru();
            muatUlang();
        }
        List<Object[]> data(String kata) {
            List<Object[]> hasil = new ArrayList<>();
            for (Kategori k : kata.isEmpty()
                    ? new Kategori().getAll()
                    : new Kategori().search(kata)) {

                hasil.add(new Object[]{
                    k.getIdkategori(),
                    s(k.getNama()),
                    s(k.getKeterangan())
                });
            }
            return hasil;
        }

        void isiForm(int id) {
            Kategori k = new Kategori().getById(id);

            txtId.setText(String.valueOf(k.getIdkategori()));
            txtNama.setText(s(k.getNama()));
            txtKet.setText(s(k.getKeterangan()));
        }

        void simpan() {
            if (txtNama.getText().trim().isEmpty()) {
                salah("Nama kategori harus diisi.");
                return;
            }
            Kategori k = new Kategori();

            k.setIdkategori(Integer.parseInt(txtId.getText()));
            k.setNama(txtNama.getText().trim());
            k.setKeterangan(txtKet.getText().trim());
            k.save();

            if (k.getIdkategori() <= 0) {
                salah("Data gagal disimpan. Cek koneksi database / pesan error di terminal.");
                return;
            }
            txtId.setText(String.valueOf(k.getIdkategori()));

            muatUlang();
            pilihId(k.getIdkategori());
        }

        void hapus() {
            int id = Integer.parseInt(txtId.getText());
            if (id == 0) {
                salah("Pilih data di tabel terlebih dahulu.");
                return;
            }
            for (Buku b : new Buku().getAll()) {

                if (b.getKategori().getIdkategori() == id) {

                    salah("Kategori ini masih dipakai oleh buku \""
                            + b.getJudul() + "\", jadi tidak bisa dihapus.");
                    return;
                }
            }
            if (!tanya("Hapus kategori \"" + txtNama.getText() + "\"?")) {
                return;
            }
            Kategori k = new Kategori();
            k.setIdkategori(id);
            k.delete();
            baru();
            muatUlang();
        }

        void baru() {
            tabel.clearSelection();
            txtId.setText("0");
            txtNama.setText("");
            txtKet.setText("");
        }
    }

    // ANGGOTA
    static class HalAnggota extends Halaman {
        private final JTextField txtId = idField();
        private final JTextField txtNama = new JTextField();
        private final JTextField txtAlamat = new JTextField();
        private final JTextField txtTelepon = new JTextField();

        HalAnggota() {
            super(new String[]{"ID", "Nama", "Alamat", "Telepon"});

            field("ID Anggota", txtId);
            field("Nama", txtNama);
            field("Alamat", txtAlamat);
            field("Telepon", txtTelepon);
            baru();
            muatUlang();
        }

        List<Object[]> data(String kata) {
            List<Object[]> hasil = new ArrayList<>();
            for (Anggota a : kata.isEmpty()
                    ? new Anggota().getAll()
                    : new Anggota().search(kata)) {

                hasil.add(new Object[]{
                    a.getIdanggota(),
                    s(a.getNama()),
                    s(a.getAlamat()),
                    s(a.getTelepon())
                });
            }
            return hasil;
        }

        void isiForm(int id) {
            Anggota a = new Anggota().getById(id);

            txtId.setText(String.valueOf(a.getIdanggota()));
            txtNama.setText(s(a.getNama()));
            txtAlamat.setText(s(a.getAlamat()));
            txtTelepon.setText(s(a.getTelepon()));
        }

        void simpan() {
            String telp = txtTelepon.getText().trim();
            if (txtNama.getText().trim().isEmpty()) {
                salah("Nama anggota harus diisi.");
                return;
            }
            if (!telp.isEmpty()
                    && !telp.matches("[0-9+\\- ]{6,25}")) {

                salah("Nomor telepon tidak valid (hanya angka, minimal 6 digit).");
                return;
            }
            Anggota a = new Anggota();

            a.setIdanggota(Integer.parseInt(txtId.getText()));
            a.setNama(txtNama.getText().trim());
            a.setAlamat(txtAlamat.getText().trim());
            a.setTelepon(telp);
            a.save();

            if (a.getIdanggota() <= 0) {
                salah("Data gagal disimpan. Cek koneksi database / pesan error di terminal.");
                return;
            }
            txtId.setText(String.valueOf(a.getIdanggota()));

            muatUlang();
            pilihId(a.getIdanggota());
        }

        void hapus() {
            int id = Integer.parseInt(txtId.getText());
            if (id == 0) {
                salah("Pilih data di tabel terlebih dahulu.");
                return;
            }
            for (Peminjaman p : new Peminjaman().getAll()) {

                if (p.getAnggota().getIdanggota() == id) {
                    salah("Anggota ini punya riwayat peminjaman, jadi tidak bisa dihapus.");
                    return;
                }
            }
            if (!tanya("Hapus anggota \"" + txtNama.getText() + "\"?")) {
                return;
            }

            Anggota a = new Anggota();
            a.setIdanggota(id);
            a.delete();
            baru();
            muatUlang();
        }

        void baru() {
            tabel.clearSelection();
            txtId.setText("0");
            txtNama.setText("");
            txtAlamat.setText("");
            txtTelepon.setText("");
        }
    }

    // BUKU
    static class HalBuku extends Halaman {
        private final JTextField txtId = idField();
        private final JComboBox<Kategori> cmbKategori = new JComboBox<>();

        private final JTextField txtJudul = new JTextField();
        private final JTextField txtPenulis = new JTextField();
        private final JTextField txtPenerbit = new JTextField();

        private final JLabel lblTotal = new JLabel();

        HalBuku() {
            super(new String[]{
                "ID",
                "Kategori",
                "Judul",
                "Penulis",
                "Penerbit",
                "Status",
                "Stok Tersedia"
            });
            cmbKategori.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> l, Object v, int i,
                        boolean sel, boolean f
                ) {
                    return super.getListCellRendererComponent(
                            l,
                            v == null ? "" : ((Kategori) v).getNama(),
                            i, sel, f
                    );
                }
            });
            field("ID Buku", txtId);
            field("Kategori", cmbKategori);
            field("Judul", txtJudul);
            field("Penulis", txtPenulis);
            field("Penerbit", txtPenerbit);

            lblTotal.setFont(FONT_TEBAL);
            
            muatUlang();
            baru();
        }

        @Override
        void muatUlang() {
            muatKategori();
            super.muatUlang();
            hitungTotal();
        }

        // Menghitung total seluruh buku
        private void hitungTotal() {
            Set<Integer> dipinjam = new HashSet<>();
            for (Peminjaman p : new Peminjaman().getAll()) {
                if (!sudahKembali(p)) {
                    dipinjam.add(p.getBuku().getIdbuku());
                }
            }
            int total = 0;
            int tersedia = 0;

            for (Buku b : new Buku().getAll()) {
                total++;
                if (!dipinjam.contains(b.getIdbuku())) {
                    tersedia++;
                }
            }
            lblTotal.setText(
                    "Tersedia: " + tersedia
                    + "     Dipinjam: " + (total - tersedia)
                    + "     Total: " + total
            );
        }

        private void muatKategori() {
            Kategori lama =
                    (Kategori) cmbKategori.getSelectedItem();
            cmbKategori.setModel(
                    new DefaultComboBoxModel<>(
                            new Kategori().getAll().toArray(
                                    new Kategori[0]
                            )
                    )
            );
            pilihKategori(
                    lama == null ? 0 : lama.getIdkategori()
            );
        }

        private void pilihKategori(int id) {
            for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                if (cmbKategori.getItemAt(i).getIdkategori() == id) {
                    cmbKategori.setSelectedIndex(i);
                    return;
                }
            }
        }

        // Mengambil data buku sekaligus menghitung stok berdasarkan judul
        List<Object[]> data(String kata) {
            Set<Integer> dipinjam = new HashSet<>();
            for (Peminjaman p : new Peminjaman().getAll()) {
                if (!sudahKembali(p)) {
                    dipinjam.add(p.getBuku().getIdbuku());
                }
            }

            // Menghitung stok tersedia per judul
            Map<String, Integer> stokTersedia = new HashMap<>();

            for (Buku b : new Buku().getAll()) {
                String judul = s(b.getJudul())
                        .trim().toLowerCase(Locale.ROOT);
                if (!dipinjam.contains(b.getIdbuku())) {
                    stokTersedia.put(
                            judul,
                            stokTersedia.getOrDefault(judul, 0) + 1
                    );
                }
            }
            List<Object[]> hasil = new ArrayList<>();
            for (Buku b : kata.isEmpty()
                    ? new Buku().getAll()
                    : new Buku().search(kata)) {
                String judul = s(b.getJudul())
                        .trim().toLowerCase(Locale.ROOT);
                int stok = stokTersedia.getOrDefault(judul, 0);

                hasil.add(new Object[]{
                    b.getIdbuku(),
                    s(b.getKategori().getNama()),
                    s(b.getJudul()),
                    s(b.getPenulis()),
                    s(b.getPenerbit()),
                    dipinjam.contains(b.getIdbuku())
                            ? "Dipinjam"
                            : "Tersedia",
                    stok
                });
            }
            return hasil;
        }

        @Override
        Color warnaBaris(int r) {
            return "Dipinjam".equals(model.getValueAt(r, 5))
                    ? new Color(255, 243, 205)
                    : null;
        }

        void isiForm(int id) {
            Buku b = new Buku().getById(id);

            txtId.setText(String.valueOf(b.getIdbuku()));
            pilihKategori(b.getKategori().getIdkategori());

            txtJudul.setText(s(b.getJudul()));
            txtPenulis.setText(s(b.getPenulis()));
            txtPenerbit.setText(s(b.getPenerbit()));
        }

        void simpan() {
            Kategori kat =
                    (Kategori) cmbKategori.getSelectedItem();
            if (kat == null) {
                salah("Belum ada kategori. Isi dulu di tab Kategori.");
                return;
            }
            if (txtJudul.getText().trim().isEmpty()) {
                salah("Judul buku harus diisi.");
                return;
            }
            Buku b = new Buku();

            b.setIdbuku(Integer.parseInt(txtId.getText()));
            b.setKategori(kat);
            b.setJudul(txtJudul.getText().trim());
            b.setPenulis(txtPenulis.getText().trim());
            b.setPenerbit(txtPenerbit.getText().trim());
            b.save();

            if (b.getIdbuku() <= 0) {
                salah("Data gagal disimpan. Cek koneksi database / pesan error di terminal.");
                return;
            }
            txtId.setText(String.valueOf(b.getIdbuku()));
            muatUlang();
            pilihId(b.getIdbuku());
        }

        void hapus() {
            int id = Integer.parseInt(txtId.getText());
            if (id == 0) {
                salah("Pilih data di tabel terlebih dahulu.");
                return;
            }
            for (Peminjaman p : new Peminjaman().getAll()) {
                if (p.getBuku().getIdbuku() == id) {
                    salah("Buku ini punya riwayat peminjaman, jadi tidak bisa dihapus.");
                    return;
                }
            }
            if (!tanya("Hapus buku \"" + txtJudul.getText() + "\"?")) {
                return;
            }
            Buku b = new Buku();
            b.setIdbuku(id);
            b.delete();

            baru();
            muatUlang();
        }

        void baru() {
            tabel.clearSelection();
            txtId.setText("0");
            if (cmbKategori.getItemCount() > 0) {
                cmbKategori.setSelectedIndex(0);
            }
            txtJudul.setText("");
            txtPenulis.setText("");
            txtPenerbit.setText("");
        }
    }

    // PEMINJAMAN
    static class HalPeminjaman extends Halaman {
        private final JTextField txtId = idField();

        private final JTextField txtIdAnggota = new JTextField(6);
        private final JLabel lblAnggota = new JLabel(" ");

        private final JTextField txtIdBuku = new JTextField(6);
        private final JLabel lblBuku = new JLabel(" ");

        private final JTextField txtPinjam = new JTextField(10);
        private final JTextField txtKembali = new JTextField(10);

        HalPeminjaman() {
            super(new String[]{
                "ID",
                "Anggota",
                "Buku",
                "Tgl Pinjam",
                "Jatuh Tempo",
                "Tgl Kembali",
                "Status",
                "Denda (Rp)"
            });
            Tombol cariAnggota = new Tombol("Cari", BIRU);
            Tombol cariBuku = new Tombol("Cari", BIRU);

            cariAnggota.addActionListener(e -> cariAnggota());
            txtIdAnggota.addActionListener(e -> cariAnggota());

            cariBuku.addActionListener(e -> cariBuku());
            txtIdBuku.addActionListener(e -> cariBuku());

            field("ID Peminjaman", txtId);
            field(
                    "ID Anggota",
                    baris(txtIdAnggota, cariAnggota, lblAnggota)
            );
            field(
                    "ID Buku",
                    baris(txtIdBuku, cariBuku, lblBuku)
            );
            field(
                    "Tanggal Pinjam",
                    baris(txtPinjam, new JLabel("Format: YYYY/MM/DD"))
            );
            field(
                    "Tanggal Kembali",
                    baris(
                            txtKembali,
                            new JLabel("Kosongkan jika belum kembali")
                    )
            );
            field(
                    "Aturan",
                    new JLabel(
                            "Lama pinjam " + LAMA_PINJAM
                            + " hari. Denda Rp " + DENDA_PER_HARI
                            + " per hari jika terlambat."
                    )
            );
            Tombol btnKembali = new Tombol("Kembalikan", ORANYE);

            btnKembali.setToolTipText(
                    "Isi Tanggal Kembali, atau kosongkan untuk memakai hari ini"
            );
            btnKembali.addActionListener(e -> kembalikan());
            tambahTombol(btnKembali);
            baru();
            muatUlang();
        }

        private JPanel baris(Component... isi) {
            JPanel p = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 6, 0)
            );
            p.setOpaque(false);

            for (Component c : isi) {
                if (c instanceof JTextField) {
                    gayaField((JTextField) c);
                }
                p.add(c);
            }
            return p;
        }

        private Integer angka(String t) {
            try {
                return Integer.parseInt(t.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private void cariAnggota() {
            Integer id = angka(txtIdAnggota.getText());
            Anggota a = id == null
                    ? new Anggota()
                    : new Anggota().getById(id);
            lblAnggota.setText(
                    a.getIdanggota() == 0
                            ? "(tidak ditemukan)"
                            : a.getNama()
            );
        }

        private void cariBuku() {
            Integer id = angka(txtIdBuku.getText());
            Buku b = id == null
                    ? new Buku()
                    : new Buku().getById(id);
            lblBuku.setText(
                    b.getIdbuku() == 0
                            ? "(tidak ditemukan)"
                            : b.getJudul()
            );
        }

        List<Object[]> data(String kata) {
            List<Object[]> hasil = new ArrayList<>();
            for (Peminjaman p : kata.isEmpty()
                    ? new Peminjaman().getAll()
                    : new Peminjaman().search(kata)) {
                hasil.add(new Object[]{
                    p.getIdpeminjaman(),
                    s(p.getAnggota().getNama()),
                    s(p.getBuku().getJudul()),
                    tampilTgl(p.getTanggalPinjam()),
                    tampilTgl(jatuhTempo(p)),
                    tampilTgl(p.getTanggalKembali()),
                    status(p),
                    denda(p)
                });
            }
            return hasil;
        }

        @Override
        Color warnaBaris(int r) {
            String st = String.valueOf(model.getValueAt(r, 6));
            if (st.equals("Terlambat")
                    || st.equals("Dikembalikan (terlambat)")) {
                return new Color(255, 179, 179);
            }
            if (st.equals("Dikembalikan tepat waktu")) {
                return new Color(191, 232, 200);
            }
            if (st.equals("Hampir jatuh tempo")) {
                return new Color(255, 217, 160);
            }
            return null;
        }

        void isiForm(int id) {
            Peminjaman p = new Peminjaman().getById(id);
            txtId.setText(String.valueOf(p.getIdpeminjaman()));
            txtIdAnggota.setText(
                    String.valueOf(p.getAnggota().getIdanggota())
            );
            lblAnggota.setText(s(p.getAnggota().getNama()));
            txtIdBuku.setText(
                    String.valueOf(p.getBuku().getIdbuku())
            );
            lblBuku.setText(s(p.getBuku().getJudul()));
            txtPinjam.setText(
                    tampilTgl(p.getTanggalPinjam())
            );
            txtKembali.setText(
                    tampilTgl(p.getTanggalKembali())
            );
        }

        void simpan() {
            int id = Integer.parseInt(txtId.getText());
            Integer idA = angka(txtIdAnggota.getText());
            Integer idB = angka(txtIdBuku.getText());

            Anggota a = idA == null
                    ? new Anggota()
                    : new Anggota().getById(idA);
            Buku b = idB == null
                    ? new Buku()
                    : new Buku().getById(idB);
            if (a.getIdanggota() == 0) {
                salah("Anggota tidak ditemukan. Periksa ID Anggota.");
                return;
            }
            if (b.getIdbuku() == 0) {
                salah("Buku tidak ditemukan. Periksa ID Buku.");
                return;
            }
            LocalDate pinjam = tgl(txtPinjam.getText());
            LocalDate kembali = tgl(txtKembali.getText());
            if (pinjam == null) {
                salah("Tanggal pinjam wajib diisi dengan format YYYY/MM/DD, contoh 2026/12/05.");
                return;
            }
            if (!txtKembali.getText().trim().isEmpty()
                    && kembali == null) {

                salah("Format tanggal kembali salah. Gunakan YYYY/MM/DD.");
                return;
            }
            if (kembali != null && kembali.isBefore(pinjam)) {
                salah("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
                return;
            }

            if (kembali == null) {
                for (Peminjaman p : new Peminjaman().getAll()) {
                    if (p.getIdpeminjaman() != id
                            && p.getBuku().getIdbuku() == b.getIdbuku()
                            && !sudahKembali(p)) {

                        salah("Buku \"" + b.getJudul()
                                + "\" sedang dipinjam anggota lain.");

                        return;
                    }
                }
            }
            Peminjaman p = new Peminjaman();

            p.setIdpeminjaman(id);
            p.setAnggota(a);
            p.setBuku(b);
            p.setTanggalPinjam(pinjam.toString());
            p.setTanggalKembali(
                    kembali == null ? null : kembali.toString()
            );
            p.save();
            if (p.getIdpeminjaman() <= 0) {
                salah("Data gagal disimpan. Cek koneksi database / pesan error di terminal.");
                return;
            }
            txtId.setText(String.valueOf(p.getIdpeminjaman()));

            lblAnggota.setText(a.getNama());
            lblBuku.setText(b.getJudul());

            muatUlang();
            pilihId(p.getIdpeminjaman());

            infoDenda(p);
        }

        private void infoDenda(Peminjaman p) {
            if (sudahKembali(p) && denda(p) > 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Dikembalikan terlambat "
                        + hariTelat(p)
                        + " hari.\nDenda: Rp "
                        + denda(p)
                );
            }
        }

        private void kembalikan() {
            int id = Integer.parseInt(txtId.getText());
            if (id == 0) {
                salah("Pilih data peminjaman di tabel terlebih dahulu.");
                return;
            }
            Peminjaman p = new Peminjaman().getById(id);
            if (sudahKembali(p)) {
                salah(
                        "Buku ini sudah dikembalikan pada "
                        + tampilTgl(p.getTanggalKembali()) + "."
                );
                return;
            }
            LocalDate kembali = LocalDate.now();
            if (!txtKembali.getText().trim().isEmpty()) {
                kembali = tgl(txtKembali.getText());
                if (kembali == null) {
                    salah("Format tanggal kembali salah. Gunakan YYYY/MM/DD.");
                    return;
                }
            }
            LocalDate pinjam = tgl(p.getTanggalPinjam());
            if (pinjam != null && kembali.isBefore(pinjam)) {
                salah("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
                return;
            }
            p.setTanggalKembali(kembali.toString());
            p.save();

            isiForm(id);
            muatUlang();
            pilihId(id);

            infoDenda(p);
        }

        void hapus() {
            int id = Integer.parseInt(txtId.getText());
            if (id == 0) {
                salah("Pilih data terlebih dahulu.");
                return;
            }
            if (!tanya("Hapus data peminjaman ini?")) {
                return;
            }
            Peminjaman p = new Peminjaman();
            p.setIdpeminjaman(id);
            p.delete();

            baru();
            muatUlang();
        }

        void baru() {
            tabel.clearSelection();

            txtId.setText("0");

            txtIdAnggota.setText("");
            lblAnggota.setText(" ");

            txtIdBuku.setText("");
            lblBuku.setText(" ");

            txtPinjam.setText(
                    LocalDate.now().toString().replace('-', '/')
            );
            txtKembali.setText("");
        }
    }

    // FUNGSI BANTU TANGGAL, STATUS, DAN DENDA
    static LocalDate tgl(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(
                    teks.trim().replace('/', '-')
            );
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static String tampilTgl(String t) {
        return t == null ? "" : t.replace('-', '/');
    }

    static boolean sudahKembali(Peminjaman p) {
        return p.getTanggalKembali() != null
                && !p.getTanggalKembali().trim().isEmpty();
    }

    static int hariTelat(Peminjaman p) {
        LocalDate pinjam = tgl(p.getTanggalPinjam());
        if (pinjam == null) {
            return 0;
        }
        LocalDate acuan = sudahKembali(p)
                ? tgl(p.getTanggalKembali())
                : LocalDate.now();
        if (acuan == null) {
            return 0;
        }
        return (int) Math.max(
                0,
                ChronoUnit.DAYS.between(
                        pinjam.plusDays(LAMA_PINJAM),
                        acuan
                )
        );
    }

    static int denda(Peminjaman p) {
        return hariTelat(p) * DENDA_PER_HARI;
    }

    static String jatuhTempo(Peminjaman p) {
        LocalDate pinjam = tgl(p.getTanggalPinjam());
        return pinjam == null
                ? ""
                : pinjam.plusDays(LAMA_PINJAM).toString();
    }

    static long sisaHari(Peminjaman p) {
        LocalDate pinjam = tgl(p.getTanggalPinjam());
        return pinjam == null
                ? Long.MAX_VALUE
                : ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        pinjam.plusDays(LAMA_PINJAM)
                );
    }

    static String status(Peminjaman p) {
        if (sudahKembali(p)) {

            return hariTelat(p) > 0
                    ? "Dikembalikan (terlambat)"
                    : "Dikembalikan tepat waktu";
        }
        if (hariTelat(p) > 0) {
            return "Terlambat";
        }
        return sisaHari(p) <= BATAS_PERINGATAN
                ? "Hampir jatuh tempo"
                : "Dipinjam";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new FrmUtama().setVisible(true)
        );
    }
}
