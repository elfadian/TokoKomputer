package tokokomputer.view;

import tokokomputer.controller.SparepartController;
import tokokomputer.model.Sparepart;
import tokokomputer.model.User;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.util.List;

/**
 * View: jendela utama aplikasi setelah login berhasil.
 *
 * Versi redesign:
 * - Menu bar (Aplikasi, Data Sparepart, Laporan)
 * - Form input NEMPEL langsung di jendela utama (tidak pakai dialog popup lagi)
 * - Tema gelap profesional (lihat Theme.java)
 *
 * Mode form:
 * - "Form Baru"  -> kodeSedangDiedit = null, kode bisa diisi manual, tombol Simpan = INSERT
 * - Klik baris tabel -> field terisi otomatis, kode terkunci, tombol Simpan = UPDATE
 */
public class MainFrame extends JFrame {

    private final SparepartController controller = new SparepartController();
    private final User user;

    // ---- State form ----
    private String kodeSedangDiedit = null; // null = mode tambah baru

    // ---- Komponen form ----
    private final JTextField txtKode  = Theme.textField(15);
    private final JTextField txtNama  = Theme.textField(15);
    private final JTextField txtMerk  = Theme.textField(15);
    private final JTextField txtStok  = Theme.textField(15);
    private final JTextField txtHarga = Theme.textField(15);
    private final JLabel lblModeForm  = new JLabel("Mode: Tambah Data Baru");

    // ---- Komponen tabel & pencarian ----
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Kode", "Nama", "Merk", "Stok", "Harga"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);
    private final JTextField txtCari = Theme.textField(18);
    private final JLabel lblStatus = new JLabel(" ");

    public MainFrame(User user) {
        this.user = user;
        setTitle("Aplikasi Toko Komputer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(780, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);

        setJMenuBar(buildMenuBar());

        setLayout(new BorderLayout());
        add(buildBannerPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        muatData();
        aksiFormBaru();
    }

    // =========================================================
    // ====================  MENU BAR  ========================
    // =========================================================
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Theme.PANEL_DARKER);

        JMenu menuAplikasi = new JMenu("Aplikasi");
        JMenuItem itemTentang = new JMenuItem("Tentang Aplikasi");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Aplikasi Toko Komputer\nTugas Akhir Pemrograman 2\nJava Swing + MySQL (JDBC) + MVC/DAO",
                "Tentang", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem itemLogout = new JMenuItem("Logout");
        itemLogout.addActionListener(e -> aksiLogout());
        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.addActionListener(e -> System.exit(0));
        menuAplikasi.add(itemTentang);
        menuAplikasi.addSeparator();
        menuAplikasi.add(itemLogout);
        menuAplikasi.add(itemKeluar);

        JMenu menuData = new JMenu("Data Sparepart");
        JMenuItem itemTambahBaru = new JMenuItem("Form Baru");
        itemTambahBaru.addActionListener(e -> aksiFormBaru());
        JMenuItem itemRefresh = new JMenuItem("Refresh Data");
        itemRefresh.addActionListener(e -> muatData());
        menuData.add(itemTambahBaru);
        menuData.add(itemRefresh);

        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem itemCetak = new JMenuItem("Cetak Daftar Sparepart");
        itemCetak.addActionListener(e -> aksiCetak());
        menuLaporan.add(itemCetak);

        menuBar.add(menuAplikasi);
        menuBar.add(menuData);
        menuBar.add(menuLaporan);
        return menuBar;
    }

    // =========================================================
    // ===================  BANNER ATAS  ======================
    // =========================================================
    private JPanel buildBannerPanel() {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.PANEL_DARKER);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel brand = new JLabel("TOKO KOMPUTER");
        brand.setFont(Theme.FONT_BRAND);
        brand.setForeground(Color.WHITE);

        JLabel loggedIn = new JLabel("Login sebagai: " + user.getUsername());
        loggedIn.setFont(Theme.FONT_LABEL);
        loggedIn.setForeground(Theme.TEXT_MUTED);

        banner.add(brand, BorderLayout.WEST);
        banner.add(loggedIn, BorderLayout.EAST);
        return banner;
    }

    // =========================================================
    // ==================  PANEL TENGAH  =======================
    // =========================================================
    private JPanel buildCenterPanel() {
        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setBackground(Theme.BG_DARK);
        container.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        container.add(buildFormPanel(), BorderLayout.NORTH);
        container.add(buildTablePanel(), BorderLayout.CENTER);
        return container;
    }

    /** Panel form input (nempel langsung, bukan dialog popup). */
    private JPanel buildFormPanel() {
        JPanel card = Theme.titledDarkPanel("Data Sparepart");
        card.setLayout(new BorderLayout(0, 10));

        // --- Grid field input ---
        JPanel fieldGrid = new JPanel(new GridBagLayout());
        fieldGrid.setBackground(Theme.PANEL_DARK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFieldRow(fieldGrid, gbc, 0, 0, "Kode", txtKode);
        addFieldRow(fieldGrid, gbc, 0, 1, "Nama", txtNama);
        addFieldRow(fieldGrid, gbc, 1, 0, "Merk", txtMerk);
        addFieldRow(fieldGrid, gbc, 1, 1, "Stok", txtStok);
        addFieldRow(fieldGrid, gbc, 2, 0, "Harga (Rp)", txtHarga);

        lblModeForm.setFont(Theme.FONT_LABEL);
        lblModeForm.setForeground(Theme.ACCENT);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 1;
        fieldGrid.add(lblModeForm, gbc);

        // --- Tombol aksi form ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBackground(Theme.PANEL_DARK);

        JButton btnFormBaru = Theme.button("Form Baru", Theme.NEUTRAL, Theme.NEUTRAL_HOVER);
        JButton btnSimpan   = Theme.button("Simpan", Theme.SUCCESS, Theme.SUCCESS_HOVER);
        JButton btnHapus    = Theme.button("Hapus", Theme.DANGER, Theme.DANGER_HOVER);

        btnFormBaru.addActionListener(e -> aksiFormBaru());
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnHapus.addActionListener(e -> aksiHapus());

        btnPanel.add(btnFormBaru);
        btnPanel.add(btnSimpan);
        btnPanel.add(btnHapus);

        card.add(fieldGrid, BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int row, int col, String label, JTextField field) {
        gbc.gridx = col * 2; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(Theme.label(label + ":"), gbc);
        gbc.gridx = col * 2 + 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    /** Panel tabel + pencarian. */
    private JPanel buildTablePanel() {
        JPanel card = Theme.titledDarkPanel("Daftar Sparepart");
        card.setLayout(new BorderLayout(0, 8));

        // --- Search bar ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(Theme.PANEL_DARK);
        searchPanel.add(Theme.label("Cari (kode/nama/merk):"));
        searchPanel.add(txtCari);
        JButton btnCari = Theme.button("Cari", Theme.ACCENT, Theme.ACCENT_HOVER);
        JButton btnReset = Theme.button("Tampilkan Semua", Theme.NEUTRAL, Theme.NEUTRAL_HOVER);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);

        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            muatData();
        });

        // --- Tabel ---
        table.setRowHeight(26);
        table.setFont(Theme.FONT_TABLE_CELL);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.FIELD_TEXT);
        table.setSelectionBackground(Theme.ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.FONT_TABLE_HEADER);
        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(Theme.PANEL_DARKER);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(Theme.FONT_TABLE_HEADER);
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        table.getSelectionModel().addListSelectionListener(this::aksiPilihBaris);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(searchPanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(Theme.PANEL_DARKER);
        status.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        lblStatus.setForeground(Theme.TEXT_MUTED);
        lblStatus.setFont(Theme.FONT_LABEL);
        status.add(lblStatus, BorderLayout.WEST);
        return status;
    }

    // =========================================================
    // ====================  AKSI / LOGIKA  ====================
    // =========================================================

    private void muatData() {
        try {
            isiTabel(controller.getAllSparepart());
            lblStatus.setText(tableModel.getRowCount() + " data sparepart ditemukan.");
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void aksiCari() {
        try {
            List<Sparepart> hasil = controller.cariSparepart(txtCari.getText());
            isiTabel(hasil);
            lblStatus.setText(hasil.size() + " data cocok dengan pencarian.");
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void isiTabel(List<Sparepart> list) {
        tableModel.setRowCount(0);
        for (Sparepart sp : list) {
            tableModel.addRow(new Object[]{
                    sp.getKode(), sp.getNama(), sp.getMerk(), sp.getStok(), sp.getHarga()
            });
        }
    }

    /** Mereset form ke mode "tambah data baru". */
    private void aksiFormBaru() {
        kodeSedangDiedit = null;
        txtKode.setText("");
        txtNama.setText("");
        txtMerk.setText("");
        txtStok.setText("");
        txtHarga.setText("");
        txtKode.setEditable(true);
        table.clearSelection();
        lblModeForm.setText("Mode: Tambah Data Baru");
        lblModeForm.setForeground(Theme.ACCENT);
        txtKode.requestFocus();
    }

    /** Saat baris tabel dipilih, isi form dengan data baris tsb (mode ubah). */
    private void aksiPilihBaris(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row == -1) return;

        kodeSedangDiedit = (String) tableModel.getValueAt(row, 0);
        txtKode.setText(kodeSedangDiedit);
        txtNama.setText((String) tableModel.getValueAt(row, 1));
        txtMerk.setText((String) tableModel.getValueAt(row, 2));
        txtStok.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        txtHarga.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        txtKode.setEditable(false);

        lblModeForm.setText("Mode: Ubah Data (" + kodeSedangDiedit + ")");
        lblModeForm.setForeground(Theme.SUCCESS);
    }

    /** Tombol Simpan: INSERT jika mode tambah baru, UPDATE jika mode ubah. */
    private void aksiSimpan() {
        Sparepart sp;
        try {
            sp = ambilDariForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (kodeSedangDiedit == null) {
                controller.tambahSparepart(sp);
                JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan.");
            } else {
                controller.ubahSparepart(sp);
                JOptionPane.showMessageDialog(this, "Data berhasil diubah.");
            }
            muatData();
            aksiFormBaru();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void aksiHapus() {
        String kode = kodeSedangDiedit;
        if (kode == null && table.getSelectedRow() != -1) {
            kode = (String) tableModel.getValueAt(table.getSelectedRow(), 0);
        }
        if (kode == null) {
            JOptionPane.showMessageDialog(this, "Pilih dulu data dari tabel yang ingin dihapus.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data dengan kode " + kode + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                controller.hapusSparepart(kode);
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                muatData();
                aksiFormBaru();
            } catch (SQLException ex) {
                tampilkanErrorDb(ex);
            }
        }
    }

    private void aksiCetak() {
        try {
            boolean berhasil = table.print(JTable.PrintMode.FIT_WIDTH, null, null);
            if (!berhasil) {
                JOptionPane.showMessageDialog(this, "Pencetakan dibatalkan.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiLogout() {
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin logout?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }

    /** Validasi & ambil data dari field form (validasi dasar, sebelum dikirim ke Controller). */
    private Sparepart ambilDariForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String merk = txtMerk.getText().trim();

        if (kode.isEmpty()) throw new IllegalArgumentException("Kode tidak boleh kosong.");
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama tidak boleh kosong.");
        if (merk.isEmpty()) throw new IllegalArgumentException("Merk tidak boleh kosong.");

        int stok;
        try {
            stok = Integer.parseInt(txtStok.getText().trim());
            if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat (contoh: 10).");
        }

        double harga;
        try {
            harga = Double.parseDouble(txtHarga.getText().trim());
            if (harga < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka (contoh: 150000).");
        }

        return new Sparepart(kode, nama, merk, stok, harga);
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Terjadi kesalahan database:\n" + ex.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
    }
}
