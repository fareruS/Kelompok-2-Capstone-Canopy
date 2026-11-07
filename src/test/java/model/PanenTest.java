package model;

import config.Constants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PanenTest {

    @Test
    public void testHitungTotalSawit() {
        double total = Panen.hitungTotalSawit(100.0, 25.5);
        assertEquals(125.5, total, 0.001);
    }

    @Test
    public void testHitungKaretBersihResmi() {
        // TG-01 Verification: kotor = 680, kadar = 28 -> 489.6 (bukan 680)
        double bersih = Panen.hitungKaretBersih(680.0, 28.0);
        assertEquals(489.6, bersih, 0.001, "Berat bersih karet 680 kg dengan kadar 28% harus 489.6 kg");
    }

    @Test
    public void testHitungKaretBersihBatas() {
        // Kadar 0% -> bersih = kotor
        assertEquals(500.0, Panen.hitungKaretBersih(500.0, 0.0), 0.001);
        // Kadar 100% -> bersih = 0
        assertEquals(0.0, Panen.hitungKaretBersih(500.0, 100.0), 0.001);
        // Kadar > 100% -> bersih = 0 (karena Math.max(0, 100 - kadar))
        assertEquals(0.0, Panen.hitungKaretBersih(500.0, 110.0), 0.001);
    }

    @Test
    public void testTentukanKualitas() {
        // Total 1000, reject 40 -> 4.0% <= 5.0% -> Baik
        Panen pBaik = new Panen("PN001", "2026-10-25", "SW001", "Sawit", 800, 200, 1000.0, 40.0, "", "2018");
        assertEquals("Baik", pBaik.tentukanKualitas());

        // Total 1000, reject 80 -> 8.0% <= 10.0% -> Cukup
        Panen pCukup = new Panen("PN002", "2026-10-25", "SW001", "Sawit", 800, 200, 1000.0, 80.0, "", "2018");
        assertEquals("Cukup", pCukup.tentukanKualitas());

        // Total 1000, reject 120 -> 12.0% > 10.0% -> Kurang
        Panen pKurang = new Panen("PN003", "2026-10-25", "SW001", "Sawit", 800, 200, 1000.0, 120.0, "", "2018");
        assertEquals("Kurang", pKurang.tentukanKualitas());
    }
}

