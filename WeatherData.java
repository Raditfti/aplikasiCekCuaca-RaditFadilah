
package appcuaca;

public class WeatherData {
    private String kota, kondisi, ikon;
    private double suhu;

    public WeatherData(String kota, String kondisi, double suhu, String ikon) {
        this.kota = kota; this.kondisi = kondisi; this.suhu = suhu; this.ikon = ikon;
    }

    public String getKota() { return kota; }
    public String getKondisi() { return kondisi; }
    public double getSuhu() { return suhu; }
    public String getIkon() { return ikon; }
}
