/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import config.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.MessageFormat;
import javax.swing.JFileChooser;
import javax.swing.JTable;

/**
 *
 * @author REZANUR AZIZAH
 */
public class FormPeminjaman extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPeminjaman.class.getName());
    private DefaultTableModel modelTabel;
    /**
     * Creates new form FormPeminjaman
     */
    public FormPeminjaman() {
        initComponents();
        setLocationRelativeTo(null);
        initTable();
        loadLab();
        tampilData();
    }
    
    
    private void initTable() {
        modelTabel = new DefaultTableModel(
            new Object[]{"ID Pinjam", "NIM Peminjam", "Nama Lab", "Tanggal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPeminjaman.setModel(modelTabel);
    }
    
    private String getKodeLabByNama(String namaLab) {
    String sql = "SELECT kode_lab FROM tb_lab WHERE nama_lab = ? LIMIT 1";
    try (Connection conn = KoneksiDB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, namaLab);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("kode_lab");
            }
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Gagal mengambil kode lab: " + e.getMessage());
    }
    return null;
}

    private void loadLab() {
        cmbNamaLab.removeAllItems();
        String sql = "SELECT nama_lab FROM tb_lab ORDER BY kode_lab ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cmbNamaLab.addItem(rs.getString("nama_lab"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data lab: " + e.getMessage());
        }
    }

    private String getTanggalSql() {
        Date tgl = jDateChooser1.getDate();
        if (tgl == null) {
            return null;
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(tgl);
    }

    private void tampilData() {
        modelTabel.setRowCount(0);
        String sql = "SELECT p.id_pinjam, p.nim_peminjam, l.nama_lab, p.tanggal "
                   + "FROM tb_peminjaman p "
                   + "LEFT JOIN tb_lab l ON p.kode_lab = l.kode_lab "
                   + "ORDER BY p.id_pinjam ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelTabel.addRow(new Object[]{
                    rs.getString("id_pinjam"),
                    rs.getString("nim_peminjam"),
                    rs.getString("nama_lab"),
                    rs.getString("tanggal")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menampilkan data: " + e.getMessage());
        }
    }

    private void cariData(String keyword) {
        modelTabel.setRowCount(0);
        String sql = "SELECT p.id_pinjam, p.nim_peminjam, l.nama_lab, p.tanggal "
           + "FROM tb_peminjaman p "
           + "LEFT JOIN tb_lab l ON p.kode_lab = l.kode_lab "
           + "WHERE CAST(p.id_pinjam AS CHAR) LIKE ? OR p.nim_peminjam LIKE ? OR l.nama_lab LIKE ? "
           + "ORDER BY p.id_pinjam ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String cari = "%" + keyword.trim() + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelTabel.addRow(new Object[]{
                        rs.getString("id_pinjam"),
                        rs.getString("nim_peminjam"),
                        rs.getString("nama_lab"),
                        rs.getString("tanggal")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data: " + e.getMessage());
        }
    }

    private void simpanData() {
        String idStr = txtID.getText().trim();
        String nim = txtNim.getText().trim();
        String namaLab = cmbNamaLab.getSelectedItem() != null ? cmbNamaLab.getSelectedItem().toString() : "";
        String tgl = getTanggalSql();

        if (idStr.isEmpty() || nim.isEmpty() || namaLab.isEmpty() || tgl == null) {
            JOptionPane.showMessageDialog(this, "ID Pinjam, NIM Peminjam, Nama Lab, dan Tanggal wajib diisi!");
            return;
        }

        String kodeLab = getKodeLabByNama(namaLab);
        if (kodeLab == null) {
            JOptionPane.showMessageDialog(this, "Kode lab tidak ditemukan.");
            return;
        }

        String sql = "INSERT INTO tb_peminjaman (id_pinjam, nim_peminjam, kode_lab, tanggal) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(idStr));
            ps.setString(2, nim);
            ps.setString(3, kodeLab);
            ps.setString(4, tgl);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data peminjaman berhasil disimpan.");
            tampilData();
            resetForm();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID Pinjam harus berupa angka!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data: " + e.getMessage());
        }
    }

    private void ubahData() {
        String idStr = txtID.getText().trim();
        String nim = txtNim.getText().trim();
        String namaLab = cmbNamaLab.getSelectedItem() != null ? cmbNamaLab.getSelectedItem().toString() : "";
        String tgl = getTanggalSql();

        if (idStr.isEmpty() || nim.isEmpty() || namaLab.isEmpty() || tgl == null) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel dan lengkapi semua field!");
            return;
        }

        String kodeLab = getKodeLabByNama(namaLab);
        if (kodeLab == null) {
            JOptionPane.showMessageDialog(this, "Kode lab tidak ditemukan.");
            return;
        }

        String sql = "UPDATE tb_peminjaman SET nim_peminjam = ?, kode_lab = ?, tanggal = ? WHERE id_pinjam = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            ps.setString(2, kodeLab);
            ps.setString(3, tgl);
            ps.setInt(4, Integer.parseInt(idStr));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Data peminjaman berhasil diubah.");
                tampilData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data dengan ID tersebut tidak ditemukan.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID Pinjam harus berupa angka!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah data: " + e.getMessage());
        }
    }

    private void hapusData() {
        String id = txtID.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data dengan ID " + id + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM tb_peminjaman WHERE id_pinjam = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            Integer.parseInt(id);
            int affected = ps.executeUpdate();

            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Data peminjaman berhasil dihapus.");
                tampilData();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + e.getMessage());
        }
    }

    private void resetForm() {
        txtID.setText("");
        txtNim.setText("");
        if (cmbNamaLab.getItemCount() > 0) {
            cmbNamaLab.setSelectedIndex(0);
        }
        jDateChooser1.setDate(null);
        txtID.setEditable(true);
        txtID.requestFocus();
        tblPeminjaman.clearSelection();
    }

    private void isiFormDariTabel() {
        int row = tblPeminjaman.getSelectedRow();
        if (row == -1) {
            return;
        }

        txtID.setText(String.valueOf(modelTabel.getValueAt(row, 0)));
        txtNim.setText(String.valueOf(modelTabel.getValueAt(row, 1)));
        cmbNamaLab.setSelectedItem(String.valueOf(modelTabel.getValueAt(row, 2)));

        try {
            String tglStr = String.valueOf(modelTabel.getValueAt(row, 3));
            Date tgl = new SimpleDateFormat("yyyy-MM-dd").parse(tglStr);
            jDateChooser1.setDate(tgl);
        } catch (Exception e) {
            jDateChooser1.setDate(null);
        }

        txtID.setEditable(false);
    }
    
    private void eksporCsv() {
        if (modelTabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("data_peminjaman_lab.csv"));
        int pilihan = chooser.showSaveDialog(this);
        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter fw = new FileWriter(file)) {
            for (int col = 0; col < modelTabel.getColumnCount(); col++) {
                fw.append(escapeCsv(String.valueOf(modelTabel.getColumnName(col))));
                if (col < modelTabel.getColumnCount() - 1) {
                    fw.append(",");
                }
            }
            fw.append("\n");

            for (int row = 0; row < modelTabel.getRowCount(); row++) {
                for (int col = 0; col < modelTabel.getColumnCount(); col++) {
                    Object val = modelTabel.getValueAt(row, col);
                    fw.append(escapeCsv(val != null ? val.toString() : ""));
                    if (col < modelTabel.getColumnCount() - 1) {
                        fw.append(",");
                    }
                }
                fw.append("\n");
            }

            fw.flush();
            JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + e.getMessage());
        }
    }

    private void cetakTabel() {
        if (tblPeminjaman.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
            return;
        }

        try {
            MessageFormat header = new MessageFormat("Daftar Peminjaman Lab");
            MessageFormat footer = new MessageFormat("Halaman {0}");
            boolean selesai = tblPeminjaman.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (selesai) {
                JOptionPane.showMessageDialog(this, "Proses cetak selesai.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak data: " + e.getMessage());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtID = new javax.swing.JTextField();
        txtNim = new javax.swing.JTextField();
        cmbNamaLab = new javax.swing.JComboBox<>();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPeminjaman = new javax.swing.JTable();
        btnCetak = new javax.swing.JButton();
        btnEksporCsv = new javax.swing.JButton();
        txtCari = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        mnuEkspor = new javax.swing.JMenuItem();
        mnuCetak = new javax.swing.JMenuItem();
        mnuLogout = new javax.swing.JMenuItem();
        mnuKeluar = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        mnuTentang = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Input Peminjaman", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N

        jLabel1.setText("ID Pinjam");

        jLabel2.setText("NIM Peminjam");

        jLabel3.setText("Nama Lab");

        jLabel4.setText("Tanggal");

        txtNim.addActionListener(this::txtNimActionPerformed);

        cmbNamaLab.addActionListener(this::cmbNamaLabActionPerformed);

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnReset.setText("Reset");
        btnReset.addActionListener(this::btnResetActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(txtNim, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                        .addComponent(txtID, javax.swing.GroupLayout.Alignment.LEADING))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jDateChooser1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnSimpan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnUbah)
                                .addGap(6, 6, 6)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnReset))
                    .addComponent(cmbNamaLab, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(48, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(9, 9, 9)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtNim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addComponent(jLabel3))
                    .addComponent(cmbNamaLab, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnUbah)
                    .addComponent(btnHapus)
                    .addComponent(btnReset))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Daftar Peminjaman", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N

        tblPeminjaman.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblPeminjaman.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPeminjamanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPeminjaman);

        btnCetak.setText("Cetak / PDF");
        btnCetak.addActionListener(this::btnCetakActionPerformed);

        btnEksporCsv.setText("Ekspor CSV");
        btnEksporCsv.addActionListener(this::btnEksporCsvActionPerformed);

        txtCari.addActionListener(this::txtCariActionPerformed);

        jLabel5.setText("Cari");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 530, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addComponent(txtCari)
                        .addGap(18, 18, 18)
                        .addComponent(btnEksporCsv)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCetak)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCetak)
                    .addComponent(btnEksporCsv)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(243, 243, 243))
        );

        jMenu1.setText("File");

        mnuEkspor.setText("Ekspor CSV");
        mnuEkspor.addActionListener(this::mnuEksporActionPerformed);
        jMenu1.add(mnuEkspor);

        mnuCetak.setText("Cetak Laporan (PDF)");
        mnuCetak.addActionListener(this::mnuCetakActionPerformed);
        jMenu1.add(mnuCetak);

        mnuLogout.setText("Logout");
        mnuLogout.addActionListener(this::mnuLogoutActionPerformed);
        jMenu1.add(mnuLogout);

        mnuKeluar.setText("Keluar");
        mnuKeluar.addActionListener(this::mnuKeluarActionPerformed);
        jMenu1.add(mnuKeluar);

        jMenuBar1.add(jMenu1);

        jMenu2.setText("Bantuan");

        mnuTentang.setText("Tentang Aplikasi");
        mnuTentang.addActionListener(this::mnuTentangActionPerformed);
        jMenu2.add(mnuTentang);

        jMenuBar1.add(jMenu2);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNimActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNimActionPerformed

    private void cmbNamaLabActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbNamaLabActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbNamaLabActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        simpanData();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        ubahData();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
        hapusData();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        // TODO add your handling code here:
        resetForm();
    }//GEN-LAST:event_btnResetActionPerformed

    private void tblPeminjamanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPeminjamanMouseClicked
        // TODO add your handling code here:
        isiFormDariTabel();
    }//GEN-LAST:event_tblPeminjamanMouseClicked

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        // TODO add your handling code here:
        cariData(txtCari.getText());
    }//GEN-LAST:event_txtCariActionPerformed

    private void btnEksporCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEksporCsvActionPerformed
        // TODO add your handling code here:
        if (modelTabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diekspor.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("data_peminjaman_lab.csv"));
        int pilihan = chooser.showSaveDialog(this);
        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter fw = new FileWriter(file)) {
            for (int col = 0; col < modelTabel.getColumnCount(); col++) {
                fw.append(escapeCsv(String.valueOf(modelTabel.getColumnName(col))));
                if (col < modelTabel.getColumnCount() - 1) {
                    fw.append(",");
                }
            }
            fw.append("\n");

            for (int row = 0; row < modelTabel.getRowCount(); row++) {
                for (int col = 0; col < modelTabel.getColumnCount(); col++) {
                    Object val = modelTabel.getValueAt(row, col);
                    fw.append(escapeCsv(val != null ? val.toString() : ""));
                    if (col < modelTabel.getColumnCount() - 1) {
                        fw.append(",");
                    }
                }
                fw.append("\n");
            }

            fw.flush();
            JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor CSV: " + e.getMessage());
        }
    }

    private String escapeCsv(String text) {
        String escaped = text.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }//GEN-LAST:event_btnEksporCsvActionPerformed

    private void btnCetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakActionPerformed
        // TODO add your handling code here:
        if (tblPeminjaman.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
            return;
        }

        try {
            MessageFormat header = new MessageFormat("Daftar Peminjaman Lab");
            MessageFormat footer = new MessageFormat("Halaman {0}");
            boolean selesai = tblPeminjaman.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (selesai) {
                JOptionPane.showMessageDialog(this, "Proses cetak selesai.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnCetakActionPerformed

    private void mnuEksporActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuEksporActionPerformed
        // TODO add your handling code here:
        eksporCsv();
    }//GEN-LAST:event_mnuEksporActionPerformed

    private void mnuCetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuCetakActionPerformed
        // TODO add your handling code here:
        cetakTabel();
    }//GEN-LAST:event_mnuCetakActionPerformed

    private void mnuLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuLogoutActionPerformed
        // TODO add your handling code here:
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin logout dan kembali ke halaman login?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            new FormLogin().setVisible(true);
            this.dispose();
        }
    }//GEN-LAST:event_mnuLogoutActionPerformed

    private void mnuKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuKeluarActionPerformed
        // TODO add your handling code here:
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin keluar dari aplikasi?",
            "Konfirmasi Keluar",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_mnuKeluarActionPerformed

    private void mnuTentangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mnuTentangActionPerformed
        // TODO add your handling code here:
        JOptionPane.showMessageDialog(
            this,
            "Aplikasi Peminjaman Lab\nFakultas Teknik - Universitas Galuh",
            "Tentang Aplikasi",
            JOptionPane.INFORMATION_MESSAGE
        );
    }//GEN-LAST:event_mnuTentangActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FormPeminjaman().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetak;
    private javax.swing.JButton btnEksporCsv;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbNamaLab;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JMenuItem mnuCetak;
    private javax.swing.JMenuItem mnuEkspor;
    private javax.swing.JMenuItem mnuKeluar;
    private javax.swing.JMenuItem mnuLogout;
    private javax.swing.JMenuItem mnuTentang;
    private javax.swing.JTable tblPeminjaman;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtID;
    private javax.swing.JTextField txtNim;
    // End of variables declaration//GEN-END:variables
}
