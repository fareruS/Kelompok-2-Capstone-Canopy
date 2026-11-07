package model;

import config.Constants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DataStoreTest {

    @Test
    public void testStatusNormalization() {
        // SD-06: petakan status dengan enum/switch eksplisit, bukan substring
        assertEquals("Selesai", DataStore.normalizeStatus("selesai"));
        assertEquals("Selesai", DataStore.normalizeStatus("SELESAI"));
        assertEquals("Proses", DataStore.normalizeStatus("proses"));
        assertEquals("Proses", DataStore.normalizeStatus("diproses"));
        assertEquals("Pending", DataStore.normalizeStatus("pending"));
        assertEquals("Proses", DataStore.normalizeStatus(null));

        assertEquals("selesai", DataStore.toDbStatus("Selesai"));
        assertEquals("diproses", DataStore.toDbStatus("Proses"));
        assertEquals("pending", DataStore.toDbStatus("Pending"));
    }

    @Test
    public void testCalculateMetricsNullSafe() {
        // SD-04: null-check sebelum compareTo
        DataStore ds = DataStore.getInstance();
        double[] metrics = ds.calculateMetrics(null, null);
        assertNotNull(metrics);
        assertEquals(3, metrics.length);
        assertTrue(metrics[0] >= 0);
    }

    @Test
    public void testGetCurrentUserIdNoSessionReturnsNull() {
        // SD-11: getCurrentUserId() harus kembalikan null bila tidak ada sesi
        DataStore ds = DataStore.getInstance();
        ds.setCurrentUser(null);
        assertNull(ds.getCurrentUserId(), "Jika tidak ada user login, id harus null (jangan tebak Admin)");

        ds.setCurrentUser("");
        assertNull(ds.getCurrentUserId());
    }

    @Test
    public void testLoginRateLimiting() {
        // SD-10: 5 percobaan gagal -> kunci 15 menit
        DataStore ds = DataStore.getInstance();
        String testUser = "user_rate_limit_test";

        for (int i = 1; i <= 4; i++) {
            Pegawai p = ds.findPegawai(testUser, "wrong_pass");
            assertNull(p);
        }

        // Percobaan ke-5 harus melempar IllegalStateException (terkunci)
        assertThrows(IllegalStateException.class, () -> {
            ds.findPegawai(testUser, "wrong_pass");
        });

        // Percobaan berikutnya selama masa lock juga tetap throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> {
            ds.findPegawai(testUser, "any_pass");
        });
    }
}

