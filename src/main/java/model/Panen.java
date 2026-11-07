package model;

import config.Constants;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class Panen implements KalkulasiPanen {
    private String idPanen;
    private String tanggal;
    private String blokLahan;
    private String komoditas;
    private double input1;
    private double input2;
    private double totalPanen;
    private double tidakLayak;
    private String kualitas;
    private String tahunTanam;

    public Panen(String idPanen, String tanggal, String blokLahan, String komoditas,
                 double input1, double input2, double totalPanen, double tidakLayak, String kualitas, String tahunTanam) {
        this.idPanen = idPanen;
        this.tanggal = tanggal;
        this.blokLahan = blokLahan;
        this.komoditas = komoditas;
        this.input1 = input1;
        this.input2 = input2;
        this.totalPanen = totalPanen;
        this.tidakLayak = tidakLayak;
        this.kualitas = kualitas;
        this.tahunTanam = (tahunTanam == null || tahunTanam.trim().isEmpty()) ? "2018" : tahunTanam.trim();
    }

    public Panen(String idPanen, String tanggal, String blokLahan, String komoditas,
                 double input1, double input2, double totalPanen, double tidakLayak, String kualitas) {
        this(idPanen, tanggal, blokLahan, komoditas, input1, input2, totalPanen, tidakLayak, kualitas, "2018");
    }

    public String getIdPanen() { return idPanen; }
    public void setIdPanen(String idPanen) { this.idPanen = idPanen; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getBlokLahan() { return blokLahan; }
    public void setBlokLahan(String blokLahan) { this.blokLahan = blokLahan; }

    public String getKodeBlok() {
        if (blokLahan == null) return "";
        int idx = blokLahan.indexOf(" - ");
        return idx > 0 ? blokLahan.substring(0, idx).trim() : blokLahan.trim();
    }

    public String getKomoditas() { return komoditas; }
    public void setKomoditas(String komoditas) { this.komoditas = komoditas; }

    public double getInput1() { return input1; }
    public void setInput1(double input1) { this.input1 = input1; }

    public double getInput2() { return input2; }
    public void setInput2(double input2) { this.input2 = input2; }

    public double getTotalPanen() { return totalPanen; }
    public void setTotalPanen(double totalPanen) { this.totalPanen = totalPanen; }

    public double getBeratBersih() { return totalPanen; }

    public double getTidakLayak() { return tidakLayak; }
    public void setTidakLayak(double tidakLayak) { this.tidakLayak = tidakLayak; }

    public String getKualitas() { return kualitas; }
    public void setKualitas(String kualitas) { this.kualitas = kualitas; }

    public String getTahunTanam() { return tahunTanam; }
    public void setTahunTanam(String tahunTanam) { this.tahunTanam = tahunTanam; }

    @Override
    public double hitungPersentaseTidakLayak() {
        if (totalPanen <= 0) return 0.0;
        BigDecimal reject = BigDecimal.valueOf(tidakLayak);
        BigDecimal total = BigDecimal.valueOf(totalPanen);
        return reject.multiply(BigDecimal.valueOf(100.0))
                     .divide(total, 2, RoundingMode.HALF_UP)
                     .doubleValue();
    }

    @Override
    public boolean isMemenuhiStandar() {
        return hitungPersentaseTidakLayak() <= Constants.AMBANG_BAIK;
    }

    @Override
    public String tentukanKualitas() {
        return tentukanKualitas(Constants.AMBANG_BAIK, Constants.AMBANG_CUKUP);
    }

    @Override
    public String tentukanKualitas(double ambangBaik, double ambangCukup) {
        double persen = hitungPersentaseTidakLayak();
        if (persen <= ambangBaik) return "Baik";
        if (persen <= ambangCukup) return "Cukup";
        return "Kurang";
    }

    public static double hitungTotalSawit(double beratTandanKg, double beratBrondolanKg) {
        BigDecimal b1 = BigDecimal.valueOf(beratTandanKg);
        BigDecimal b2 = BigDecimal.valueOf(beratBrondolanKg);
        return b1.add(b2).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double hitungTotalSawit(int jumlahJanjang, double bjrKg, double beratBrondolanKg) {
        BigDecimal janjang = BigDecimal.valueOf(jumlahJanjang);
        BigDecimal bjr = BigDecimal.valueOf(bjrKg);
        BigDecimal brondolan = BigDecimal.valueOf(beratBrondolanKg);
        return janjang.multiply(bjr).add(brondolan).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Definisi resmi perhitungan berat bersih karet (Dry Rubber Content / DRC / KKK):
     * Rumus: beratKotorKg * (100.0 - kadarAirPersen) / 100.0
     * Kadar air bersatuan persen (%), bukan kilogram (kg), sehingga 'kotor - kadar' salah dimensi satuan.
     * Contoh verifikasi:
     *   kotor = 680 kg, kadar = 28% -> 680 * (100 - 28) / 100 = 489.6 kg.
     *
     * @param beratKotorKg berat kotor / basah karet dalam kg
     * @param kadarAirPersen kadar air karet dalam persen (%)
     * @return berat bersih karet dalam kg
     */
    public static double hitungKaretBersih(double beratKotorKg, double kadarAirPersen) {
        BigDecimal kotor = BigDecimal.valueOf(beratKotorKg);
        BigDecimal kadar = BigDecimal.valueOf(kadarAirPersen);
        BigDecimal seratus = BigDecimal.valueOf(100.0);
        BigDecimal kkk = seratus.subtract(kadar);
        if (kkk.compareTo(BigDecimal.ZERO) < 0) {
            kkk = BigDecimal.ZERO;
        }
        return kotor.multiply(kkk).divide(seratus, 2, RoundingMode.HALF_UP).doubleValue();
    }
}
