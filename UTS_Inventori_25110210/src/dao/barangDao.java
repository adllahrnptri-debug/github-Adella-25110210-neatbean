package dao;

import config.koneksi;
import model.barang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class barangDao {

    // Menampilkan semua data barang
    public ArrayList<barang> getAllBarang() {

        ArrayList<barang> list = new ArrayList<>();

        String sql = "SELECT * FROM barang";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) return list;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                barang b = new barang(
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("kategori"),
                    rs.getInt("stok")
                );

                list.add(b);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, "Gagal menampilkan data: " + e.getMessage()
            );
        }

        return list;
    }

    // Menyimpan data barang
    public boolean tambahBarang(barang b) {

        String sql = "INSERT INTO barang VALUES (?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) return false;

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, b.getKodebarang());
            ps.setString(2, b.getNamabarang());
            ps.setString(3, b.getKategori());
            ps.setInt(4, b.getStok());

            ps.executeUpdate();

            ps.close();
            conn.close();

            return true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, "Gagal menyimpan: " + e.getMessage()
            );
            return false;
        }
    }

    // Mengubah data barang
    public boolean ubahBarang(barang b) {

        String sql = "UPDATE barang SET nama_barang=?, "
                   + "kategori=?, stok=? WHERE kode_barang=?";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) return false;

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, b.getNamaBarang());
            ps.setString(2, b.getKategori());
            ps.setInt(3, b.getStok());
            ps.setString(4, b.getKodeBarang());

            ps.executeUpdate();

            ps.close();
            conn.close();

            return true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, "Gagal mengubah: " + e.getMessage()
            );
            return false;
        }
    }

    // Menghapus data barang
    public boolean hapusBarang(String kode) {

        String sql = "DELETE FROM barang WHERE kode_barang=?";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) return false;

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, kode);

            ps.executeUpdate();

            ps.close();
            conn.close();

            return true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, "Gagal menghapus: " + e.getMessage()
            );
            return false;
        }
    }
}