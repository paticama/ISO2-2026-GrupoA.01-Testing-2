package es.universidad.scholarship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for U8: {@link ScholarshipType} enum.
 *
 * <p>Implements Section 4, 6 &amp; 7 (U8) of Pair 3's Step 2 design document
 * ({@code ISO2-2026-GrupoA01-Testing-P2.pdf}).</p>
 */
@DisplayName("U8 - ScholarshipType enum")
class ScholarshipTypeTest {

    @Test
    @DisplayName("U8-values (EC): returns all 5 scholarship constants in declaration order")
    void valuesReturnsFiveConstantsInOrder() {
        ScholarshipType[] expected = {
                ScholarshipType.EXCELLENCE,
                ScholarshipType.RESIDENCE,
                ScholarshipType.LARGE_FAMILY,
                ScholarshipType.INCLUSION,
                ScholarshipType.NONE
        };
        assertArrayEquals(expected, ScholarshipType.values());
    }

    @Test
    @DisplayName("U8-valueOf valid (EC): valueOf(\"EXCELLENCE\") returns EXCELLENCE")
    void valueOfValidConstant() {
        assertEquals(ScholarshipType.EXCELLENCE, ScholarshipType.valueOf("EXCELLENCE"));
    }

    @Test
    @DisplayName("U8-valueOf wrong case (EG): valueOf(\"excellence\") throws IllegalArgumentException")
    void valueOfLowercaseThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ScholarshipType.valueOf("excellence"));
    }

    @Test
    @DisplayName("U8-valueOf null (EG): valueOf(null) throws NullPointerException")
    void valueOfNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ScholarshipType.valueOf(null));
    }
}
