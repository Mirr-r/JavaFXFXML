package app;

    public class Sensor {
        protected String nama;
        protected double harga;
        protected int stok;
     //buat constractor nama,harga, stok
    public Sensor(String nama, double harga, int stok) {
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }
//untuk mengambil data dari variabel nya tapi ga bisa ngubah data nya secara langsung
    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    
    public void kurangiStok(int jumlah) {
        this.stok -= jumlah;
    }
}