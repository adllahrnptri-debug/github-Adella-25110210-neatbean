package view;

import config.koneksi;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class formBarang extends JFrame {

    JTextField txtKode = new JTextField();
    JTextField txtNama = new JTextField();
    JTextField txtKategori = new JTextField();
    JTextField txtStok = new JTextField();

    JTable tabel;
    DefaultTableModel model;

    public formBarang() {
        setTitle("Aplikasi Inventori Barang");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel(
            "APLIKASI INVENTORI BARANG",
            SwingConstants.CENTER
        );
        judul.setFont(new Font("Arial", Font.BOLD, 20));

        panel.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Kode Barang"));
        form.add(txtKode);

        form.add(new JLabel("Nama Barang"));
        form.add(txtNama);

        form.add(new JLabel("Kategori"));
        form.add(txtKategori);

        form.add(new JLabel("Stok"));
        form.add(txtStok);

        model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Kategori", "Stok"}, 0
        );

        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(tabel);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel tombol = new JPanel();

        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));

        tengah.add(form, BorderLayout.NORTH);
        tengah.add(tombol, BorderLayout.CENTER);
        tengah.add(scroll, BorderLayout.SOUTH);

        // Mengatur ukuran tabel
        scroll.setPreferredSize(new Dimension(680, 200));

        panel.add(tengah, BorderLayout.CENTER);
        add(panel);

        // Tombol Tambah
        btnTambah.addActionListener(e -> tambahData());

        // Tombol Ubah
        btnUbah.addActionListener(e -> ubahData());

        // Tombol Hapus
        btnHapus.addActionListener(e -> hapusData());

        // Tombol Bersihkan
        btnBersihkan.addActionListener(e -> bersihkan());

        // Memilih data dari tabel
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && tabel.getSelectedRow() != -1) {

                int baris = tabel.getSelectedRow();

                txtKode.setText(model.getValueAt(baris, 0).toString());
                txtNama.setText(model.getValueAt(baris, 1).toString());
                txtKategori.setText(model.getValueAt(baris, 2).toString());
                txtStok.setText(model.getValueAt(baris, 3).toString());

                txtKode.setEditable(false);
            }
        });

        tampilData();
    }

    // Menampilkan data barang
    private void tampilData() {

        model.setRowCount(0);

        String sql = "SELECT * FROM barang";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return;
            }

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("kode_barang"),
                        rs.getString("nama_barang"),
                        rs.getString("kategori"),
                        rs.getInt("stok")
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal menampilkan data: " + e.getMessage());
        }
    }

    // Menambah data
    private void tambahData() {

        if (!validasi()) return;

        String sql = "INSERT INTO barang "
                + "(kode_barang, nama_barang, kategori, stok) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtKode.getText().trim());
            ps.setString(2, txtNama.getText().trim());
            ps.setString(3, txtKategori.getText().trim());
            ps.setInt(4, Integer.parseInt(txtStok.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Data berhasil ditambahkan!");

            tampilData();
            bersihkan();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Gagal menambahkan data: " + e.getMessage());
        }
    }

    // Mengubah data
    private void ubahData() {

        if (txtKode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Pilih data yang ingin diubah!");
            return;
        }

        if (!validasi()) return;

        String sql = "UPDATE barang SET nama_barang=?, "
                + "kategori=?, stok=? WHERE kode_barang=?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtNama.getText().trim());
            ps.setString(2, txtKategori.getText().trim());
            ps.setInt(3, Integer.parseInt(txtStok.getText()));
            ps.setString(4, txtKode.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Data berhasil diubah!");

            tampilData();
            bersihkan();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Gagal mengubah data: " + e.getMessage());
        }
    }

    // Menghapus data
    private void hapusData() {

        if (txtKode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Pilih data yang ingin dihapus!");
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(this,
            "Yakin ingin menghapus data ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION);

        if (jawab != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM barang WHERE kode_barang=?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtKode.getText().trim());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "Data berhasil dihapus!");

            tampilData();
            bersihkan();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal menghapus data: " + e.getMessage());
        }
    }

    // Membersihkan input
    private void bersihkan() {

        txtKode.setText("");
        txtNama.setText("");
        txtKategori.setText("");
        txtStok.setText("");

        txtKode.setEditable(true);
        tabel.clearSelection();
    }

    // Validasi input
    private boolean validasi() {

        if (txtKode.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || txtKategori.getText().trim().isEmpty()
                || txtStok.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                "Semua data harus diisi!");
            return false;
        }

        try {
            int stok = Integer.parseInt(txtStok.getText());

            if (stok < 0) {
                JOptionPane.showMessageDialog(this,
                    "Stok tidak boleh negatif!");
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Stok harus berupa angka!");
            return false;
        }

        return true;
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new formBarang().setVisible(true);
        });
    }
}