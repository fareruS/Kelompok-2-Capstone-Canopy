package view;

import component.DateTextField;
import controller.InputValidator;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.BlokLahan;
import model.DataStore;
import model.Evaluasi;
import model.Panen;
import model.Pegawai;

public class AdminFrame extends javax.swing.JFrame {
    private static final long serialVersionUID = 1L;


    private String selectedBlokKode = null;
    private final java.util.Set<String> selectedBlokFilter = new java.util.HashSet<>();
    private String selectedPegawaiId = null;
    private String selectedPanenId = null;
    private String selectedEvalId = null;

    private final DecimalFormat df = new DecimalFormat("#,##0.00");

    public AdminFrame() {
        initComponents();
        applyBranding();
        setLocationRelativeTo(null);
        initCustomData();
        
        refreshBlokTable();
        refreshPegawaiTable();
        resetBlokForm();
        polishView();
    }

    private void polishView() {
        util.UiStyles.polishDashboard(this);
        util.UiStyles.secondary(btnLogout);
        util.UiStyles.secondary(btnHitungMetrik);
        lblTotalRekap.setFont(util.UiStyles.BODY);
        lblTotalRekap.setForeground(util.UiStyles.TEXT);
        lblDaftarBlok.setLabelFor(tblBlokLahan);
        lblDaftarPegawai.setLabelFor(tblPegawai);
        lblDaftarPanen.setLabelFor(tblPanen);
        lblDaftarRekap.setLabelFor(tblRekap);
        lblDaftarEval.setLabelFor(tblEvaluasi);
        lblNamaLahan.setLabelFor(txtNamaLahan);
        lblLuasLahan.setLabelFor(txtLuasLahan);
        lblKomoditasBlok.setLabelFor(cmbKomoditasBlok);
        lblNamaPegawai.setLabelFor(txtNamaPegawai);
        lblUsernamePgw.setLabelFor(txtUsernamePgw);
        lblPasswordPgw.setLabelFor(txtPasswordPgw);
        lblNoTelp.setLabelFor(txtNoTelp);
        lblRole.setLabelFor(cmbRole);
        lblDetailRole.setLabelFor(txtDetailRole);
        lblBlok.setLabelFor(cmbBlokLahan);
        lblInput1.setLabelFor(txtInput1);
        lblInput2.setLabelFor(txtInput2);
        lblTidakLayak.setLabelFor(txtTidakLayak);
        lblTahunTanamPanen.setLabelFor(txtTahunTanamPanen);
        lblTanggal.setLabelFor(txtTanggalPanen);
        lblModeRekap.setLabelFor(cmbModeRekap);
        lblFilterKomoditas.setLabelFor(cmbFilterKomoditas);
        lblFilterBlok.setLabelFor(cmbFilterBlok);
        lblTglAwal.setLabelFor(txtTglAwal);
        lblTglAkhir.setLabelFor(txtTglAkhir);
        lblEvalAwal.setLabelFor(txtEvalAwal);
        lblEvalAkhir.setLabelFor(txtEvalAkhir);
        lblStatusEval.setLabelFor(cmbStatusEval);
        lblCatatan.setLabelFor(txtCatatanTindakLanjut);
        lblCatatanEvaluasi.setLabelFor(txtCatatanEvaluasi);
        lblCatatanPegawaiView.setLabelFor(txtCatatanPegawaiView);
        if (DataStore.getInstance().isOfflineMode()) util.UiStyles.offlineHeader(lblUserInfo);
    }

    private void applyBranding() {
        java.awt.Image appIcon = util.Images.load("logo.png");
        if (appIcon != null) setIconImage(appIcon);
        pnlHeader.setBorder(new component.ImageBorder("header-bg.png", new java.awt.Color(4, 47, 46), 3));
        javax.swing.ImageIcon brandIcon = util.Images.icon("logo.png", 30);
        if (brandIcon != null) {
            lblLogoHeader.setIcon(brandIcon);
            lblLogoHeader.setIconTextGap(10);
        }
        lblLogoHeader.setForeground(java.awt.Color.WHITE);
        lblUserInfo.setForeground(new java.awt.Color(198, 226, 219));
    }

    private void initCustomData() {
        cmbKomoditasBlok.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Sawit", "Karet"}));
        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Petugas", "Admin", "Direksi"}));
        cmbFilterKomoditas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Semua", "Sawit", "Karet"}));
        lblFilterBlok.setText("Filter Mutu Panen:");
        cmbFilterBlok.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Semua Mutu", "Baik", "Cukup", "Kurang"}));
        cmbFilterBlok.addActionListener(e -> btnTampilkanRekapActionPerformed(null));
        cmbFilterKomoditas.addActionListener(e -> btnTampilkanRekapActionPerformed(null));

        cmbModeRekap.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Semua Data", "Rentang Tanggal", "Bulan Ini", "Tahun Ini", "Hari Ini"}));
        cmbModeRekap.addActionListener(e -> handleModeRekapChange());
        
        cmbStatusEval.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Proses", "Selesai", "Pending"}));

        tblRekap.setAutoCreateRowSorter(true);
        tblRekap.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        if (tblRekap.getColumnModel().getColumnCount() >= 7) {
            int[] w = {80, 95, 170, 90, 130, 110, 85};
            for (int i = 0; i < w.length; i++) {
                tblRekap.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
                tblRekap.getColumnModel().getColumn(i).setWidth(w[i]);
            }
        }
        tblPanen.setAutoCreateRowSorter(true);
        tblPanen.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        if (tblPanen.getColumnModel().getColumnCount() >= 7) {
            int[] w = {80, 95, 170, 90, 85, 95, 130};
            for (int i = 0; i < w.length; i++) {
                tblPanen.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
                tblPanen.getColumnModel().getColumn(i).setWidth(w[i]);
            }
        }
        tblEvaluasi.setAutoCreateRowSorter(true);
        tblEvaluasi.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        if (tblEvaluasi.getColumnModel().getColumnCount() >= 8) {
            int[] w = {50, 180, 260, 110, 90, 260, 260, 260};
            for (int i = 0; i < w.length; i++) {
                tblEvaluasi.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
                tblEvaluasi.getColumnModel().getColumn(i).setWidth(w[i]);
            }
        }
        tblBlokLahan.setAutoCreateRowSorter(true);
        tblPegawai.setAutoCreateRowSorter(true);

        javax.swing.event.DocumentListener evalListener = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { autoUpdateMetrikPeriode(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { autoUpdateMetrikPeriode(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { autoUpdateMetrikPeriode(); }
        };
        txtEvalAwal.getDocument().addDocumentListener(evalListener);
        txtEvalAkhir.getDocument().addDocumentListener(evalListener);
        tblBlokLahan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBlokLahanMouseClicked(evt);
            }
        });
        tblPegawai.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPegawaiMouseClicked(evt);
            }
        });
        tblPanen.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPanenMouseClicked(evt);
            }
        });
        tblEvaluasi.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblEvaluasiMouseClicked(evt);
            }
        });
        cmbBlokLahan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Object sel = cmbBlokLahan.getSelectedItem();
                if (sel != null) {
                    model.BlokLahan b = model.DataStore.getInstance().findBlokByKode(sel.toString());
                    if (b != null) {
                        if ("Sawit".equalsIgnoreCase(b.getKomoditas())) {
                            if (!rbSawit.isSelected()) {
                                rbSawit.setSelected(true);
                                updateKomoditasLabels();
                            }
                        } else if ("Karet".equalsIgnoreCase(b.getKomoditas())) {
                            if (!rbKaret.isSelected()) {
                                rbKaret.setSelected(true);
                                updateKomoditasLabels();
                            }
                        }
                    }
                }
            }
        });
        tabMain.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                int idx = tabMain.getSelectedIndex();
                switch (idx) {
                    case 0: refreshBlokTable(); break;
                    case 1: refreshPegawaiTable(); break;
                    case 2: refreshPanenTable(); loadBlokComboBox(); break;
                    case 3: refreshRekapTable(); break;
                    case 4: refreshEvalTable(); break;
                }
            }
        });
        refreshBlokTable();
        refreshPegawaiTable();
        loadBlokComboBox();
        refreshPanenTable();
        refreshEvalTable();
        txtTanggalPanen.setText(LocalDate.now().toString());
        LocalDate today = LocalDate.now();
        String start = today.withDayOfMonth(1).toString();
        txtEvalAwal.setText(start);
        txtEvalAkhir.setText(today.toString());
        cmbModeRekap.setSelectedItem("Semua Data");
        handleModeRekapChange();
    }
    
    private String generateKodeBlokOtomatis(String komoditas) {
        return DataStore.getInstance().generateBlokKode(komoditas);
    }

    public void refreshBlokTable() {
        DefaultTableModel model = (DefaultTableModel) tblBlokLahan.getModel();
        model.setRowCount(0);
        for (BlokLahan b : DataStore.getInstance().getBlokList()) {
            model.addRow(new Object[]{
                b.getKodeBlok(),
                b.getNamaLahan(),
                df.format(b.getLuasLahan()),
                b.getKomoditas()
            });
        }
        loadBlokComboBox();
    }

    private void resetBlokForm() {
        selectedBlokKode = null;
        txtNamaLahan.setText("");
        txtLuasLahan.setText("");
        tblBlokLahan.clearSelection();
    }

    public void refreshPegawaiTable() {
        DefaultTableModel model = (DefaultTableModel) tblPegawai.getModel();
        model.setRowCount(0);
        for (Pegawai p : DataStore.getInstance().getPegawaiList()) {
            model.addRow(new Object[]{
                p.getIdPegawai(),
                p.getNamaPegawai(),
                p.getUsername(),
                p.getNoTelp(),
                p.getRole(),
                p.getDetailRole() != null && !p.getDetailRole().trim().isEmpty() ? p.getDetailRole() : "-"
            });
        }
    }

    private void resetPegawaiForm() {
        selectedPegawaiId = null;
        txtNamaPegawai.setText("");
        txtUsernamePgw.setText("");
        txtPasswordPgw.setText("");
        txtNoTelp.setText("");
        if (txtDetailRole != null) txtDetailRole.setText("");
        cmbRole.setSelectedIndex(0);
        updateRoleDetailLabel();
        tblPegawai.clearSelection();
    }

    private void cmbRoleActionPerformed(java.awt.event.ActionEvent evt) {
        updateRoleDetailLabel();
    }

    private void loadBlokComboBox() {
        String selected = cmbBlokLahan.getSelectedItem() == null ? null : cmbBlokLahan.getSelectedItem().toString();
        String commodity = rbSawit.isSelected() ? "Sawit" : "Karet";
        cmbBlokLahan.removeAllItems();
        for (BlokLahan b : DataStore.getInstance().getBlokList()) {
            if (commodity.equalsIgnoreCase(b.getKomoditas())) cmbBlokLahan.addItem(b.toString());
        }
        if (selected != null) cmbBlokLahan.setSelectedItem(selected);
    }

    private void updateRoleDetailLabel() {
        if (lblDetailRole == null || cmbRole == null) return;
        String role = cmbRole.getSelectedItem() == null ? "Petugas" : cmbRole.getSelectedItem().toString();
        if ("Admin".equalsIgnoreCase(role)) {
            lblDetailRole.setText("Bagian Administrasi:");
        } else if ("Direksi".equalsIgnoreCase(role)) {
            lblDetailRole.setText("Jabatan Direksi:");
        } else {
            lblDetailRole.setText("Wilayah Penugasan:");
        }
    }

    private static double parseUserDecimal(String str) {
        if (str == null) return 0;
        String s = str.trim().replace(",", ".");
        return Double.parseDouble(s);
    }

    private Panen buildPanen(String id) {
        String block = cmbBlokLahan.getSelectedItem() == null ? "" : cmbBlokLahan.getSelectedItem().toString();
        model.BlokLahan foundBlok = model.DataStore.getInstance().findBlokByKode(block);
        String commodity = foundBlok != null ? foundBlok.getKomoditas() : (rbSawit.isSelected() ? "Sawit" : "Karet");
        if ("Sawit".equalsIgnoreCase(commodity)) {
            if (!rbSawit.isSelected()) {
                rbSawit.setSelected(true);
                updateKomoditasLabels();
            }
        } else {
            if (!rbKaret.isSelected()) {
                rbKaret.setSelected(true);
                updateKomoditasLabels();
            }
        }
        String input1 = txtInput1.getText().trim();
        String input2 = txtInput2.getText().trim();
        String rejectText = txtTidakLayak.getText().trim();
        String thnTanam = txtTahunTanamPanen.getText().trim();
        String date = txtTanggalPanen.getText().trim();
        if (block.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Blok lahan wajib dipilih dan tidak boleh kosong!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (input1.isEmpty() || !InputValidator.isNonNegativeNumber(input1)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Kolom " + lblInput1.getText().replace(":", "") + " wajib diisi dan berupa angka non-negatif!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtInput1.requestFocus();
            return null;
        }
        if (input2.isEmpty() || !InputValidator.isNonNegativeNumber(input2)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Kolom " + lblInput2.getText().replace(":", "") + " wajib diisi dan berupa angka non-negatif!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtInput2.requestFocus();
            return null;
        }
        if (rejectText.isEmpty() || !InputValidator.isNonNegativeNumber(rejectText)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Hasil tidak layak wajib diisi dan harus berupa angka non-negatif (isi 0 jika tidak ada reject)!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtTidakLayak.requestFocus();
            return null;
        }
        if (!InputValidator.isValidTahunTanam(thnTanam)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Tahun tanam harus 4 digit antara tahun " + config.Constants.TAHUN_TANAM_MIN + " s.d. " + java.time.LocalDate.now().getYear() + "!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtTahunTanamPanen.requestFocus();
            return null;
        }
        if (!InputValidator.isValidPastOrTodayDate(date)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Tanggal panen wajib diisi format YYYY-MM-DD yang valid dan tidak boleh di masa depan (maksimal hari ini)!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtTanggalPanen.requestFocus();
            return null;
        }
        double first = Double.parseDouble(InputValidator.normalizeNumberInput(input1));
        double second = Double.parseDouble(InputValidator.normalizeNumberInput(input2));
        double reject = Double.parseDouble(InputValidator.normalizeNumberInput(rejectText));

        if ("Karet".equalsIgnoreCase(commodity)) {
            if (second < 0 || second > 100) {
                JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Kadar air karet harus antara 0% hingga 100%!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                txtInput2.requestFocus();
                return null;
            }
            if (second > first) {
                JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nilai kadar air (" + second + ") tidak boleh melebihi berat kotor karet (" + first + " kg)!</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                txtInput2.requestFocus();
                return null;
            }
        }

        double total = "Sawit".equalsIgnoreCase(commodity) ? Panen.hitungTotalSawit(first, second) : Panen.hitungKaretBersih(first, second);
        double maxRejectAllowed = "Sawit".equalsIgnoreCase(commodity) ? total : first;
        if (total <= 0 || reject > maxRejectAllowed) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 320px;'>Total panen harus lebih dari nol dan hasil tidak layak tidak boleh melebihi total panen kotor (" + maxRejectAllowed + " Kg).</div></html>", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Panen panen = new Panen(id, date, block, commodity, first, second, total, reject, "", thnTanam);
        panen.setKualitas(panen.tentukanKualitas());
        return panen;
    }

    public void refreshPanenTable() {
        DefaultTableModel model = (DefaultTableModel) tblPanen.getModel();
        model.setRowCount(0);
        for (Panen p : DataStore.getInstance().getPanenList()) {
            model.addRow(new Object[]{
                p.getIdPanen(),
                p.getTanggal(),
                p.getBlokLahan(),
                p.getKomoditas(),
                p.getKualitas(),
                p.getTahunTanam(),
                df.format(p.getTotalPanen())
            });
        }
    }

    private void resetPanenForm() {
        selectedPanenId = null;
        rbSawit.setSelected(true);
        updateKomoditasLabels();
        loadBlokComboBox();
        if (cmbBlokLahan.getItemCount() > 0) cmbBlokLahan.setSelectedIndex(0);
        txtInput1.setText("");
        txtInput2.setText("");
        txtTidakLayak.setText("");
        txtTahunTanamPanen.setText("");
        txtTanggalPanen.setText(LocalDate.now().toString());
        tblPanen.clearSelection();
    }

    private void updateKomoditasLabels() {
        if (rbSawit.isSelected()) {
            lblInput1.setText("Jumlah Berat Total Tandan (Kg):");
            lblInput2.setText("Berat Brondolan (Kg):");
        } else {
            lblInput1.setText("Berat Kotor Karet (Kg):");
            lblInput2.setText("Kadar Air Karet (%):");
        }
    }

    public void refreshRekapTable() {
        btnTampilkanRekapActionPerformed(null);
    }

    public void refreshEvalTable() {
        DefaultTableModel model = (DefaultTableModel) tblEvaluasi.getModel();
        model.setRowCount(0);
        int no = 1;
        for (Evaluasi ev : DataStore.getInstance().getEvaluasiList()) {
            model.addRow(new Object[]{
                no++,
                ev.getTglAwal() + " s/d " + ev.getTglAkhir(),
                df.format(ev.getTotalPanen()) + " Kg (Rata-rata: " + df.format(ev.getRataRataPerBulan()) + " Kg/bln)",
                df.format(ev.getPersenTidakLayak()) + "%",
                ev.getStatus(),
                ev.getCatatanTindakLanjut(),
                ev.getCatatanEvaluasi(),
                ev.getCatatanPetugas()
            });
        }
    }

    private void resetEvalForm() {
        selectedEvalId = null;
        LocalDate today = LocalDate.now();
        txtEvalAwal.setText(today.withDayOfMonth(1).toString());
        txtEvalAkhir.setText(today.toString());
        lblTotalBulan.setText("0.00 Kg");
        lblPersenTidakLayak.setText("0.00%");
        cmbStatusEval.setSelectedItem("Proses");
        txtCatatanTindakLanjut.setText("");
        if (txtCatatanEvaluasi != null) {
            txtCatatanEvaluasi.setText("");
        }
        if (txtCatatanPegawaiView != null) {
            txtCatatanPegawaiView.setText("");
        }
        tblEvaluasi.clearSelection();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnGroupKomoditas = new javax.swing.ButtonGroup();
        pnlHeader = new javax.swing.JPanel();
        lblLogoHeader = new javax.swing.JLabel();
        lblUserInfo = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        tabMain = new javax.swing.JTabbedPane();
        pnlTabBlok = new javax.swing.JPanel();
        splitBlok = new javax.swing.JSplitPane();
        pnlFormBlok = new javax.swing.JPanel();
        lblNamaLahan = new javax.swing.JLabel();
        txtNamaLahan = new javax.swing.JTextField();
        lblLuasLahan = new javax.swing.JLabel();
        txtLuasLahan = new javax.swing.JTextField();
        lblKomoditasBlok = new javax.swing.JLabel();
        cmbKomoditasBlok = new javax.swing.JComboBox<>();
        btnSimpanBlok = new javax.swing.JButton();
        btnPerbaruiBlok = new javax.swing.JButton();
        btnHapusBlok = new javax.swing.JButton();
        btnResetBlok = new javax.swing.JButton();
        pnlTabelBlok = new javax.swing.JPanel();
        lblDaftarBlok = new javax.swing.JLabel();
        scrollBlok = new javax.swing.JScrollPane();
        tblBlokLahan = new javax.swing.JTable();
        pnlTabPegawai = new javax.swing.JPanel();
        splitPegawai = new javax.swing.JSplitPane();
        pnlFormPegawai = new javax.swing.JPanel();
        lblNamaPegawai = new javax.swing.JLabel();
        txtNamaPegawai = new javax.swing.JTextField();
        lblUsernamePgw = new javax.swing.JLabel();
        txtUsernamePgw = new javax.swing.JTextField();
        lblPasswordPgw = new javax.swing.JLabel();
        txtPasswordPgw = new javax.swing.JPasswordField();
        lblNoTelp = new javax.swing.JLabel();
        txtNoTelp = new javax.swing.JTextField();
        lblRole = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();
        lblDetailRole = new javax.swing.JLabel();
        txtDetailRole = new javax.swing.JTextField();
        btnSimpanPgw = new javax.swing.JButton();
        btnPerbaruiPgw = new javax.swing.JButton();
        btnHapusPgw = new javax.swing.JButton();
        btnResetPgw = new javax.swing.JButton();
        chkShowPasswordPgw = new javax.swing.JCheckBox();
        pnlTabelPegawai = new javax.swing.JPanel();
        lblDaftarPegawai = new javax.swing.JLabel();
        scrollPegawai = new javax.swing.JScrollPane();
        tblPegawai = new javax.swing.JTable();
        pnlTabPanen = new javax.swing.JPanel();
        splitPanen = new javax.swing.JSplitPane();
        pnlFormPanen = new javax.swing.JPanel();
        lblKomoditas = new javax.swing.JLabel();
        rbSawit = new javax.swing.JRadioButton();
        rbKaret = new javax.swing.JRadioButton();
        lblBlok = new javax.swing.JLabel();
        cmbBlokLahan = new javax.swing.JComboBox<>();
        lblInput1 = new javax.swing.JLabel();
        txtInput1 = new javax.swing.JTextField();
        lblInput2 = new javax.swing.JLabel();
        txtInput2 = new javax.swing.JTextField();
        lblTidakLayak = new javax.swing.JLabel();
        txtTidakLayak = new javax.swing.JTextField();
        lblTahunTanamPanen = new javax.swing.JLabel();
        txtTahunTanamPanen = new javax.swing.JTextField();
        lblTanggal = new javax.swing.JLabel();
        txtTanggalPanen = new DateTextField();
        btnSimpan = new javax.swing.JButton();
        btnPerbarui = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        pnlTabelPanen = new javax.swing.JPanel();
        lblDaftarPanen = new javax.swing.JLabel();
        scrollPanen = new javax.swing.JScrollPane();
        tblPanen = new javax.swing.JTable();
        pnlTabRekap = new javax.swing.JPanel();
        splitRekap = new javax.swing.JSplitPane();
        pnlFilterRekap = new javax.swing.JPanel();
        lblModeRekap = new javax.swing.JLabel();
        cmbModeRekap = new javax.swing.JComboBox<>();
        lblFilterKomoditas = new javax.swing.JLabel();
        cmbFilterKomoditas = new javax.swing.JComboBox<>();
        lblFilterBlok = new javax.swing.JLabel();
        cmbFilterBlok = new javax.swing.JComboBox<>();
        lblTglAwal = new javax.swing.JLabel();
        txtTglAwal = new DateTextField();
        lblTglAkhir = new javax.swing.JLabel();
        txtTglAkhir = new DateTextField();
        btnPilihBlok = new javax.swing.JButton();
        btnTampilkanRekap = new javax.swing.JButton();
        btnResetRekap = new javax.swing.JButton();
        pnlTabelRekap = new javax.swing.JPanel();
        lblDaftarRekap = new javax.swing.JLabel();
        scrollRekap = new javax.swing.JScrollPane();
        tblRekap = new javax.swing.JTable();
        lblTotalRekap = new javax.swing.JLabel();
        pnlTabEval = new javax.swing.JPanel();
        splitEval = new javax.swing.JSplitPane();
        pnlFormEval = new javax.swing.JPanel();
        lblEvalPeriode = new javax.swing.JLabel();
        lblEvalAwal = new javax.swing.JLabel();
        txtEvalAwal = new DateTextField();
        lblEvalAkhir = new javax.swing.JLabel();
        txtEvalAkhir = new DateTextField();
        btnHitungMetrik = new javax.swing.JButton();
        pnlMetrikCard = new javax.swing.JPanel();
        lblTitleTotalBulan = new javax.swing.JLabel();
        lblTotalBulan = new javax.swing.JLabel();
        lblTitlePersen = new javax.swing.JLabel();
        lblPersenTidakLayak = new javax.swing.JLabel();
        lblStatusEval = new javax.swing.JLabel();
        cmbStatusEval = new javax.swing.JComboBox<>();
        lblCatatan = new javax.swing.JLabel();
        scrollCatatan = new javax.swing.JScrollPane();
        txtCatatanTindakLanjut = new javax.swing.JTextArea();
        lblCatatanEvaluasi = new javax.swing.JLabel();
        scrollCatatanEvaluasi = new javax.swing.JScrollPane();
        txtCatatanEvaluasi = new javax.swing.JTextArea();
        lblCatatanPegawaiView = new javax.swing.JLabel();
        scrollCatatanPegawaiView = new javax.swing.JScrollPane();
        txtCatatanPegawaiView = new javax.swing.JTextArea();
        btnSimpanEval = new javax.swing.JButton();
        btnPerbaruiEval = new javax.swing.JButton();
        btnHapusEval = new javax.swing.JButton();
        btnResetEval = new javax.swing.JButton();
        pnlTabelEval = new javax.swing.JPanel();
        lblDaftarEval = new javax.swing.JLabel();
        scrollEval = new javax.swing.JScrollPane();
        tblEvaluasi = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CanopyONE - Dashboard Administrator");

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(229, 231, 235)));

        lblLogoHeader.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblLogoHeader.setForeground(new java.awt.Color(21, 94, 239));
        lblLogoHeader.setText("CanopyONE Panel Admin");

        lblUserInfo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblUserInfo.setForeground(new java.awt.Color(75, 85, 99));
        lblUserInfo.setText("Akses Penuh Sistem Manajemen Panen & Kebun");

        btnLogout.setBackground(new java.awt.Color(239, 68, 68));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Logout");
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogoHeader)
                    .addComponent(lblUserInfo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblLogoHeader)
                        .addGap(2, 2, 2)
                        .addComponent(lblUserInfo)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        tabMain.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        splitBlok.setDividerLocation(400);
        splitBlok.setDividerSize(6);

        pnlFormBlok.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormBlok.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblNamaLahan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNamaLahan.setText("Nama Blok / Lahan:");

        txtNamaLahan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblLuasLahan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLuasLahan.setText("Luas Lahan (Ha):");

        txtLuasLahan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblKomoditasBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblKomoditasBlok.setText("Komoditas Lahan:");

        cmbKomoditasBlok.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbKomoditasBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbKomoditasBlokActionPerformed(evt);
            }
        });

        btnSimpanBlok.setBackground(new java.awt.Color(21, 94, 239));
        btnSimpanBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpanBlok.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanBlok.setText("Tambah");
        btnSimpanBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanBlokActionPerformed(evt);
            }
        });

        btnPerbaruiBlok.setBackground(new java.awt.Color(245, 158, 11));
        btnPerbaruiBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPerbaruiBlok.setForeground(new java.awt.Color(255, 255, 255));
        btnPerbaruiBlok.setText("Perbarui");
        btnPerbaruiBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPerbaruiBlokActionPerformed(evt);
            }
        });

        btnHapusBlok.setBackground(new java.awt.Color(239, 68, 68));
        btnHapusBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapusBlok.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusBlok.setText("Hapus");
        btnHapusBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusBlokActionPerformed(evt);
            }
        });

        btnResetBlok.setBackground(new java.awt.Color(107, 114, 128));
        btnResetBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnResetBlok.setForeground(new java.awt.Color(255, 255, 255));
        btnResetBlok.setText("Reset");
        btnResetBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetBlokActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormBlokLayout = new javax.swing.GroupLayout(pnlFormBlok);
        pnlFormBlok.setLayout(pnlFormBlokLayout);
        pnlFormBlokLayout.setHorizontalGroup(
            pnlFormBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormBlokLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNamaLahan)
                    .addComponent(txtLuasLahan)
                    .addComponent(cmbKomoditasBlok, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFormBlokLayout.createSequentialGroup()
                        .addGroup(pnlFormBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNamaLahan)
                            .addComponent(lblLuasLahan)
                            .addComponent(lblKomoditasBlok))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlFormBlokLayout.createSequentialGroup()
                        .addComponent(btnSimpanBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPerbaruiBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnResetBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 74, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFormBlokLayout.setVerticalGroup(
            pnlFormBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormBlokLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblNamaLahan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNamaLahan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblLuasLahan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtLuasLahan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblKomoditasBlok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbKomoditasBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(pnlFormBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPerbaruiBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(155, Short.MAX_VALUE))
        );

        splitBlok.setLeftComponent(pnlFormBlok);

        pnlTabelBlok.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelBlok.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblDaftarBlok.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDaftarBlok.setText("Daftar Blok Lahan Perkebunan:");

        tblBlokLahan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblBlokLahan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode Blok", "Nama Blok / Lahan", "Luas Lahan (Ha)", "Komoditas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBlokLahan.setRowHeight(26);
        scrollBlok.setViewportView(tblBlokLahan);

        javax.swing.GroupLayout pnlTabelBlokLayout = new javax.swing.GroupLayout(pnlTabelBlok);
        pnlTabelBlok.setLayout(pnlTabelBlokLayout);
        pnlTabelBlokLayout.setHorizontalGroup(
            pnlTabelBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelBlokLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollBlok, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
                    .addGroup(pnlTabelBlokLayout.createSequentialGroup()
                        .addComponent(lblDaftarBlok)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTabelBlokLayout.setVerticalGroup(
            pnlTabelBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelBlokLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarBlok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollBlok, javax.swing.GroupLayout.DEFAULT_SIZE, 507, Short.MAX_VALUE)
                .addContainerGap())
        );

        splitBlok.setRightComponent(pnlTabelBlok);

        javax.swing.GroupLayout pnlTabBlokLayout = new javax.swing.GroupLayout(pnlTabBlok);
        pnlTabBlok.setLayout(pnlTabBlokLayout);
        pnlTabBlokLayout.setHorizontalGroup(
            pnlTabBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitBlok)
        );
        pnlTabBlokLayout.setVerticalGroup(
            pnlTabBlokLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitBlok)
        );

        tabMain.addTab("Kelola Blok Lahan", pnlTabBlok);

        splitPegawai.setDividerLocation(400);
        splitPegawai.setDividerSize(6);

        pnlFormPegawai.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormPegawai.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblNamaPegawai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNamaPegawai.setText("Nama Pegawai:");

        txtNamaPegawai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblUsernamePgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUsernamePgw.setText("Username:");

        txtUsernamePgw.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblPasswordPgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPasswordPgw.setText("Password:");

        txtPasswordPgw.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblNoTelp.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNoTelp.setText("No Telepon / WhatsApp:");

        txtNoTelp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblRole.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblRole.setText("Hak Akses / Role:");

        cmbRole.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbRole.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbRoleActionPerformed(evt);
            }
        });

        lblDetailRole.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDetailRole.setText("Wilayah Penugasan:");

        txtDetailRole.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnSimpanPgw.setBackground(new java.awt.Color(21, 94, 239));
        btnSimpanPgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpanPgw.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanPgw.setText("Tambah");
        btnSimpanPgw.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanPgwActionPerformed(evt);
            }
        });

        btnPerbaruiPgw.setBackground(new java.awt.Color(245, 158, 11));
        btnPerbaruiPgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPerbaruiPgw.setForeground(new java.awt.Color(255, 255, 255));
        btnPerbaruiPgw.setText("Perbarui");
        btnPerbaruiPgw.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPerbaruiPgwActionPerformed(evt);
            }
        });

        btnHapusPgw.setBackground(new java.awt.Color(239, 68, 68));
        btnHapusPgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapusPgw.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusPgw.setText("Hapus");
        btnHapusPgw.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusPgwActionPerformed(evt);
            }
        });

        btnResetPgw.setBackground(new java.awt.Color(107, 114, 128));
        btnResetPgw.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnResetPgw.setForeground(new java.awt.Color(255, 255, 255));
        btnResetPgw.setText("Reset");
        btnResetPgw.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPgwActionPerformed(evt);
            }
        });

        chkShowPasswordPgw.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        chkShowPasswordPgw.setText("Lihat Password");
        chkShowPasswordPgw.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkShowPasswordPgwActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormPegawaiLayout = new javax.swing.GroupLayout(pnlFormPegawai);
        pnlFormPegawai.setLayout(pnlFormPegawaiLayout);
        pnlFormPegawaiLayout.setHorizontalGroup(
            pnlFormPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPegawaiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNamaPegawai)
                    .addComponent(txtUsernamePgw)
                    .addComponent(txtPasswordPgw)
                    .addComponent(txtNoTelp)
                    .addComponent(cmbRole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDetailRole)
                    .addGroup(pnlFormPegawaiLayout.createSequentialGroup()
                        .addComponent(btnSimpanPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPerbaruiPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnResetPgw, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE))
                    .addGroup(pnlFormPegawaiLayout.createSequentialGroup()
                        .addGroup(pnlFormPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(chkShowPasswordPgw)
                            .addComponent(lblNamaPegawai)
                            .addComponent(lblUsernamePgw)
                            .addComponent(lblPasswordPgw)
                            .addComponent(lblNoTelp)
                            .addComponent(lblRole)
                            .addComponent(lblDetailRole))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFormPegawaiLayout.setVerticalGroup(
            pnlFormPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPegawaiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblNamaPegawai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNamaPegawai, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblUsernamePgw)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUsernamePgw, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPasswordPgw)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPasswordPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkShowPasswordPgw)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNoTelp)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNoTelp, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRole)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDetailRole)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDetailRole, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(pnlFormPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPerbaruiPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetPgw, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(155, Short.MAX_VALUE))
        );

        splitPegawai.setLeftComponent(pnlFormPegawai);

        pnlTabelPegawai.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelPegawai.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblDaftarPegawai.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDaftarPegawai.setText("Daftar Akun Pegawai & Pengguna:");

        tblPegawai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblPegawai.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Pegawai", "Nama Pegawai", "Username", "No. Telepon", "Role", "Penugasan / Jabatan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPegawai.setRowHeight(26);
        scrollPegawai.setViewportView(tblPegawai);

        javax.swing.GroupLayout pnlTabelPegawaiLayout = new javax.swing.GroupLayout(pnlTabelPegawai);
        pnlTabelPegawai.setLayout(pnlTabelPegawaiLayout);
        pnlTabelPegawaiLayout.setHorizontalGroup(
            pnlTabelPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelPegawaiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPegawai, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
                    .addGroup(pnlTabelPegawaiLayout.createSequentialGroup()
                        .addComponent(lblDaftarPegawai)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTabelPegawaiLayout.setVerticalGroup(
            pnlTabelPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelPegawaiLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarPegawai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollPegawai, javax.swing.GroupLayout.DEFAULT_SIZE, 507, Short.MAX_VALUE)
                .addContainerGap())
        );

        splitPegawai.setRightComponent(pnlTabelPegawai);

        javax.swing.GroupLayout pnlTabPegawaiLayout = new javax.swing.GroupLayout(pnlTabPegawai);
        pnlTabPegawai.setLayout(pnlTabPegawaiLayout);
        pnlTabPegawaiLayout.setHorizontalGroup(
            pnlTabPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitPegawai)
        );
        pnlTabPegawaiLayout.setVerticalGroup(
            pnlTabPegawaiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitPegawai)
        );

        tabMain.addTab("Kelola Data Pegawai", pnlTabPegawai);

        splitPanen.setDividerLocation(400);
        splitPanen.setDividerSize(6);

        pnlFormPanen.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormPanen.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblKomoditas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblKomoditas.setText("Komoditas Panen:");

        btnGroupKomoditas.add(rbSawit);
        rbSawit.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rbSawit.setSelected(true);
        rbSawit.setText("Kelapa Sawit");
        rbSawit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbSawitActionPerformed(evt);
            }
        });

        btnGroupKomoditas.add(rbKaret);
        rbKaret.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        rbKaret.setText("Karet");
        rbKaret.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbKaretActionPerformed(evt);
            }
        });

        lblBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBlok.setText("Pilih Blok Lahan:");

        cmbBlokLahan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblInput1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInput1.setText("Jumlah Berat Total Tandan (Kg):");

        txtInput1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblInput2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblInput2.setText("Jumlah Brondolan (Kg):");

        txtInput2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblTidakLayak.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTidakLayak.setText("Hasil Panen Tidak Layak (Kg):");

        txtTidakLayak.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblTahunTanamPanen.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTahunTanamPanen.setText("Tahun Tanam Produk:");

        txtTahunTanamPanen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblTanggal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTanggal.setText("Tanggal Panen (YYYY-MM-DD):");

        txtTanggalPanen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnSimpan.setBackground(new java.awt.Color(21, 94, 239));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan Panen");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnPerbarui.setBackground(new java.awt.Color(245, 158, 11));
        btnPerbarui.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPerbarui.setForeground(new java.awt.Color(255, 255, 255));
        btnPerbarui.setText("Perbarui");
        btnPerbarui.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPerbaruiActionPerformed(evt);
            }
        });

        btnHapus.setBackground(new java.awt.Color(239, 68, 68));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        btnReset.setBackground(new java.awt.Color(107, 114, 128));
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnReset.setForeground(new java.awt.Color(255, 255, 255));
        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormPanenLayout = new javax.swing.GroupLayout(pnlFormPanen);
        pnlFormPanen.setLayout(pnlFormPanenLayout);
        pnlFormPanenLayout.setHorizontalGroup(
            pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPanenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbBlokLahan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtInput1)
                    .addComponent(txtInput2)
                    .addComponent(txtTidakLayak)
                    .addComponent(txtTahunTanamPanen)
                    .addComponent(txtTanggalPanen)
                    .addGroup(pnlFormPanenLayout.createSequentialGroup()
                        .addGroup(pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKomoditas)
                            .addGroup(pnlFormPanenLayout.createSequentialGroup()
                                .addComponent(rbSawit)
                                .addGap(18, 18, 18)
                                .addComponent(rbKaret))
                            .addComponent(lblBlok)
                            .addComponent(lblInput1)
                            .addComponent(lblInput2)
                            .addComponent(lblTidakLayak)
                            .addComponent(lblTahunTanamPanen)
                            .addComponent(lblTanggal))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlFormPanenLayout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPerbarui, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReset, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFormPanenLayout.setVerticalGroup(
            pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormPanenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblKomoditas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbSawit)
                    .addComponent(rbKaret))
                .addGap(12, 12, 12)
                .addComponent(lblBlok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbBlokLahan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblInput1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtInput1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblInput2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtInput2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTidakLayak)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTidakLayak, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTahunTanamPanen)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTahunTanamPanen, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTanggal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTanggalPanen, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addGroup(pnlFormPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPerbarui, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(87, Short.MAX_VALUE))
        );

        splitPanen.setLeftComponent(pnlFormPanen);

        pnlTabelPanen.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelPanen.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblDaftarPanen.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDaftarPanen.setText("Daftar Hasil Panen:");

        tblPanen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblPanen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Panen", "Tanggal", "Blok Lahan", "Komoditas", "Kualitas", "Tahun Tanam", "Berat Bersih (Kg)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPanen.setRowHeight(26);
        scrollPanen.setViewportView(tblPanen);

        javax.swing.GroupLayout pnlTabelPanenLayout = new javax.swing.GroupLayout(pnlTabelPanen);
        pnlTabelPanen.setLayout(pnlTabelPanenLayout);
        pnlTabelPanenLayout.setHorizontalGroup(
            pnlTabelPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelPanenLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPanen, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
                    .addComponent(lblDaftarPanen))
                .addContainerGap())
        );
        pnlTabelPanenLayout.setVerticalGroup(
            pnlTabelPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelPanenLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarPanen)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollPanen, javax.swing.GroupLayout.DEFAULT_SIZE, 487, Short.MAX_VALUE)
                .addContainerGap())
        );

        splitPanen.setRightComponent(pnlTabelPanen);

        javax.swing.GroupLayout pnlTabPanenLayout = new javax.swing.GroupLayout(pnlTabPanen);
        pnlTabPanen.setLayout(pnlTabPanenLayout);
        pnlTabPanenLayout.setHorizontalGroup(
            pnlTabPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitPanen)
        );
        pnlTabPanenLayout.setVerticalGroup(
            pnlTabPanenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitPanen)
        );

        tabMain.addTab("Kelola Data Panen", pnlTabPanen);

        splitRekap.setDividerLocation(380);
        splitRekap.setDividerSize(6);

        pnlFilterRekap.setBackground(new java.awt.Color(255, 255, 255));
        pnlFilterRekap.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblModeRekap.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblModeRekap.setText("Mode Rekapitulasi:");

        cmbModeRekap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblFilterKomoditas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFilterKomoditas.setText("Filter Komoditas:");

        cmbFilterKomoditas.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblFilterBlok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFilterBlok.setText("Filter Mutu Panen:");

        cmbFilterBlok.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblTglAwal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTglAwal.setText("Tanggal Awal (YYYY-MM-DD):");

        txtTglAwal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTglAwal.setText("2026-10-01");

        lblTglAkhir.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTglAkhir.setText("Tanggal Akhir (YYYY-MM-DD):");

        txtTglAkhir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTglAkhir.setText("2026-10-31");

        btnPilihBlok.setText("Pilih Blok Lahan (Semua)");
        btnPilihBlok.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPilihBlokActionPerformed(evt);
            }
        });

        btnTampilkanRekap.setBackground(new java.awt.Color(21, 94, 239));
        btnTampilkanRekap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTampilkanRekap.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilkanRekap.setText("Tampilkan Rekapitulasi");
        btnTampilkanRekap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTampilkanRekapActionPerformed(evt);
            }
        });

        btnResetRekap.setBackground(new java.awt.Color(107, 114, 128));
        btnResetRekap.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnResetRekap.setForeground(new java.awt.Color(255, 255, 255));
        btnResetRekap.setText("Reset Filter");
        btnResetRekap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetRekapActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFilterRekapLayout = new javax.swing.GroupLayout(pnlFilterRekap);
        pnlFilterRekap.setLayout(pnlFilterRekapLayout);
        pnlFilterRekapLayout.setHorizontalGroup(
            pnlFilterRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterRekapLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFilterRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbModeRekap, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbFilterKomoditas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbFilterBlok, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPilihBlok, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTglAwal)
                    .addComponent(txtTglAkhir)
                    .addComponent(btnTampilkanRekap, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnResetRekap, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlFilterRekapLayout.createSequentialGroup()
                        .addGroup(pnlFilterRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblModeRekap)
                            .addComponent(lblFilterKomoditas)
                            .addComponent(lblFilterBlok)
                            .addComponent(lblTglAwal)
                            .addComponent(lblTglAkhir))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFilterRekapLayout.setVerticalGroup(
            pnlFilterRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterRekapLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblModeRekap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbModeRekap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblFilterKomoditas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterKomoditas, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblFilterBlok)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbFilterBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPilihBlok, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTglAwal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTglAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTglAkhir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTglAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnTampilkanRekap, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnResetRekap, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(140, Short.MAX_VALUE))
        );

        splitRekap.setLeftComponent(pnlFilterRekap);

        pnlTabelRekap.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelRekap.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblDaftarRekap.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDaftarRekap.setText("Hasil Rekapitulasi Panen:");

        tblRekap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblRekap.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Panen", "Tanggal", "Blok Lahan", "Komoditas", "Berat Bersih (Kg)", "Tidak Layak (Kg)", "Kualitas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRekap.setRowHeight(26);
        scrollRekap.setViewportView(tblRekap);

        lblTotalRekap.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalRekap.setForeground(new java.awt.Color(21, 94, 239));
        lblTotalRekap.setText("Total Hasil Panen: 0.00 Kg");

        javax.swing.GroupLayout pnlTabelRekapLayout = new javax.swing.GroupLayout(pnlTabelRekap);
        pnlTabelRekap.setLayout(pnlTabelRekapLayout);
        pnlTabelRekapLayout.setHorizontalGroup(
            pnlTabelRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelRekapLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollRekap, javax.swing.GroupLayout.DEFAULT_SIZE, 752, Short.MAX_VALUE)
                    .addGroup(pnlTabelRekapLayout.createSequentialGroup()
                        .addComponent(lblDaftarRekap)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTabelRekapLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblTotalRekap)))
                .addContainerGap())
        );
        pnlTabelRekapLayout.setVerticalGroup(
            pnlTabelRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelRekapLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarRekap)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollRekap, javax.swing.GroupLayout.DEFAULT_SIZE, 473, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotalRekap)
                .addContainerGap())
        );

        splitRekap.setRightComponent(pnlTabelRekap);

        javax.swing.GroupLayout pnlTabRekapLayout = new javax.swing.GroupLayout(pnlTabRekap);
        pnlTabRekap.setLayout(pnlTabRekapLayout);
        pnlTabRekapLayout.setHorizontalGroup(
            pnlTabRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRekap)
        );
        pnlTabRekapLayout.setVerticalGroup(
            pnlTabRekapLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitRekap)
        );

        tabMain.addTab("Rekapitulasi", pnlTabRekap);

        splitEval.setDividerLocation(340);
        splitEval.setDividerSize(6);

        pnlFormEval.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormEval.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblEvalPeriode.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEvalPeriode.setText("Periode Tanggal Evaluasi:");

        lblEvalAwal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEvalAwal.setText("Dari Tanggal:");

        txtEvalAwal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEvalAwal.setText("2026-10-01");

        lblEvalAkhir.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEvalAkhir.setText("Sampai Tanggal:");

        txtEvalAkhir.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtEvalAkhir.setText("2026-10-31");

        btnHitungMetrik.setBackground(new java.awt.Color(21, 94, 239));
        btnHitungMetrik.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHitungMetrik.setForeground(new java.awt.Color(255, 255, 255));
        btnHitungMetrik.setText("Hitung Metrik");
        btnHitungMetrik.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnHitungMetrik.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHitungMetrikActionPerformed(evt);
            }
        });

        pnlMetrikCard.setBackground(new java.awt.Color(248, 250, 252));
        pnlMetrikCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblTitleTotalBulan.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTitleTotalBulan.setForeground(new java.awt.Color(100, 116, 139));
        lblTitleTotalBulan.setText("TOTAL HASIL PERIODE:");

        lblTotalBulan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalBulan.setForeground(new java.awt.Color(15, 23, 42));
        lblTotalBulan.setText("2,910.00 Kg");

        lblTitlePersen.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTitlePersen.setForeground(new java.awt.Color(100, 116, 139));
        lblTitlePersen.setText("PERSENTASE TIDAK LAYAK:");

        lblPersenTidakLayak.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPersenTidakLayak.setForeground(new java.awt.Color(220, 38, 38));
        lblPersenTidakLayak.setText("3.44%");

        javax.swing.GroupLayout pnlMetrikCardLayout = new javax.swing.GroupLayout(pnlMetrikCard);
        pnlMetrikCard.setLayout(pnlMetrikCardLayout);
        pnlMetrikCardLayout.setHorizontalGroup(
            pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMetrikCardLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitleTotalBulan)
                    .addComponent(lblTotalBulan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitlePersen)
                    .addComponent(lblPersenTidakLayak))
                .addGap(18, 18, 18))
        );
        pnlMetrikCardLayout.setVerticalGroup(
            pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMetrikCardLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitleTotalBulan)
                    .addComponent(lblTitlePersen))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlMetrikCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalBulan)
                    .addComponent(lblPersenTidakLayak))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        lblStatusEval.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblStatusEval.setText("Status Evaluasi :");

        cmbStatusEval.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbStatusEval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbStatusEvalActionPerformed(evt);
            }
        });

        lblCatatan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCatatan.setText("Catatan Tindak Lanjut:");

        txtCatatanTindakLanjut.setColumns(20);
        txtCatatanTindakLanjut.setLineWrap(true);
        txtCatatanTindakLanjut.setRows(2);
        txtCatatanTindakLanjut.setWrapStyleWord(true);
        scrollCatatan.setViewportView(txtCatatanTindakLanjut);

        lblCatatanEvaluasi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCatatanEvaluasi.setText("Catatan Evaluasi:");

        txtCatatanEvaluasi.setColumns(20);
        txtCatatanEvaluasi.setLineWrap(true);
        txtCatatanEvaluasi.setRows(2);
        txtCatatanEvaluasi.setWrapStyleWord(true);
        scrollCatatanEvaluasi.setViewportView(txtCatatanEvaluasi);

        lblCatatanPegawaiView.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCatatanPegawaiView.setText("Catatan Petugas:");

        txtCatatanPegawaiView.setEditable(false);
        txtCatatanPegawaiView.setBackground(new java.awt.Color(241, 245, 249));
        txtCatatanPegawaiView.setColumns(20);
        txtCatatanPegawaiView.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txtCatatanPegawaiView.setLineWrap(true);
        txtCatatanPegawaiView.setRows(2);
        txtCatatanPegawaiView.setWrapStyleWord(true);
        scrollCatatanPegawaiView.setViewportView(txtCatatanPegawaiView);

        btnSimpanEval.setBackground(new java.awt.Color(21, 94, 239));
        btnSimpanEval.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpanEval.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanEval.setText("Simpan Evaluasi");
        btnSimpanEval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanEvalActionPerformed(evt);
            }
        });

        btnPerbaruiEval.setBackground(new java.awt.Color(245, 158, 11));
        btnPerbaruiEval.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPerbaruiEval.setForeground(new java.awt.Color(255, 255, 255));
        btnPerbaruiEval.setText("Perbarui");
        btnPerbaruiEval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPerbaruiEvalActionPerformed(evt);
            }
        });

        btnHapusEval.setBackground(new java.awt.Color(239, 68, 68));
        btnHapusEval.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapusEval.setForeground(new java.awt.Color(255, 255, 255));
        btnHapusEval.setText("Hapus");
        btnHapusEval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusEvalActionPerformed(evt);
            }
        });

        btnResetEval.setBackground(new java.awt.Color(107, 114, 128));
        btnResetEval.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnResetEval.setForeground(new java.awt.Color(255, 255, 255));
        btnResetEval.setText("Reset");
        btnResetEval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetEvalActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlFormEvalLayout = new javax.swing.GroupLayout(pnlFormEval);
        pnlFormEval.setLayout(pnlFormEvalLayout);
        pnlFormEvalLayout.setHorizontalGroup(
            pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormEvalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHitungMetrik, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlMetrikCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbStatusEval, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollCatatan)
                    .addComponent(scrollCatatanEvaluasi)
                    .addComponent(scrollCatatanPegawaiView)
                    .addGroup(pnlFormEvalLayout.createSequentialGroup()
                        .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblEvalAwal)
                            .addComponent(txtEvalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblEvalAkhir)
                            .addComponent(txtEvalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlFormEvalLayout.createSequentialGroup()
                        .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblEvalPeriode)
                            .addComponent(lblStatusEval)
                            .addComponent(lblCatatan)
                            .addComponent(lblCatatanEvaluasi)
                            .addComponent(lblCatatanPegawaiView))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlFormEvalLayout.createSequentialGroup()
                        .addComponent(btnSimpanEval, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnPerbaruiEval, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapusEval, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnResetEval, javax.swing.GroupLayout.PREFERRED_SIZE, 63, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlFormEvalLayout.setVerticalGroup(
            pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormEvalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblEvalPeriode)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEvalAwal)
                    .addComponent(lblEvalAkhir))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEvalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtEvalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnHitungMetrik, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlMetrikCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStatusEval)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbStatusEval, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCatatan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollCatatan, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCatatanEvaluasi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollCatatanEvaluasi, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCatatanPegawaiView)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollCatatanPegawaiView, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlFormEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanEval, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPerbaruiEval, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapusEval, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetEval, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(40, Short.MAX_VALUE))
        );

        splitEval.setLeftComponent(pnlFormEval);

        pnlTabelEval.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabelEval.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblDaftarEval.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDaftarEval.setText("Daftar Riwayat Rekam Evaluasi Hasil Panen:");

        tblEvaluasi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblEvaluasi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No.", "Periode", "Total Panen", "Tidak Layak (%)", "Status", "Catatan Tindak Lanjut", "Catatan Evaluasi", "Catatan Petugas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblEvaluasi.setRowHeight(26);
        scrollEval.setViewportView(tblEvaluasi);

        javax.swing.GroupLayout pnlTabelEvalLayout = new javax.swing.GroupLayout(pnlTabelEval);
        pnlTabelEval.setLayout(pnlTabelEvalLayout);
        pnlTabelEvalLayout.setHorizontalGroup(
            pnlTabelEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelEvalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabelEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollEval, javax.swing.GroupLayout.DEFAULT_SIZE, 712, Short.MAX_VALUE)
                    .addGroup(pnlTabelEvalLayout.createSequentialGroup()
                        .addComponent(lblDaftarEval)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlTabelEvalLayout.setVerticalGroup(
            pnlTabelEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabelEvalLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblDaftarEval)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollEval, javax.swing.GroupLayout.DEFAULT_SIZE, 507, Short.MAX_VALUE)
                .addContainerGap())
        );

        splitEval.setRightComponent(pnlTabelEval);

        javax.swing.GroupLayout pnlTabEvalLayout = new javax.swing.GroupLayout(pnlTabEval);
        pnlTabEval.setLayout(pnlTabEvalLayout);
        pnlTabEvalLayout.setHorizontalGroup(
            pnlTabEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitEval)
        );
        pnlTabEvalLayout.setVerticalGroup(
            pnlTabEvalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(splitEval)
        );

        tabMain.addTab("Evaluasi Panen", pnlTabEval);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabMain)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabMain))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnSimpanBlokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanBlokActionPerformed
        String namaLahan = txtNamaLahan.getText().trim();
        String luasStr = txtLuasLahan.getText().trim();
        String komoditas = cmbKomoditasBlok.getSelectedItem() != null ? cmbKomoditasBlok.getSelectedItem().toString() : "Sawit";
        String kodeBlok = generateKodeBlokOtomatis(komoditas);

        if (namaLahan.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nama blok/lahan tidak boleh kosong. Harap isi dengan nama yang valid.</div></html>", 
                "Kesalahan Input", JOptionPane.WARNING_MESSAGE);
            txtNamaLahan.requestFocus();
            return;
        }

        if (luasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Kolom luas lahan masih kosong.</div></html>", 
                "Kesalahan Input", JOptionPane.WARNING_MESSAGE);
            txtLuasLahan.requestFocus();
            return;
        }

        double luasLahan = 0;
        try {
            luasLahan = Double.parseDouble(luasStr.replace(",", "."));
            if (luasLahan <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Luas lahan harus bernilai angka positif lebih dari 0.</div></html>", 
                    "Kesalahan Nilai", JOptionPane.WARNING_MESSAGE);
                txtLuasLahan.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "<html><div style='width: 320px;'><b>Format Salah:</b> Luas lahan hanya boleh diisi dengan angka (contoh: 12.5 atau 10), tidak boleh mengandung huruf atau karakter teks!</div></html>", 
                "Kesalahan Format Angka", JOptionPane.ERROR_MESSAGE);
            txtLuasLahan.requestFocus();
            return;
        }

        try {
            BlokLahan blokBaru = new BlokLahan(kodeBlok, namaLahan, luasLahan, komoditas);
            DataStore.getInstance().addBlok(blokBaru);
            JOptionPane.showMessageDialog(this, "Data blok lahan berhasil ditambahkan!");
            refreshBlokTable();
            resetBlokForm();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data blok: " + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanBlokActionPerformed

    private void btnPerbaruiBlokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPerbaruiBlokActionPerformed
        if (selectedBlokKode == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih blok pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String nama = txtNamaLahan.getText().trim();
            double luas = parseUserDecimal(txtLuasLahan.getText().trim());
            String kom = cmbKomoditasBlok.getSelectedItem() == null ? "" : cmbKomoditasBlok.getSelectedItem().toString();
            if (nama.isEmpty() || luas <= 0 || kom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama, luas positif, dan komoditas wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            DataStore.getInstance().updateBlok(new BlokLahan(selectedBlokKode, nama, luas, kom));
            JOptionPane.showMessageDialog(this, "Data blok lahan berhasil diperbarui!");
            refreshBlokTable();
            resetBlokForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Luas lahan harus berupa angka valid!", "Format Salah", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnPerbaruiBlokActionPerformed

    private void btnHapusBlokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusBlokActionPerformed
        if (selectedBlokKode == null || selectedBlokKode.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Peringatan:</b> Pilih data blok pada tabel terlebih dahulu sebelum melakukan penghapusan!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<String> panenList = new ArrayList<>();
        for (Panen panen : DataStore.getInstance().getPanenList()) {
            if (panen.getBlokLahan().startsWith(selectedBlokKode + " - ") || panen.getBlokLahan().equalsIgnoreCase(selectedBlokKode)) {
                panenList.add(panen.getIdPanen());
            }
        }
        
        boolean cascade = false;
        if (!panenList.isEmpty()) {
            String sampleIds = String.join(", ", panenList.subList(0, Math.min(3, panenList.size())));
            if (panenList.size() > 3) sampleIds += ", ...";

            String message = "<html><div style='width: 440px;'>" +
                "<h3 style='color: #dc2626; margin: 0 0 8px 0;'>PERINGATAN: DATA MASIH MEMILIKI RELASI!</h3>" +
                "Blok lahan <b>" + selectedBlokKode + "</b> saat ini menampung <b>" + panenList.size() + " rekaman aktivitas panen</b>:<br>" +
                "• Contoh ID Panen: <b>" + sampleIds + "</b><br><br>" +
                "<div style='background-color: #fef2f2; border-left: 4px solid #ef4444; padding: 8px; color: #991b1b;'>" +
                "<b>PERHATIAN HAPUS PAKSA (CASCADE):</b><br>" +
                "Melanjutkan akan <u>menghapus permanen seluruh " + panenList.size() + " data panen</u> di blok ini beserta seluruh data produk panen (sawit/karet) dan riwayat perubahannya dari database!" +
                "</div><br>" +
                "Apakah Anda yakin ingin <b>PAKSA HAPUS (CASCADE)</b> blok ini beserta semua data di dalamnya?</div></html>";

            Object[] options = {"Ya, Hapus Paksa (Cascade)", "Batalkan"};
            int choice = JOptionPane.showOptionDialog(this, message, "Peringatan Bahaya: Hapus Paksa Blok Lahan",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);

            if (choice != 0) {
                return;
            }
            cascade = true;
        } else {
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='width: 340px;'>Apakah Anda yakin ingin menghapus permanen blok lahan <b>" + selectedBlokKode + "</b>?</div></html>",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }
            
        try {
            DataStore.getInstance().deleteBlok(selectedBlokKode, cascade);
            JOptionPane.showMessageDialog(this, "Data blok lahan" + (cascade ? " beserta seluruh data panen terkait" : "") + " berhasil dihapus!");
            refreshBlokTable();
            if (cascade) {
                refreshPanenTable();
                refreshRekapTable();
                loadBlokComboBox();
            }
            resetBlokForm();
            selectedBlokKode = null;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 320px;'><b>Gagal Menghapus Blok Lahan:</b><br>" + ex.getMessage() + "</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnHapusBlokActionPerformed

    private void btnResetBlokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetBlokActionPerformed
        resetBlokForm();
    }//GEN-LAST:event_btnResetBlokActionPerformed

    private void tblBlokLahanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblBlokLahanMouseClicked
        int row = tblBlokLahan.getSelectedRow();
        if (row != -1) {
            selectedBlokKode = tblBlokLahan.getValueAt(row, 0).toString();
            txtNamaLahan.setText(tblBlokLahan.getValueAt(row, 1).toString());
            for (BlokLahan b : DataStore.getInstance().getBlokList()) {
                if (b.getKodeBlok().equalsIgnoreCase(selectedBlokKode)) {
                    txtLuasLahan.setText(String.valueOf(b.getLuasLahan()));
                    break;
                }
            }
            cmbKomoditasBlok.setSelectedItem(tblBlokLahan.getValueAt(row, 3).toString());
        }
    }//GEN-LAST:event_tblBlokLahanMouseClicked

        private void chkShowPasswordPgwActionPerformed(java.awt.event.ActionEvent evt) {
        if (chkShowPasswordPgw.isSelected()) {
            txtPasswordPgw.setEchoChar((char) 0);
        } else {
            txtPasswordPgw.setEchoChar('\u2022');
        }
    }

    private void btnSimpanPgwActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanPgwActionPerformed
        String nama = txtNamaPegawai.getText().trim();
        String user = txtUsernamePgw.getText().trim();
        String pass = new String(txtPasswordPgw.getPassword());
        String telp = txtNoTelp.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        String detailRole = txtDetailRole.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nama lengkap pegawai tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNamaPegawai.requestFocus();
            return;
        }
        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Username pegawai tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtUsernamePgw.requestFocus();
            return;
        }
        if (pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Password pegawai tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtPasswordPgw.requestFocus();
            return;
        }
        if (telp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nomor telepon tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNoTelp.requestFocus();
            return;
        }
        if (detailRole.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Field " + lblDetailRole.getText().replace(":", "") + " tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtDetailRole.requestFocus();
            return;
        }

        for (Pegawai existing : DataStore.getInstance().getPegawaiList()) {
            if (existing.getUsername().equalsIgnoreCase(user)) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan. Silakan gunakan username lain.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                txtUsernamePgw.requestFocus();
                return;
            }
        }

        String newId = DataStore.getInstance().generatePegawaiId();
        DataStore.getInstance().addPegawai(new Pegawai(newId, nama, user, pass, telp, role, detailRole));
        JOptionPane.showMessageDialog(this, "Pegawai berhasil ditambahkan dengan ID: " + newId);
        refreshPegawaiTable();
        resetPegawaiForm();
    }//GEN-LAST:event_btnSimpanPgwActionPerformed

    private void btnPerbaruiPgwActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPerbaruiPgwActionPerformed
        if (selectedPegawaiId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih pegawai pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nama = txtNamaPegawai.getText().trim();
        String user = txtUsernamePgw.getText().trim();
        String pass = new String(txtPasswordPgw.getPassword());
        String telp = txtNoTelp.getText().trim();
        String role = cmbRole.getSelectedItem() == null ? "Petugas" : cmbRole.getSelectedItem().toString();
        String detailRole = txtDetailRole.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nama lengkap pegawai tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNamaPegawai.requestFocus();
            return;
        }
        if (user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Username pegawai tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtUsernamePgw.requestFocus();
            return;
        }
        if (telp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Nomor telepon tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtNoTelp.requestFocus();
            return;
        }
        if (detailRole.isEmpty()) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'><b>Validasi Gagal:</b> Field " + lblDetailRole.getText().replace(":", "") + " tidak boleh kosong!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtDetailRole.requestFocus();
            return;
        }

        for (Pegawai existing : DataStore.getInstance().getPegawaiList()) {
            if (!existing.getIdPegawai().equalsIgnoreCase(selectedPegawaiId) && existing.getUsername().equalsIgnoreCase(user)) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        Pegawai selected = DataStore.getInstance().findPegawaiById(selectedPegawaiId);
        if (selected == null) return;
        if (pass.isEmpty()) pass = selected.getPassword();
        DataStore.getInstance().updatePegawai(new Pegawai(selectedPegawaiId, nama, user, pass, telp, role, detailRole));
        JOptionPane.showMessageDialog(this, "Data pegawai berhasil diperbarui!");
        refreshPegawaiTable();
        resetPegawaiForm();
    }//GEN-LAST:event_btnPerbaruiPgwActionPerformed

    private void btnHapusPgwActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusPgwActionPerformed
        if (selectedPegawaiId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih pegawai pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek keterikatan data pegawai ke transaksi panen
        List<String> panenList = new ArrayList<>();
        try {
            java.sql.Connection conn = config.Koneksi.getKoneksi();
            if (conn != null) {
                try (java.sql.PreparedStatement ps = conn.prepareStatement("SELECT id_panen FROM aktivitas_panen WHERE id_user = ?")) {
                    ps.setString(1, selectedPegawaiId);
                    try (java.sql.ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) panenList.add(rs.getString("id_panen"));
                    }
                }
            }
        } catch (Exception ignored) {}

        boolean cascade = false;
        if (!panenList.isEmpty()) {
            String sampleIds = String.join(", ", panenList.subList(0, Math.min(3, panenList.size())));
            if (panenList.size() > 3) sampleIds += ", ...";

            String message = "<html><div style='width: 440px;'>" +
                "<h3 style='color: #dc2626; margin: 0 0 8px 0;'>PERINGATAN: PEGAWAI MEMILIKI TRANSAKSI AKTIF!</h3>" +
                "Pegawai <b>" + txtNamaPegawai.getText().trim() + " (" + selectedPegawaiId + ")</b> tercatat sebagai penanggung jawab pada <b>" + panenList.size() + " data aktivitas panen</b>:<br>" +
                "• Contoh ID Panen: <b>" + sampleIds + "</b><br><br>" +
                "<div style='background-color: #fef2f2; border-left: 4px solid #ef4444; padding: 8px; color: #991b1b;'>" +
                "<b>PERHATIAN HAPUS PAKSA (CASCADE):</b><br>" +
                "Melanjutkan akan <u>menghapus permanen akun pegawai ini beserta seluruh " + panenList.size() + " data panen</u> yang dicatat olehnya (beserta data produk sawit/karet & riwayat perubahan)!" +
                "</div><br>" +
                "Apakah Anda yakin ingin <b>PAKSA HAPUS (CASCADE)</b> pegawai dan seluruh riwayat panennya?</div></html>";

            Object[] options = {"Ya, Hapus Paksa (Cascade)", "Batalkan"};
            int choice = JOptionPane.showOptionDialog(this, message, "Peringatan Bahaya: Hapus Paksa Pegawai",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);

            if (choice != 0) {
                return;
            }
            cascade = true;
        } else {
            int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='width: 340px;'>Apakah Anda yakin ingin menghapus data pegawai <b>" + txtNamaPegawai.getText().trim() + " (" + selectedPegawaiId + ")</b>?</div></html>",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        try {
            DataStore.getInstance().deletePegawai(selectedPegawaiId, cascade);
            JOptionPane.showMessageDialog(this, "Data pegawai" + (cascade ? " beserta data transaksi terkait" : "") + " berhasil dihapus!");
            refreshPegawaiTable();
            if (cascade) {
                refreshPanenTable();
                refreshRekapTable();
            }
            resetPegawaiForm();
            selectedPegawaiId = null;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 320px;'><b>Gagal Menghapus Pegawai:</b><br>" + ex.getMessage() + "</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnHapusPgwActionPerformed

    private void btnResetPgwActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPgwActionPerformed
        resetPegawaiForm();
    }//GEN-LAST:event_btnResetPgwActionPerformed

    private void tblPegawaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPegawaiMouseClicked
        int row = tblPegawai.getSelectedRow();
        if (row != -1) {
            selectedPegawaiId = tblPegawai.getValueAt(row, 0).toString();
            txtNamaPegawai.setText(tblPegawai.getValueAt(row, 1).toString());
            txtUsernamePgw.setText(tblPegawai.getValueAt(row, 2).toString());
            txtNoTelp.setText(tblPegawai.getValueAt(row, 3).toString());
            cmbRole.setSelectedItem(tblPegawai.getValueAt(row, 4).toString());
            updateRoleDetailLabel();
            for (Pegawai p : DataStore.getInstance().getPegawaiList()) {
                if (p.getIdPegawai().equalsIgnoreCase(selectedPegawaiId)) {
                    txtDetailRole.setText(p.getDetailRole() != null ? p.getDetailRole() : "");
                    break;
                }
            }
        }
    }//GEN-LAST:event_tblPegawaiMouseClicked

    private void rbSawitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbSawitActionPerformed
        updateKomoditasLabels();
        loadBlokComboBox();
    }//GEN-LAST:event_rbSawitActionPerformed

    private void rbKaretActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbKaretActionPerformed
        updateKomoditasLabels();
        loadBlokComboBox();
    }//GEN-LAST:event_rbKaretActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        Panen panen = buildPanen("");
        if (panen == null) return;
        String newId = DataStore.getInstance().generatePanenId();
        panen.setIdPanen(newId);

        btnSimpan.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                DataStore.getInstance().addPanen(panen);
                return null;
            }

            @Override
            protected void done() {
                btnSimpan.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                JOptionPane.showMessageDialog(AdminFrame.this, "Data panen berhasil disimpan dengan ID: " + util.UiStyles.escapeHtml(newId));
                refreshPanenTable();
                refreshRekapTable();
                resetPanenForm();
            }
        }.execute();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnPerbaruiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPerbaruiActionPerformed
        if (selectedPanenId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih data panen pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Panen panen = buildPanen(selectedPanenId);
        if (panen == null) return;

        btnPerbarui.setEnabled(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

        new javax.swing.SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return DataStore.getInstance().updatePanen(panen);
            }

            @Override
            protected void done() {
                btnPerbarui.setEnabled(true);
                setCursor(java.awt.Cursor.getDefaultCursor());
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(AdminFrame.this, "Data panen " + util.UiStyles.escapeHtml(selectedPanenId) + " berhasil diperbarui!");
                        refreshPanenTable();
                        refreshRekapTable();
                        resetPanenForm();
                    } else {
                        JOptionPane.showMessageDialog(AdminFrame.this, "Gagal memperbarui data panen.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(AdminFrame.this, "Terjadi kesalahan: " + util.UiStyles.escapeHtml(e.getMessage()), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnPerbaruiActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        if (selectedPanenId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih data panen pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='width: 350px;'>Apakah Anda yakin ingin menghapus data panen <b>" + util.UiStyles.escapeHtml(selectedPanenId) + "</b>?<br><br>" +
            "<small style='color: #475569;'>Catatan: Rincian produk panen (sawit/karet) serta riwayat perubahan terkait akan ikut dibersihkan secara otomatis.</small></div></html>",
            "Konfirmasi Hapus Panen",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            btnHapus.setEnabled(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));

            new javax.swing.SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return DataStore.getInstance().deletePanen(selectedPanenId);
                }

                @Override
                protected void done() {
                    btnHapus.setEnabled(true);
                    setCursor(java.awt.Cursor.getDefaultCursor());
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(AdminFrame.this, "Data berhasil dihapus!");
                            refreshPanenTable();
                            refreshRekapTable();
                            resetPanenForm();
                            selectedPanenId = null;
                        } else {
                            JOptionPane.showMessageDialog(AdminFrame.this, "Gagal menghapus data panen.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(AdminFrame.this, "<html><div style='width: 320px;'><b>Gagal Menghapus Panen:</b><br>" + util.UiStyles.escapeHtml(ex.getMessage()) + "</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }.execute();
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        resetPanenForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void tblPanenMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPanenMouseClicked
        int selectedRow = tblPanen.getSelectedRow();
        if (selectedRow != -1) {
            selectedPanenId = tblPanen.getValueAt(selectedRow, 0).toString();
            txtTanggalPanen.setText(tblPanen.getValueAt(selectedRow, 1).toString());
            String blok = tblPanen.getValueAt(selectedRow, 2).toString();
            String komoditas = tblPanen.getValueAt(selectedRow, 3).toString();
            if ("Sawit".equalsIgnoreCase(komoditas)) {
                rbSawit.setSelected(true);
            } else {
                rbKaret.setSelected(true);
            }
            updateKomoditasLabels();
            loadBlokComboBox();
            cmbBlokLahan.setSelectedItem(blok);

            for (Panen p : DataStore.getInstance().getPanenList()) {
                if (p.getIdPanen().equalsIgnoreCase(selectedPanenId)) {
                    txtInput1.setText(p.getInput1() % 1 == 0 ? String.valueOf((long) p.getInput1()) : String.valueOf(p.getInput1()));
                    txtInput2.setText(p.getInput2() % 1 == 0 ? String.valueOf((long) p.getInput2()) : String.valueOf(p.getInput2()));
                    txtTidakLayak.setText(p.getTidakLayak() % 1 == 0 ? String.valueOf((long) p.getTidakLayak()) : String.valueOf(p.getTidakLayak()));
                    txtTahunTanamPanen.setText(p.getTahunTanam() != null ? p.getTahunTanam() : "2018");
                    break;
                }
            }
        }
    }//GEN-LAST:event_tblPanenMouseClicked

    private void autoUpdateMetrikPeriode() {
        String tglAwal = txtEvalAwal.getText().trim();
        String tglAkhir = txtEvalAkhir.getText().trim();
        if (InputValidator.isValidDate(tglAwal) && InputValidator.isValidDate(tglAkhir) && InputValidator.isValidDateRange(tglAwal, tglAkhir)) {
            double[] metrics = DataStore.getInstance().calculateMetrics(tglAwal, tglAkhir);
            lblTotalBulan.setText("<html>" + df.format(metrics[0]) + " Kg<br><span style='font-size:10px;font-weight:normal;color:#64748b;'>Rata-rata: " + df.format(metrics[2]) + " Kg/bln</span></html>");
            lblPersenTidakLayak.setText(df.format(metrics[1]) + "%");
            if (cmbStatusEval != null) {
                cmbStatusEval.setSelectedItem("Proses");
            }
        }
    }

    private void handleModeRekapChange() {
        String mode = (String) cmbModeRekap.getSelectedItem();
        if ("Semua Data".equalsIgnoreCase(mode)) {
            txtTglAwal.setText("");
            txtTglAkhir.setText("");
            txtTglAwal.setEnabled(false);
            txtTglAkhir.setEnabled(false);
        } else if ("Hari Ini".equalsIgnoreCase(mode)) {
            String todayStr = LocalDate.now().toString();
            txtTglAwal.setText(todayStr);
            txtTglAkhir.setText(todayStr);
            txtTglAwal.setEnabled(false);
            txtTglAkhir.setEnabled(false);
        } else if ("Bulan Ini".equalsIgnoreCase(mode)) {
            LocalDate now = LocalDate.now();
            txtTglAwal.setText(now.withDayOfMonth(1).toString());
            txtTglAkhir.setText(now.toString());
            txtTglAwal.setEnabled(false);
            txtTglAkhir.setEnabled(false);
        } else if ("Tahun Ini".equalsIgnoreCase(mode)) {
            LocalDate now = LocalDate.now();
            txtTglAwal.setText(now.withDayOfYear(1).toString());
            txtTglAkhir.setText(now.toString());
            txtTglAwal.setEnabled(false);
            txtTglAkhir.setEnabled(false);
        } else {
            txtTglAwal.setEnabled(true);
            txtTglAkhir.setEnabled(true);
        }
        btnTampilkanRekapActionPerformed(null);
    }

    private void btnPilihBlokActionPerformed(java.awt.event.ActionEvent evt) {
        PilihBlokDialog dlg = new PilihBlokDialog(this, selectedBlokFilter);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            selectedBlokFilter.clear();
            selectedBlokFilter.addAll(dlg.getSelectedBlokCodes());
            btnPilihBlok.setText("Blok: " + dlg.getSummaryText());
            btnTampilkanRekapActionPerformed(null);
        }
    }

    private void btnTampilkanRekapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanRekapActionPerformed
        String filterKom = cmbFilterKomoditas.getSelectedItem() == null ? "Semua" : cmbFilterKomoditas.getSelectedItem().toString();
        String filterMutu = cmbFilterBlok.getSelectedItem() == null ? "Semua Mutu" : cmbFilterBlok.getSelectedItem().toString();
        String mode = cmbModeRekap.getSelectedItem() == null ? "Semua Data" : cmbModeRekap.getSelectedItem().toString();
        String tglAwal = "Semua Data".equalsIgnoreCase(mode) ? "" : txtTglAwal.getText().trim();
        String tglAkhir = "Semua Data".equalsIgnoreCase(mode) ? "" : txtTglAkhir.getText().trim();
        if (!InputValidator.isValidOptionalDateRange(tglAwal, tglAkhir)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width:300px;'>Tanggal rekap harus valid dan tanggal awal tidak boleh melewati tanggal akhir.</div></html>", "Rentang Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblRekap.getModel();
        model.setRowCount(0);
        List<Panen> list = DataStore.getInstance().getPanenList();
        double grandTotal = 0;
        double totalTidakLayak = 0;
        int count = 0, baik = 0, cukup = 0, kurang = 0;

        for (Panen p : list) {
            boolean matchKom = "Semua".equalsIgnoreCase(filterKom) || p.getKomoditas().equalsIgnoreCase(filterKom);
            boolean matchTgl = true;
            if (p.getTanggal() == null) matchTgl = false;
            else {
                if (!tglAwal.isEmpty() && p.getTanggal().compareTo(tglAwal) < 0) matchTgl = false;
                if (!tglAkhir.isEmpty() && p.getTanggal().compareTo(tglAkhir) > 0) matchTgl = false;
            }
            boolean matchMutu = "Semua Mutu".equalsIgnoreCase(filterMutu) || (p.getKualitas() != null && p.getKualitas().equalsIgnoreCase(filterMutu));
            boolean matchBlok = selectedBlokFilter.isEmpty() || selectedBlokFilter.contains(p.getKodeBlok());

            if (matchKom && matchTgl && matchMutu && matchBlok) {
                grandTotal += p.getTotalPanen();
                totalTidakLayak += p.getTidakLayak();
                count++;
                if ("Baik".equalsIgnoreCase(p.getKualitas())) baik++;
                else if ("Cukup".equalsIgnoreCase(p.getKualitas())) cukup++;
                else kurang++;
                model.addRow(new Object[]{
                    p.getIdPanen(),
                    p.getTanggal(),
                    p.getBlokLahan(),
                    p.getKomoditas(),
                    df.format(p.getTotalPanen()),
                    df.format(p.getTidakLayak()),
                    p.getKualitas()
                });
            }
        }

        double persenReject = grandTotal > 0 ? (totalTidakLayak / grandTotal) * 100.0 : 0.0;
        lblTotalRekap.setText(util.UiStyles.recapSummary(count, df.format(grandTotal),
                df.format(totalTidakLayak), df.format(persenReject), baik, cukup, kurang));

        if (count == 0 && evt != null) {
            JOptionPane.showMessageDialog(this,
                "<html><div style='width:300px;'>Data panen pada kriteria/periode ini belum tersedia.</div></html>",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnTampilkanRekapActionPerformed

    private void btnResetRekapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetRekapActionPerformed
        cmbModeRekap.setSelectedIndex(0);
        cmbFilterKomoditas.setSelectedIndex(0);
        cmbFilterBlok.setSelectedIndex(0);
        selectedBlokFilter.clear();
        btnPilihBlok.setText("Pilih Blok Lahan (Semua)");
        txtTglAwal.setText("");
        txtTglAkhir.setText("");
        txtTglAwal.setEnabled(true);
        txtTglAkhir.setEnabled(true);
        refreshRekapTable();
    }//GEN-LAST:event_btnResetRekapActionPerformed

    private void btnHitungMetrikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungMetrikActionPerformed
        String tglAwal = txtEvalAwal.getText().trim();
        String tglAkhir = txtEvalAkhir.getText().trim();
        if (!InputValidator.isValidDateRange(tglAwal, tglAkhir)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Masukkan rentang tanggal valid dengan tanggal awal sebelum atau sama dengan tanggal akhir.</div></html>", "Rentang Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double[] metrics = DataStore.getInstance().calculateMetrics(tglAwal, tglAkhir);

        lblTotalBulan.setText("<html>" + df.format(metrics[0]) + " Kg<br><span style=\'font-size:10px;font-weight:normal;color:#64748b;\'>Rata-rata: " + df.format(metrics[2]) + " Kg/bln</span></html>");
        lblPersenTidakLayak.setText(df.format(metrics[1]) + "%");
        
        String defaultStatus = (metrics[0] > 0 && metrics[1] <= config.Constants.AMBANG_BAIK) ? "Selesai" : "Proses";
        cmbStatusEval.setSelectedItem(defaultStatus);

        if (metrics[0] <= 0) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Data hasil panen pada rentang periode ini belum tersedia.</div></html>", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnHitungMetrikActionPerformed

    private void btnSimpanEvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanEvalActionPerformed
        String tglAwal = txtEvalAwal.getText().trim();
        String tglAkhir = txtEvalAkhir.getText().trim();
        if (!InputValidator.isValidDateRange(tglAwal, tglAkhir)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Masukkan rentang tanggal valid dengan tanggal awal sebelum atau sama dengan tanggal akhir.</div></html>", "Rentang Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (Evaluasi existingEv : DataStore.getInstance().getEvaluasiList()) {
            if (existingEv == null) continue;
            String ea = existingEv.getTglAwal();
            String ek = existingEv.getTglAkhir();
            if (ea != null && ek != null && ea.equals(tglAwal) && ek.equals(tglAkhir)) {
                JOptionPane.showMessageDialog(this,
                    "<html><div style='width: 320px;'><b>Evaluasi Duplikat:</b> Evaluasi untuk rentang periode <b>"
                    + tglAwal + "</b> s.d. <b>" + tglAkhir + "</b> sudah ada dalam sistem dengan ID: <b>"
                    + existingEv.getIdEval() + "</b>.<br><br>Silakan perbarui data yang ada jika ingin mengubah arahan atau status evaluasi.</div></html>",
                    "Peringatan Duplikasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        double[] metrics = DataStore.getInstance().calculateMetrics(tglAwal, tglAkhir);

        String status = cmbStatusEval.getSelectedItem() != null ? cmbStatusEval.getSelectedItem().toString() : "Proses";
        if (status.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Status evaluasi wajib dipilih (Proses, Selesai, atau Pending)!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cTindakLanjut = txtCatatanTindakLanjut.getText().trim();
        String cEvaluasi = txtCatatanEvaluasi != null ? txtCatatanEvaluasi.getText().trim() : "-";
        String cPetugas = (txtCatatanPegawaiView != null && !txtCatatanPegawaiView.getText().trim().startsWith("(")) ? txtCatatanPegawaiView.getText().trim() : "-";

        String newId = DataStore.getInstance().generateEvalId();

        Evaluasi ev = new Evaluasi(newId, tglAwal, tglAkhir, metrics[0], metrics[1], status, cTindakLanjut, cEvaluasi, cPetugas);
        DataStore.getInstance().addEvaluasi(ev);

        JOptionPane.showMessageDialog(this, "Evaluasi panen berhasil disimpan dengan ID: " + newId);
        refreshEvalTable();
        resetEvalForm();
    }//GEN-LAST:event_btnSimpanEvalActionPerformed

    private void btnPerbaruiEvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPerbaruiEvalActionPerformed
        if (selectedEvalId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih data evaluasi pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tglAwal = txtEvalAwal.getText().trim();
        String tglAkhir = txtEvalAkhir.getText().trim();
        if (!InputValidator.isValidDateRange(tglAwal, tglAkhir)) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Masukkan rentang tanggal valid dengan tanggal awal sebelum atau sama dengan tanggal akhir.</div></html>", "Rentang Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin menyimpan perubahan evaluasi?",
            "Konfirmasi Perubahan",
            JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        double[] metrics = DataStore.getInstance().calculateMetrics(tglAwal, tglAkhir);
        String status = cmbStatusEval.getSelectedItem() != null ? cmbStatusEval.getSelectedItem().toString() : "Proses";
        if (status.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Status evaluasi wajib dipilih (Proses, Selesai, atau Pending)!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String cTindakLanjut = txtCatatanTindakLanjut.getText().trim();
        String cEvaluasi = txtCatatanEvaluasi != null ? txtCatatanEvaluasi.getText().trim() : "-";

        Evaluasi existing = null;
        for (Evaluasi item : DataStore.getInstance().getEvaluasiList()) {
            if (item.getIdEval().equalsIgnoreCase(selectedEvalId)) {
                existing = item;
                break;
            }
        }
        String cPetugas = existing != null ? existing.getCatatanPetugas() : "-";
        Evaluasi ev = new Evaluasi(selectedEvalId, tglAwal, tglAkhir, metrics[0], metrics[1], status, cTindakLanjut, cEvaluasi, cPetugas);
        DataStore.getInstance().updateEvaluasi(ev);

        JOptionPane.showMessageDialog(this, "Data evaluasi berhasil diperbarui!");
        refreshEvalTable();
        resetEvalForm();
    }//GEN-LAST:event_btnPerbaruiEvalActionPerformed

    private void btnHapusEvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusEvalActionPerformed
        if (selectedEvalId == null) {
            JOptionPane.showMessageDialog(this, "<html><div style='width: 300px;'>Pilih data evaluasi pada tabel terlebih dahulu!</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><div style='width: 340px;'>Apakah Anda yakin ingin menghapus data evaluasi <b>" + selectedEvalId + "</b> (" + txtEvalAwal.getText() + " s/d " + txtEvalAkhir.getText() + ")?</div></html>",
            "Konfirmasi Hapus Evaluasi",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                DataStore.getInstance().deleteEvaluasi(selectedEvalId);
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                refreshEvalTable();
                resetEvalForm();
                selectedEvalId = null;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "<html><div style='width: 320px;'><b>Gagal Menghapus Evaluasi:</b><br>" + ex.getMessage() + "</div></html>", "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnHapusEvalActionPerformed

    private void btnResetEvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetEvalActionPerformed
        resetEvalForm();
    }//GEN-LAST:event_btnResetEvalActionPerformed

    private void tblEvaluasiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblEvaluasiMouseClicked
        int row = tblEvaluasi.getSelectedRow();
        if (row != -1 && row < DataStore.getInstance().getEvaluasiList().size()) {
            Evaluasi ev = DataStore.getInstance().getEvaluasiList().get(row);
            selectedEvalId = ev.getIdEval();
            txtEvalAwal.setText(ev.getTglAwal());
            txtEvalAkhir.setText(ev.getTglAkhir());
            lblTotalBulan.setText("<html>" + df.format(ev.getTotalPanen()) + " Kg<br><span style=\'font-size:10px;font-weight:normal;color:#64748b;\'>Rata-rata: " + df.format(ev.getRataRataPerBulan()) + " Kg/bln</span></html>");
            lblPersenTidakLayak.setText(df.format(ev.getPersenTidakLayak()) + "%");
            String statusVal = DataStore.normalizeStatus(ev.getStatus());
            cmbStatusEval.setSelectedItem(statusVal);
            txtCatatanTindakLanjut.setText(ev.getCatatanTindakLanjut());
            if (txtCatatanEvaluasi != null) {
                txtCatatanEvaluasi.setText(ev.getCatatanEvaluasi() == null || "-".equals(ev.getCatatanEvaluasi()) ? "" : ev.getCatatanEvaluasi());
            }
            if (txtCatatanPegawaiView != null) {
                txtCatatanPegawaiView.setText(ev.getCatatanPetugas() == null || "-".equals(ev.getCatatanPetugas()) ? "(Belum ada catatan dari petugas)" : ev.getCatatanPetugas());
            }
        }
    }//GEN-LAST:event_tblEvaluasiMouseClicked

    private void cmbKomoditasBlokActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbKomoditasBlokActionPerformed
    }//GEN-LAST:event_cmbKomoditasBlokActionPerformed

    private void cmbStatusEvalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusEvalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusEvalActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup btnGroupKomoditas;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnHapusBlok;
    private javax.swing.JButton btnHapusEval;
    private javax.swing.JButton btnHapusPgw;
    private javax.swing.JButton btnHitungMetrik;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPerbarui;
    private javax.swing.JButton btnPerbaruiBlok;
    private javax.swing.JButton btnPerbaruiEval;
    private javax.swing.JButton btnPerbaruiPgw;
    private javax.swing.JButton btnPilihBlok;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnResetBlok;
    private javax.swing.JButton btnResetEval;
    private javax.swing.JButton btnResetPgw;
    private javax.swing.JButton btnResetRekap;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnSimpanBlok;
    private javax.swing.JButton btnSimpanEval;
    private javax.swing.JButton btnSimpanPgw;
    private javax.swing.JButton btnTampilkanRekap;
    private javax.swing.JCheckBox chkShowPasswordPgw;
    private javax.swing.JComboBox<String> cmbBlokLahan;
    private javax.swing.JComboBox<String> cmbFilterBlok;
    private javax.swing.JComboBox<String> cmbFilterKomoditas;
    private javax.swing.JComboBox<String> cmbKomoditasBlok;
    private javax.swing.JComboBox<String> cmbModeRekap;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JComboBox<String> cmbStatusEval;
    private javax.swing.JLabel lblBlok;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblCatatanEvaluasi;
    private javax.swing.JLabel lblCatatanPegawaiView;
    private javax.swing.JLabel lblDaftarBlok;
    private javax.swing.JLabel lblDaftarEval;
    private javax.swing.JLabel lblDaftarPanen;
    private javax.swing.JLabel lblDaftarPegawai;
    private javax.swing.JLabel lblDaftarRekap;
    private javax.swing.JLabel lblDetailRole;
    private javax.swing.JLabel lblEvalAkhir;
    private javax.swing.JLabel lblEvalAwal;
    private javax.swing.JLabel lblEvalPeriode;
    private javax.swing.JLabel lblFilterBlok;
    private javax.swing.JLabel lblFilterKomoditas;
    private javax.swing.JLabel lblInput1;
    private javax.swing.JLabel lblInput2;
    private javax.swing.JLabel lblKomoditas;
    private javax.swing.JLabel lblKomoditasBlok;
    private javax.swing.JLabel lblLogoHeader;
    private javax.swing.JLabel lblLuasLahan;
    private javax.swing.JLabel lblModeRekap;
    private javax.swing.JLabel lblNamaLahan;
    private javax.swing.JLabel lblNamaPegawai;
    private javax.swing.JLabel lblNoTelp;
    private javax.swing.JLabel lblPasswordPgw;
    private javax.swing.JLabel lblPersenTidakLayak;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblStatusEval;
    private javax.swing.JLabel lblTahunTanamPanen;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTglAkhir;
    private javax.swing.JLabel lblTglAwal;
    private javax.swing.JLabel lblTidakLayak;
    private javax.swing.JLabel lblTitlePersen;
    private javax.swing.JLabel lblTitleTotalBulan;
    private javax.swing.JLabel lblTotalBulan;
    private javax.swing.JLabel lblTotalRekap;
    private javax.swing.JLabel lblUserInfo;
    private javax.swing.JLabel lblUsernamePgw;
    private javax.swing.JPanel pnlFilterRekap;
    private javax.swing.JPanel pnlFormBlok;
    private javax.swing.JPanel pnlFormEval;
    private javax.swing.JPanel pnlFormPanen;
    private javax.swing.JPanel pnlFormPegawai;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlMetrikCard;
    private javax.swing.JPanel pnlTabBlok;
    private javax.swing.JPanel pnlTabEval;
    private javax.swing.JPanel pnlTabPanen;
    private javax.swing.JPanel pnlTabPegawai;
    private javax.swing.JPanel pnlTabRekap;
    private javax.swing.JPanel pnlTabelBlok;
    private javax.swing.JPanel pnlTabelEval;
    private javax.swing.JPanel pnlTabelPanen;
    private javax.swing.JPanel pnlTabelPegawai;
    private javax.swing.JPanel pnlTabelRekap;
    private javax.swing.JRadioButton rbKaret;
    private javax.swing.JRadioButton rbSawit;
    private javax.swing.JScrollPane scrollBlok;
    private javax.swing.JScrollPane scrollCatatan;
    private javax.swing.JScrollPane scrollCatatanEvaluasi;
    private javax.swing.JScrollPane scrollCatatanPegawaiView;
    private javax.swing.JScrollPane scrollEval;
    private javax.swing.JScrollPane scrollPanen;
    private javax.swing.JScrollPane scrollPegawai;
    private javax.swing.JScrollPane scrollRekap;
    private javax.swing.JSplitPane splitBlok;
    private javax.swing.JSplitPane splitEval;
    private javax.swing.JSplitPane splitPanen;
    private javax.swing.JSplitPane splitPegawai;
    private javax.swing.JSplitPane splitRekap;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblBlokLahan;
    private javax.swing.JTable tblEvaluasi;
    private javax.swing.JTable tblPanen;
    private javax.swing.JTable tblPegawai;
    private javax.swing.JTable tblRekap;
    private javax.swing.JTextArea txtCatatanEvaluasi;
    private javax.swing.JTextArea txtCatatanPegawaiView;
    private javax.swing.JTextArea txtCatatanTindakLanjut;
    private javax.swing.JTextField txtDetailRole;
    private javax.swing.JTextField txtEvalAkhir;
    private javax.swing.JTextField txtEvalAwal;
    private javax.swing.JTextField txtInput1;
    private javax.swing.JTextField txtInput2;
    private javax.swing.JTextField txtLuasLahan;
    private javax.swing.JTextField txtNamaLahan;
    private javax.swing.JTextField txtNamaPegawai;
    private javax.swing.JTextField txtNoTelp;
    private javax.swing.JPasswordField txtPasswordPgw;
    private javax.swing.JTextField txtTahunTanamPanen;
    private javax.swing.JTextField txtTanggalPanen;
    private javax.swing.JTextField txtTglAkhir;
    private javax.swing.JTextField txtTglAwal;
    private javax.swing.JTextField txtTidakLayak;
    private javax.swing.JTextField txtUsernamePgw;
    // End of variables declaration//GEN-END:variables
}
