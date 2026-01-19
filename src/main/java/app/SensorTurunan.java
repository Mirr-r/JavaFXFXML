package app;

public class SensorTurunan extends Sensor {
    private String kategori;

public SensorTurunan(String kategori, double harga, int stok) {
    super(kategori, harga, stok); // Tambahkan stok di sini
    this.kategori = kategori;
}

    public String getKategori() {
        return kategori;
    }
}

