package controller;

import config.Constants;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InputValidatorTest {

    @Test
    public void testRejectScientificNotation() {
        // SD-05: 1e5 / 1E10 harus ditolak
        assertFalse(InputValidator.isNonNegativeNumber("1e5"));
        assertFalse(InputValidator.isNonNegativeNumber("1E5"));
        assertFalse(InputValidator.isNonNegativeNumber("2.5e3"));
        assertFalse(InputValidator.isPositiveNumber("1e5"));

        // Valid non-negative numbers
        assertTrue(InputValidator.isNonNegativeNumber("0"));
        assertTrue(InputValidator.isNonNegativeNumber("100"));
        assertTrue(InputValidator.isNonNegativeNumber("489.6"));
    }

    @Test
    public void testUniformCommaDotHandling() {
        // SD-05: samakan aturan koma/titik di semua form
        assertTrue(InputValidator.isNonNegativeNumber("12,5"));
        assertTrue(InputValidator.isNonNegativeNumber("12.5"));
        assertEquals("12.5", InputValidator.normalizeNumberInput("12,5"));
        assertEquals("12.5", InputValidator.normalizeNumberInput("12.5"));
    }

    @Test
    public void testDateValidationNotFuture() {
        // SD-05: tanggal <= hari ini (tolak masa depan)
        String today = LocalDate.now().toString();
        String past = LocalDate.now().minusDays(5).toString();
        String future = LocalDate.now().plusDays(1).toString();

        assertTrue(InputValidator.isValidPastOrTodayDate(today));
        assertTrue(InputValidator.isValidPastOrTodayDate(past));
        assertFalse(InputValidator.isValidPastOrTodayDate(future), "Tanggal masa depan harus ditolak");
    }

    @Test
    public void testTahunTanamValidation() {
        // SD-05: tahun tanam 1900 - tahun berjalan
        int currentYear = LocalDate.now().getYear();
        assertTrue(InputValidator.isValidTahunTanam("1900"));
        assertTrue(InputValidator.isValidTahunTanam(String.valueOf(currentYear)));
        assertTrue(InputValidator.isValidTahunTanam("2018"));

        assertFalse(InputValidator.isValidTahunTanam("1899"));
        assertFalse(InputValidator.isValidTahunTanam(String.valueOf(currentYear + 1)));
        assertFalse(InputValidator.isValidTahunTanam("20a8"));
        assertFalse(InputValidator.isValidTahunTanam(""));
    }
}

