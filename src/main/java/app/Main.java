package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;

public class Main extends Application {
    TextField txtNama = new TextField();
    ComboBox<String> comboSensor = new ComboBox<>();
    TextField txtHari = new TextField();
    TextField txtJumlah = new TextField();
    TextArea txtRiwayat = new TextArea();
    Label lblStatus = new Label("Status: Siap");
    
    Label lblTotalUang = new Label("Rp 0");
    Label lblTotalTrans = new Label("0 Trans");
    Label lblSemuaStok = new Label("-");

    @Override
    public void start(Stage primaryStage) {
        comboSensor.getItems().addAll("Body Protector", "Head Gear", "Scoring", "Semua Type Sensor");
        comboSensor.getSelectionModel().selectFirst();

        // DASHBOARD
        HBox dashboard = new HBox(10);
        dashboard.setAlignment(Pos.CENTER);
        dashboard.getChildren().addAll(
            createCard("PENDAPATAN", lblTotalUang),
            createCard("TRANSAKSI", lblTotalTrans),
            createCard("STOK GUDANG", lblSemuaStok)
        );

        // TOMBOL UTAMA
        Button btnProses = new Button("PROSES SEWA");
        btnProses.setStyle("-fx-background-color: #1e3799; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10;");
        btnProses.setPrefWidth(180);
        btnProses.setOnAction(e -> prosesSewa());

        // TOMBOL ADMIN (TAMBAH STOK & RESET)
        Button btnTambahStok = new Button("TAMBAH STOK");
        btnTambahStok.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 10px;");
        btnTambahStok.setOnAction(e -> {
            try {
                int jml = Integer.parseInt(txtJumlah.getText());
                SewaSensorKPNP.tambahStok(comboSensor.getValue(), jml);
                lblStatus.setText("Status: Stok " + comboSensor.getValue() + " ditambahkan!");
                updateDashboard();
            } catch (Exception ex) { lblStatus.setText("Status: Masukkan jumlah!"); }
        });

        Button btnResetRiwayat = new Button("RESET RIWAYAT");
        btnResetRiwayat.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 10px;");
        btnResetRiwayat.setOnAction(e -> {
            SewaSensorKPNP.resetRiwayatDB();
            lblStatus.setText("Status: Riwayat dibersihkan!");
            updateDashboard();
            refreshRiwayat();
        });

        HBox adminBox = new HBox(10, new Label("Admin:"), btnTambahStok, btnResetRiwayat);
        adminBox.setAlignment(Pos.CENTER);
        adminBox.setPadding(new Insets(5));

        VBox form = new VBox(10, 
            new Label("Nama Penyewa:"), txtNama,
            new Label("Pilih Tipe Sensor:"), comboSensor,
            new HBox(10, new VBox(5, new Label("Hari:"), txtHari), new VBox(5, new Label("Jumlah:"), txtJumlah)),
            new HBox(10, btnProses, new Button("RESET FORM"){{ 
                setOnAction(e->{txtNama.clear();txtHari.clear();txtJumlah.clear();});
                setStyle("-fx-background-radius: 10;");
            }}),
            new Separator(),
            adminBox
        );
        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        VBox root = new VBox(15, 
            new Label("SEWA SENSOR KPNP"){{ setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18px;"); }},
            dashboard, form, lblStatus, txtRiwayat
        );
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #4a69bd, #1e3799);");

        updateDashboard();
        refreshRiwayat();

        primaryStage.setScene(new Scene(root, 600, 800));
        primaryStage.show();
    }

    private VBox createCard(String title, Label val) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #4b6584;");
        val.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e3799;");
        val.setWrapText(true);
        card.getChildren().addAll(t, val);
        card.setPrefWidth(180);
        return card;
    }

    private void updateDashboard() {
        var stats = SewaSensorKPNP.getDashboardStats();
        lblTotalUang.setText(stats.getOrDefault("uang", "Rp 0"));
        lblTotalTrans.setText(stats.getOrDefault("trans", "0"));
        lblSemuaStok.setText(stats.getOrDefault("semuaStok", "-"));
    }

    private void prosesSewa() {
        try {
            String nama = txtNama.getText();
            String tipe = comboSensor.getValue();
            int hari = Integer.parseInt(txtHari.getText());
            int jml = Integer.parseInt(txtJumlah.getText());
            double harga = 50000;
            if(tipe.equals("Head Gear")) harga = 30000;
            if(tipe.equals("Scoring")) harga = 70000;
            if(tipe.equals("Semua Type Sensor")) harga = 150000;

            SewaSensorKPNP.simpanTransaksi(nama, tipe, jml, harga * hari * jml);
            updateDashboard(); refreshRiwayat();
            lblStatus.setText("Status: Berhasil Sewa!");
        } catch (Exception e) { lblStatus.setText("Status: Input Error!"); }
    }

    private void refreshRiwayat() {
        txtRiwayat.clear();
        try (Connection conn = SewaSensorKPNP.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM riwayat_sewa ORDER BY id DESC LIMIT 10");
            while (rs.next()) {
                txtRiwayat.appendText(rs.getString("nama_penyewa") + " | " + rs.getString("sensor_disewa") + " | Rp" + rs.getDouble("total_bayar") + "\n");
            }
        } catch (Exception e) {}
    }

    public static void main(String[] args) { launch(args); }
}