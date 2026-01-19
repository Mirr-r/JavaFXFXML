package app;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class SewaSensorKPNP {
    private static final String URL = "jdbc:postgresql://localhost:5433/db_kpnp";
    private static final String USER = "postgres";
    private static final String PASS = "password"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Fungsi Dashboard (Sama seperti sebelumnya)
    public static Map<String, String> getDashboardStats() {
        Map<String, String> stats = new HashMap<>();
        try (Connection conn = getConnection()) {
            ResultSet rs1 = conn.createStatement().executeQuery("SELECT SUM(total_bayar) FROM riwayat_sewa");
            if (rs1.next()) stats.put("uang", "Rp " + String.format("%,.0f", rs1.getDouble(1)));
            ResultSet rs2 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM riwayat_sewa");
            if (rs2.next()) stats.put("trans", rs2.getInt(1) + " Trans");
            ResultSet rs3 = conn.createStatement().executeQuery("SELECT nama_sensor, stok_tersisa FROM stok_sensor");
            StringBuilder sbStok = new StringBuilder();
            while (rs3.next()) {
                String nama = rs3.getString("nama_sensor").split(" ")[0];
                sbStok.append(nama).append(": ").append(rs3.getInt("stok_tersisa")).append(" | ");
            }
            stats.put("semuaStok", sbStok.toString());
        } catch (SQLException e) { e.printStackTrace(); }
        return stats;
    }       

    // FUNGSI BARU: TAMBAH STOK
    public static void tambahStok(String tipe, int jml) {
        try (Connection conn = getConnection()) {
            if (tipe.equalsIgnoreCase("Semua Type Sensor")) {
                String[] sensors = {"Body Protector", "Head Gear", "Scoring"};
                for (String s : sensors) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE stok_sensor SET stok_tersisa = stok_tersisa + ? WHERE nama_sensor = ?");
                    ps.setInt(1, jml);
                    ps.setString(2, s);
                    ps.executeUpdate();
                }
            } else {
                PreparedStatement ps = conn.prepareStatement("UPDATE stok_sensor SET stok_tersisa = stok_tersisa + ? WHERE nama_sensor = ?");
                ps.setInt(1, jml);
                ps.setString(2, tipe);
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

   // FUNGSI: RESET RIWAYAT & BALIKIN STOK KE AWAL
public static void resetRiwayatDB() {
    try (Connection conn = getConnection()) {
        conn.setAutoCommit(false); // Biar aman

        // 1. Kembalikan semua stok ke angka default (50 per item)
        String sqlRestore = "UPDATE stok_sensor SET stok_tersisa = 50"; 
        conn.createStatement().executeUpdate(sqlRestore);

        // 2. Kosongkan tabel riwayat
        String sqlTruncate = "TRUNCATE TABLE riwayat_sewa RESTART IDENTITY";
        conn.createStatement().executeUpdate(sqlTruncate);

        conn.commit();
        System.out.println("Riwayat dihapus & Stok dikembalikan ke 50!");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
        //untuk menyimpan data transaksi
    public static void simpanTransaksi(String nama, String tipe, int jml, double total) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            if (tipe.equalsIgnoreCase("Semua Type Sensor")) {
                String[] sensors = {"Body Protector", "Head Gear", "Scoring"};
                for (String s : sensors) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE stok_sensor SET stok_tersisa = stok_tersisa - ? WHERE nama_sensor = ?");
                    ps.setInt(1, jml);
                    ps.setString(2, s);
                    ps.executeUpdate();
                }
            } else {
                PreparedStatement ps = conn.prepareStatement("UPDATE stok_sensor SET stok_tersisa = stok_tersisa - ? WHERE nama_sensor = ?");
                ps.setInt(1, jml);
                ps.setString(2, tipe);
                ps.executeUpdate();
            }
            PreparedStatement psIns = conn.prepareStatement("INSERT INTO riwayat_sewa (nama_penyewa, sensor_disewa, jumlah_sewa, total_bayar, sisa_stok_saat_ini) VALUES (?, ?, ?, ?, 0)");
            psIns.setString(1, nama);
            psIns.setString(2, tipe);
            psIns.setInt(3, jml);
            psIns.setDouble(4, total);
            psIns.executeUpdate();
            conn.commit();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}