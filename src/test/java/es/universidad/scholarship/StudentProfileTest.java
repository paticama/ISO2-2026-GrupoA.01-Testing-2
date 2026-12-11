package es.universidad.scholarship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for U1: {@link StudentProfile} constructor and getters.
 *
 * <p>Implements Section 4, 6 &amp; 7 (U1: P1, P2, P3) of Pair 3's Step 2 design document
 * ({@code ISO2-2026-GrupoA01-Testing-P2.pdf}).</p>
 */
@DisplayName("U1 - StudentProfile constructor and getters")
class StudentProfileTest {

    @Test
    @DisplayName("P1 (EC valid): stores and returns valid profile values")
    void p1ValidProfile() {
        StudentProfile profile = new StudentProfile(9.0, 25000.0, 60.0, 0, 1);

        assertEquals(9.0, profile.getGpa());
        assertEquals(25000.0, profile.getFamilyIncome());
        assertEquals(60.0, profile.getDistanceFromCampus());
        assertEquals(0, profile.getDisabilityDegree());
        assertEquals(1, profile.getNumberOfSiblings());
    }

    @Test
    @DisplayName("P2 (EC invalid + EG): stores negative values without throwing")
    void p2NegativeValuesProfile() {
        StudentProfile profile = new StudentProfile(-1.0, -1.0, -1.0, -1, -1);

        assertEquals(-1.0, profile.getGpa());
        assertEquals(-1.0, profile.getFamilyIncome());
        assertEquals(-1.0, profile.getDistanceFromCampus());
        assertEquals(-1, profile.getDisabilityDegree());
        assertEquals(-1, profile.getNumberOfSiblings());
    }

    @Test
    @DisplayName("P3 (EG): stores NaN, large doubles, out-of-range disability, and Integer.MAX_VALUE")
    void p3ExtremeAndNanValuesProfile() {
        StudentProfile profile = new StudentProfile(Double.NaN, 1.0E9, 20000.001, 101, Integer.MAX_VALUE);

        assertTrue(Double.isNaN(profile.getGpa()));
        assertEquals(1.0E9, profile.getFamilyIncome());
        assertEquals(20000.001, profile.getDistanceFromCampus());
        assertEquals(101, profile.getDisabilityDegree());
        assertEquals(Integer.MAX_VALUE, profile.getNumberOfSiblings());
    }
}
