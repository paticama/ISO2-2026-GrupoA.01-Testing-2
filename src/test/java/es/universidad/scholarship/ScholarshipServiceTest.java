package es.universidad.scholarship;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static es.universidad.scholarship.ScholarshipType.EXCELLENCE;
import static es.universidad.scholarship.ScholarshipType.INCLUSION;
import static es.universidad.scholarship.ScholarshipType.LARGE_FAMILY;
import static es.universidad.scholarship.ScholarshipType.NONE;
import static es.universidad.scholarship.ScholarshipType.RESIDENCE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for U2–U7: {@link ScholarshipService}.
 *
 * <p>Implements every test case of Pair 3's Step 2 design document
 * ({@code ISO2-2026-GrupoA01-Testing-P2.pdf}): Section 4 (U2 single-attribute values
 * &amp; U7 single-fault S-01..S-10), Section 6 (Each-Use TC-U2..TC-U7 + delegation),
 * Section 7 (Pairwise TC-PW2, U3, TC-PW4, TC-PW5, U6, TC-PW7), Section 8 (Decision
 * Coverage DC-01..DC-12), and Section 9 (MC/DC MC-01..MC-22).</p>
 */
@DisplayName("U2-U7 - ScholarshipService")
class ScholarshipServiceTest {

    private static final String ERR_NULL = "Student profile must not be null.";
    private static final String ERR_GPA = "GPA must be between 0.0 and 10.0.";
    private static final String ERR_INCOME = "Family income must be >= 0.";
    private static final String ERR_DISTANCE = "Distance from campus must be >= 0.";
    private static final String ERR_DISABILITY = "Disability degree must be between 0 and 100.";
    private static final String ERR_SIBLINGS = "Number of siblings must be >= 0.";

    private final ScholarshipService service = new ScholarshipService();

    private static double parseDouble(String raw) {
        String s = raw.trim();
        return "NaN".equals(s) ? Double.NaN : Double.parseDouble(s);
    }

    private static String expectedMessage(String code) {
        return switch (code.trim()) {
            case "IAE_NULL" -> ERR_NULL;
            case "IAE_GPA" -> ERR_GPA;
            case "IAE_INCOME" -> ERR_INCOME;
            case "IAE_DISTANCE" -> ERR_DISTANCE;
            case "IAE_DISABILITY" -> ERR_DISABILITY;
            case "IAE_SIBLINGS" -> ERR_SIBLINGS;
            default -> throw new IllegalArgumentException("Unknown exception code: " + code);
        };
    }

    private void assertIsValidOutcome(StudentProfile profile, String expected) {
        if ("true".equals(expected.trim())) {
            assertTrue(service.isValidProfile(profile));
        } else {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.isValidProfile(profile));
            assertEquals(expectedMessage(expected), ex.getMessage());
        }
    }

    // =========================================================================
    // Section 4 - Individual Test Values & Single-Fault Tests
    // =========================================================================

    @Nested
    @DisplayName("Section 4 - U2 isValidProfile single-attribute boundaries")
    class Section4IsValidProfileTests {

        @Test
        @DisplayName("U2-null: isValidProfile(null) -> IAE (null)")
        void nullProfile() {
            assertIsValidOutcome(null, "IAE_NULL");
        }

        @ParameterizedTest(name = "U2-val {0}: ({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "gpa=-0.001,        -0.001, 0,      0,      0,   0,  IAE_GPA",
                "gpa=0,             0,      0,      0,      0,   0,  true",
                "gpa=10,            10,     0,      0,      0,   0,  true",
                "gpa=10.001,        10.001, 0,      0,      0,   0,  IAE_GPA",
                "gpa=NaN,           NaN,    0,      0,      0,   0,  true",
                "income=-0.001,     5.0,    -0.001, 0,      0,   0,  IAE_INCOME",
                "income=0,          5.0,    0,      0,      0,   0,  true",
                "distance=-0.001,   5.0,    0,      -0.001, 0,   0,  IAE_DISTANCE",
                "distance=0,        5.0,    0,      0,      0,   0,  true",
                "disability=-1,     5.0,    0,      0,      -1,  0,  IAE_DISABILITY",
                "disability=0,      5.0,    0,      0,      0,   0,  true",
                "disability=100,    5.0,    0,      0,      100, 0,  true",
                "disability=101,    5.0,    0,      0,      101, 0,  IAE_DISABILITY",
                "siblings=-1,       5.0,    0,      0,      0,   -1, IAE_SIBLINGS",
                "siblings=0,        5.0,    0,      0,      0,   0,  true"
        })
        void singleAttributeValidation(String label, String gpa, double income, double distance,
                                       int disability, int siblings, String expected) {
            StudentProfile profile = new StudentProfile(
                    parseDouble(gpa), income, distance, disability, siblings);
            assertIsValidOutcome(profile, expected);
        }
    }

    @Nested
    @DisplayName("Section 4 - U7 determineScholarship single-fault tests (S-01 to S-10)")
    class Section4SingleFaultTests {

        @Test
        @DisplayName("S-08: determineScholarship(null) -> IAE (null)")
        void s08NullStudent() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.determineScholarship(null));
            assertEquals(ERR_NULL, ex.getMessage());
        }

        @ParameterizedTest(name = "{0}: determineScholarship({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "S-01, -0.001, 15000,  60,     0,   0,  IAE_GPA",
                "S-02, 10.001, 15000,  60,     0,   0,  IAE_GPA",
                "S-03, 7.0,    -0.001, 60,     0,   0,  IAE_INCOME",
                "S-04, 7.0,    15000,  -0.001, 0,   0,  IAE_DISTANCE",
                "S-05, 7.0,    15000,  60,     -1,  0,  IAE_DISABILITY",
                "S-06, 7.0,    15000,  60,     101, 0,  IAE_DISABILITY",
                "S-07, 7.0,    15000,  60,     0,   -1, IAE_SIBLINGS"
        })
        void invalidSingleFaults(String id, double gpa, double income, double distance,
                                 int disability, int siblings, String expectedCode) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, disability, siblings);
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.determineScholarship(profile));
            assertEquals(expectedMessage(expectedCode), ex.getMessage());
        }

        @Test
        @DisplayName("S-09: gpa = NaN -> NONE (NaN passes validation)")
        void s09GpaNanReturnsNone() {
            StudentProfile profile = new StudentProfile(Double.NaN, 15000.0, 60.0, 0, 0);
            assertEquals(NONE, service.determineScholarship(profile));
        }

        @Test
        @DisplayName("S-10: distanceFromCampus = 22000 -> NONE (beyond 20,000 km limit)")
        void s10DistanceBeyondEarthLimitReturnsNone() {
            StudentProfile profile = new StudentProfile(7.0, 15000.0, 22000.0, 0, 0);
            assertEquals(NONE, service.determineScholarship(profile));
        }
    }

    // =========================================================================
    // Section 6 - Each-Use Coverage
    // =========================================================================

    @Nested
    @DisplayName("Section 6 - Each-Use Coverage (TC-U2 to TC-U7 + delegation)")
    class Section6EachUseTests {

        @ParameterizedTest(name = "{0}: isValidProfile({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "TC-U2-01, -0.001, -0.001, -0.001, -1,  -1, IAE_GPA",
                "TC-U2-02, 0,      0,      0,      0,   0,  true",
                "TC-U2-03, 10,     -0.001, -0.001, 100, -1, IAE_INCOME",
                "TC-U2-04, 10.001, 0,      0,      101, 0,  IAE_GPA",
                "TC-U2-05, NaN,    -0.001, -0.001, -1,  -1, IAE_INCOME"
        })
        void u2EachUse(String id, String gpa, double income, double distance,
                       int disability, int siblings, String expected) {
            StudentProfile profile = new StudentProfile(
                    parseDouble(gpa), income, distance, disability, siblings);
            assertIsValidOutcome(profile, expected);
        }

        @Test
        @DisplayName("TC-U2-06: isValidProfile(null) -> IAE (null)")
        void tcU206Null() {
            assertIsValidOutcome(null, "IAE_NULL");
        }

        @ParameterizedTest(name = "{0}: meetsExcellence(gpa={1}, income={2}) -> {3}")
        @CsvSource({
                "TC-U3-01, 0,     0,         false",
                "TC-U3-02, 8.499, 29999.999, false",
                "TC-U3-03, 8.5,   30000,     false",
                "TC-U3-04, 10,    0,         true"
        })
        void u3EachUse(String id, double gpa, double income, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, 0);
            assertEquals(expected, service.meetsExcellenceRequirements(profile));
        }

        @Test
        @DisplayName("U3 delegation: null -> IAE (null)")
        void u3DelegationNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsExcellenceRequirements(null));
            assertEquals(ERR_NULL, ex.getMessage());
        }

        @Test
        @DisplayName("U3 delegation: gpa=-0.001 -> IAE (GPA)")
        void u3DelegationInvalidGpa() {
            StudentProfile profile = new StudentProfile(-0.001, 0.0, 10.0, 0, 0);
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsExcellenceRequirements(profile));
            assertEquals(ERR_GPA, ex.getMessage());
        }

        @ParameterizedTest(name = "{0}: meetsResidence(gpa={1}, income={2}, distance={3}) -> {4}")
        @CsvSource({
                "TC-U4-01, 6.499, 19999.999, 50,        false",
                "TC-U4-02, 6.5,   20000,     50.001,    false",
                "TC-U4-03, 8.45,  19999.999, 20000,     true",
                "TC-U4-04, 8.499, 20000,     20000.001, false",
                "TC-U4-05, 8.5,   19999.999, 50,        false"
        })
        void u4EachUse(String id, double gpa, double income, double distance, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, 0, 0);
            assertEquals(expected, service.meetsResidenceRequirements(profile));
        }

        @Test
        @DisplayName("U4 delegation: null -> IAE (null)")
        void u4DelegationNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsResidenceRequirements(null));
            assertEquals(ERR_NULL, ex.getMessage());
        }

        @Test
        @DisplayName("U4 delegation: gpa=-0.001 -> IAE (GPA)")
        void u4DelegationInvalidGpa() {
            StudentProfile profile = new StudentProfile(-0.001, 15000.0, 60.0, 0, 0);
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsResidenceRequirements(profile));
            assertEquals(ERR_GPA, ex.getMessage());
        }

        @ParameterizedTest(name = "{0}: meetsLargeFamily(gpa={1}, income={2}, siblings={3}) -> {4}")
        @CsvSource({
                "TC-U5-01, 4.999, 14999.999, 0, false",
                "TC-U5-02, 5,     15000,     2, false",
                "TC-U5-03, 4.999, 14999.999, 3, false",
                "TC-U5-04, 5,     15000,     5, false"
        })
        void u5EachUse(String id, double gpa, double income, int siblings, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, siblings);
            assertEquals(expected, service.meetsLargeFamilyRequirements(profile));
        }

        @Test
        @DisplayName("U5 delegation: null -> IAE (null)")
        void u5DelegationNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsLargeFamilyRequirements(null));
            assertEquals(ERR_NULL, ex.getMessage());
        }

        @Test
        @DisplayName("U5 delegation: gpa=-0.001 -> IAE (GPA)")
        void u5DelegationInvalidGpa() {
            StudentProfile profile = new StudentProfile(-0.001, 10000.0, 10.0, 0, 3);
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsLargeFamilyRequirements(profile));
            assertEquals(ERR_GPA, ex.getMessage());
        }

        @ParameterizedTest(name = "{0}: meetsInclusion(disability={1}, gpa={2}) -> {3}")
        @CsvSource({
                "TC-U6-01, 0,   4.999, false",
                "TC-U6-02, 32,  5,     false",
                "TC-U6-03, 33,  4.999, false",
                "TC-U6-04, 100, 5,     true"
        })
        void u6EachUse(String id, int disability, double gpa, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, 40000.0, 10.0, disability, 0);
            assertEquals(expected, service.meetsInclusionRequirements(profile));
        }

        @Test
        @DisplayName("U6 delegation: null -> IAE (null)")
        void u6DelegationNull() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsInclusionRequirements(null));
            assertEquals(ERR_NULL, ex.getMessage());
        }

        @Test
        @DisplayName("U6 delegation: gpa=-0.001 -> IAE (GPA)")
        void u6DelegationInvalidGpa() {
            StudentProfile profile = new StudentProfile(-0.001, 40000.0, 10.0, 50, 0);
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.meetsInclusionRequirements(profile));
            assertEquals(ERR_GPA, ex.getMessage());
        }

        @ParameterizedTest(name = "{0}: determineScholarship({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "TC-U7-01, 0,     0,         0,         0,   0, NONE",
                "TC-U7-02, 4.999, 14999.999, 50,        32,  2, NONE",
                "TC-U7-03, 5,     15000,     50.001,    33,  3, INCLUSION",
                "TC-U7-04, 6.499, 19999.999, 20000,     100, 0, INCLUSION",
                "TC-U7-05, 6.5,   20000,     20000.001, 0,   2, NONE",
                "TC-U7-06, 8.45,  29999.999, 0,         32,  3, NONE",
                "TC-U7-07, 8.499, 30000,     50,        33,  0, INCLUSION",
                "TC-U7-08, 8.5,   0,         50.001,    100, 2, EXCELLENCE",
                "TC-U7-09, 10,    14999.999, 20000,     0,   3, EXCELLENCE"
        })
        void u7EachUse(String id, double gpa, double income, double distance,
                       int disability, int siblings, ScholarshipType expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, disability, siblings);
            assertEquals(expected, service.determineScholarship(profile));
        }
    }

    // =========================================================================
    // Section 7 - Pairwise Coverage
    // =========================================================================

    @Nested
    @DisplayName("Section 7 - Pairwise Coverage (U2, U3, U4, U5, U6, U7)")
    class Section7PairwiseTests {

        @ParameterizedTest(name = "{0}: isValidProfile({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "TC-PW2-01, -0.001, -0.001, -0.001, 100, -1, IAE_GPA",
                "TC-PW2-02, -0.001, 0,      0,      101, 0,  IAE_GPA",
                "TC-PW2-03, -0.001, -0.001, 0,      -1,  -1, IAE_GPA",
                "TC-PW2-04, -0.001, 0,      0,      0,   -1, IAE_GPA",
                "TC-PW2-05, 0,      -0.001, 0,      100, 0,  IAE_INCOME",
                "TC-PW2-06, 0,      0,      -0.001, -1,  -1, IAE_DISTANCE",
                "TC-PW2-07, 0,      -0.001, -0.001, 0,   0,  IAE_INCOME",
                "TC-PW2-08, 0,      -0.001, -0.001, 101, -1, IAE_INCOME",
                "TC-PW2-09, 10,     -0.001, -0.001, -1,  0,  IAE_INCOME",
                "TC-PW2-10, 10,     0,      0,      100, -1, IAE_SIBLINGS",
                "TC-PW2-11, 10,     0,      0,      0,   0,  true",
                "TC-PW2-12, 10,     0,      0,      101, -1, IAE_DISABILITY",
                "TC-PW2-13, 10.001, -0.001, 0,      101, -1, IAE_GPA",
                "TC-PW2-14, 10.001, 0,      -0.001, 100, 0,  IAE_GPA",
                "TC-PW2-15, 10.001, -0.001, 0,      -1,  -1, IAE_GPA",
                "TC-PW2-16, 10.001, 0,      0,      0,   -1, IAE_GPA",
                "TC-PW2-17, NaN,    -0.001, -0.001, 101, -1, IAE_INCOME",
                "TC-PW2-18, NaN,    0,      0,      0,   0,  true",
                "TC-PW2-19, NaN,    -0.001, -0.001, -1,  0,  IAE_INCOME",
                "TC-PW2-20, NaN,    -0.001, -0.001, 100, -1, IAE_INCOME"
        })
        void u2Pairwise(String id, String gpa, double income, double distance,
                        int disability, int siblings, String expected) {
            StudentProfile profile = new StudentProfile(
                    parseDouble(gpa), income, distance, disability, siblings);
            assertIsValidOutcome(profile, expected);
        }

        @Test
        @DisplayName("TC-PW2-21: isValidProfile(null) -> IAE (null)")
        void tcPw221Null() {
            assertIsValidOutcome(null, "IAE_NULL");
        }

        @ParameterizedTest(name = "U3-PW ({0}, {1}) -> {2}")
        @CsvSource({
                "0,     0,         false",
                "0,     29999.999, false",
                "0,     30000,     false",
                "8.499, 0,         false",
                "8.499, 29999.999, false",
                "8.499, 30000,     false",
                "8.5,   0,         true",
                "8.5,   29999.999, true",
                "8.5,   30000,     false",
                "10,    0,         true",
                "10,    29999.999, true",
                "10,    30000,     false"
        })
        void u3Pairwise(double gpa, double income, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, 0);
            assertEquals(expected, service.meetsExcellenceRequirements(profile));
        }

        @ParameterizedTest(name = "{0}: meetsResidence(gpa={1}, income={2}, distance={3}) -> {4}")
        @CsvSource({
                "TC-PW4-01, 6.499, 19999.999, 20000.001, false",
                "TC-PW4-02, 6.499, 20000,     50.001,    false",
                "TC-PW4-03, 6.499, 19999.999, 50,        false",
                "TC-PW4-04, 6.499, 19999.999, 20000,     false",
                "TC-PW4-05, 6.5,   19999.999, 50.001,    true",
                "TC-PW4-06, 6.5,   20000,     20000,     false",
                "TC-PW4-07, 6.5,   20000,     50,        false",
                "TC-PW4-08, 6.5,   20000,     20000.001, false",
                "TC-PW4-09, 8.45,  19999.999, 20000,     true",
                "TC-PW4-10, 8.45,  20000,     20000.001, false",
                "TC-PW4-11, 8.45,  20000,     50,        false",
                "TC-PW4-12, 8.45,  20000,     50.001,    false",
                "TC-PW4-13, 8.499, 19999.999, 20000,     true",
                "TC-PW4-14, 8.499, 20000,     50.001,    false",
                "TC-PW4-15, 8.499, 20000,     50,        false",
                "TC-PW4-16, 8.499, 19999.999, 20000.001, false",
                "TC-PW4-17, 8.5,   19999.999, 50.001,    false",
                "TC-PW4-18, 8.5,   20000,     20000.001, false",
                "TC-PW4-19, 8.5,   19999.999, 50,        false",
                "TC-PW4-20, 8.5,   19999.999, 20000,     false"
        })
        void u4Pairwise(String id, double gpa, double income, double distance, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, 0, 0);
            assertEquals(expected, service.meetsResidenceRequirements(profile));
        }

        @ParameterizedTest(name = "{0}: meetsLargeFamily(gpa={1}, income={2}, siblings={3}) -> {4}")
        @CsvSource({
                "TC-PW5-01, 4.999, 14999.999, 0, false",
                "TC-PW5-02, 5,     15000,     0, false",
                "TC-PW5-03, 4.999, 14999.999, 2, false",
                "TC-PW5-04, 5,     15000,     2, false",
                "TC-PW5-05, 5,     14999.999, 3, true",
                "TC-PW5-06, 4.999, 15000,     3, false",
                "TC-PW5-07, 5,     14999.999, 5, true",
                "TC-PW5-08, 4.999, 15000,     5, false"
        })
        void u5Pairwise(String id, double gpa, double income, int siblings, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, siblings);
            assertEquals(expected, service.meetsLargeFamilyRequirements(profile));
        }

        @ParameterizedTest(name = "U6-PW (disability={0}, gpa={1}) -> {2}")
        @CsvSource({
                "0,   4.999, false",
                "0,   5,     false",
                "32,  4.999, false",
                "32,  5,     false",
                "33,  4.999, false",
                "33,  5,     true",
                "100, 4.999, false",
                "100, 5,     true"
        })
        void u6Pairwise(int disability, double gpa, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, 40000.0, 10.0, disability, 0);
            assertEquals(expected, service.meetsInclusionRequirements(profile));
        }

        @ParameterizedTest(name = "{0}: determineScholarship({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "TC-PW7-01, 0,     0,         50.001,    100, 0, NONE",
                "TC-PW7-02, 0,     14999.999, 20000,     33,  3, NONE",
                "TC-PW7-03, 0,     15000,     0,         32,  2, NONE",
                "TC-PW7-04, 0,     19999.999, 20000.001, 0,   2, NONE",
                "TC-PW7-05, 0,     20000,     50,        32,  3, NONE",
                "TC-PW7-06, 0,     29999.999, 50.001,    33,  2, NONE",
                "TC-PW7-07, 0,     30000,     50,        100, 2, NONE",
                "TC-PW7-08, 4.999, 0,         0,         0,   3, NONE",
                "TC-PW7-09, 4.999, 14999.999, 50,        32,  0, NONE",
                "TC-PW7-10, 4.999, 15000,     20000.001, 33,  0, NONE",
                "TC-PW7-11, 4.999, 19999.999, 20000,     100, 2, NONE",
                "TC-PW7-12, 4.999, 20000,     0,         33,  2, NONE",
                "TC-PW7-13, 4.999, 29999.999, 50.001,    0,   3, NONE",
                "TC-PW7-14, 4.999, 30000,     50.001,    0,   0, NONE",
                "TC-PW7-15, 5,     0,         50,        33,  2, INCLUSION",
                "TC-PW7-16, 5,     14999.999, 50.001,    0,   2, NONE",
                "TC-PW7-17, 5,     15000,     20000,     100, 3, INCLUSION",
                "TC-PW7-18, 5,     19999.999, 0,         32,  0, NONE",
                "TC-PW7-19, 5,     20000,     20000.001, 0,   3, NONE",
                "TC-PW7-20, 5,     29999.999, 20000.001, 32,  0, NONE",
                "TC-PW7-21, 5,     30000,     0,         33,  3, INCLUSION",
                "TC-PW7-22, 6.499, 0,         20000,     32,  0, NONE",
                "TC-PW7-23, 6.499, 14999.999, 20000.001, 100, 3, INCLUSION",
                "TC-PW7-24, 6.499, 15000,     50.001,    0,   2, NONE",
                "TC-PW7-25, 6.499, 19999.999, 50,        33,  3, INCLUSION",
                "TC-PW7-26, 6.499, 20000,     0,         100, 0, INCLUSION",
                "TC-PW7-27, 6.499, 29999.999, 0,         100, 2, INCLUSION",
                "TC-PW7-28, 6.499, 30000,     20000.001, 32,  0, NONE",
                "TC-PW7-29, 6.5,   0,         20000.001, 0,   0, NONE",
                "TC-PW7-30, 6.5,   14999.999, 0,         32,  3, LARGE_FAMILY",
                "TC-PW7-31, 6.5,   15000,     50,        33,  2, INCLUSION",
                "TC-PW7-32, 6.5,   19999.999, 50.001,    100, 0, INCLUSION",
                "TC-PW7-33, 6.5,   20000,     20000,     0,   3, NONE",
                "TC-PW7-34, 6.5,   29999.999, 20000,     32,  2, NONE",
                "TC-PW7-35, 6.5,   30000,     20000,     32,  2, NONE",
                "TC-PW7-36, 8.45,  0,         20000,     32,  3, RESIDENCE",
                "TC-PW7-37, 8.45,  14999.999, 50,        0,   2, NONE",
                "TC-PW7-38, 8.45,  15000,     50.001,    100, 0, INCLUSION",
                "TC-PW7-39, 8.45,  19999.999, 0,         33,  3, INCLUSION",
                "TC-PW7-40, 8.45,  20000,     50.001,    32,  3, NONE",
                "TC-PW7-41, 8.45,  29999.999, 20000.001, 33,  0, INCLUSION",
                "TC-PW7-42, 8.45,  30000,     0,         33,  0, INCLUSION",
                "TC-PW7-43, 8.499, 0,         20000.001, 100, 2, INCLUSION",
                "TC-PW7-44, 8.499, 14999.999, 20000,     32,  0, RESIDENCE",
                "TC-PW7-45, 8.499, 15000,     50,        33,  3, INCLUSION",
                "TC-PW7-46, 8.499, 19999.999, 0,         0,   3, NONE",
                "TC-PW7-47, 8.499, 20000,     50.001,    32,  3, NONE",
                "TC-PW7-48, 8.499, 29999.999, 50,        32,  2, NONE",
                "TC-PW7-49, 8.499, 30000,     0,         33,  3, INCLUSION",
                "TC-PW7-50, 8.5,   0,         20000,     32,  3, EXCELLENCE",
                "TC-PW7-51, 8.5,   14999.999, 0,         100, 0, EXCELLENCE",
                "TC-PW7-52, 8.5,   15000,     50.001,    0,   2, EXCELLENCE",
                "TC-PW7-53, 8.5,   19999.999, 50,        33,  3, EXCELLENCE",
                "TC-PW7-54, 8.5,   20000,     20000.001, 32,  0, EXCELLENCE",
                "TC-PW7-55, 8.5,   29999.999, 50.001,    33,  0, EXCELLENCE",
                "TC-PW7-56, 8.5,   30000,     20000,     0,   0, NONE",
                "TC-PW7-57, 10,    0,         20000,     33,  0, EXCELLENCE",
                "TC-PW7-58, 10,    14999.999, 20000.001, 32,  3, EXCELLENCE",
                "TC-PW7-59, 10,    15000,     50.001,    100, 2, EXCELLENCE",
                "TC-PW7-60, 10,    19999.999, 0,         0,   3, EXCELLENCE",
                "TC-PW7-61, 10,    20000,     50,        33,  0, EXCELLENCE",
                "TC-PW7-62, 10,    29999.999, 0,         0,   2, EXCELLENCE",
                "TC-PW7-63, 10,    30000,     0,         100, 2, INCLUSION"
        })
        void u7Pairwise(String id, double gpa, double income, double distance,
                        int disability, int siblings, ScholarshipType expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, disability, siblings);
            assertEquals(expected, service.determineScholarship(profile));
        }
    }

    // =========================================================================
    // Section 8 - Decision Coverage (DC-01 to DC-12)
    // =========================================================================

    @Nested
    @DisplayName("Section 8 - Decision Coverage (DC-01 to DC-12)")
    class Section8DecisionCoverageTests {

        @Test
        @DisplayName("DC-01: isValidProfile(null) -> IAE (D1 = T)")
        void dc01Null() {
            assertIsValidOutcome(null, "IAE_NULL");
        }

        @ParameterizedTest(name = "{0}: isValidProfile({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "DC-02, -0.001, 0,      0,      0,   0,  IAE_GPA",
                "DC-03, 5,      -0.001, 0,      0,   0,  IAE_INCOME",
                "DC-04, 5,      0,      -0.001, 0,   0,  IAE_DISTANCE",
                "DC-05, 5,      0,      0,      101, 0,  IAE_DISABILITY",
                "DC-06, 5,      0,      0,      0,   -1, IAE_SIBLINGS",
                "DC-07, 5,      0,      0,      0,   0,  true"
        })
        void dcValidation(String id, double gpa, double income, double distance,
                          int disability, int siblings, String expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, disability, siblings);
            assertIsValidOutcome(profile, expected);
        }

        @ParameterizedTest(name = "{0}: determineScholarship({1}, {2}, {3}, {4}, {5}) -> {6}")
        @CsvSource({
                "DC-08, 9, 25000, 60, 0,  1, EXCELLENCE",
                "DC-09, 6, 40000, 10, 50, 0, INCLUSION",
                "DC-10, 7, 15000, 60, 0,  0, RESIDENCE",
                "DC-11, 6, 10000, 10, 0,  3, LARGE_FAMILY",
                "DC-12, 4, 40000, 10, 0,  0, NONE"
        })
        void dcDetermineScholarship(String id, double gpa, double income, double distance,
                                    int disability, int siblings, ScholarshipType expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, disability, siblings);
            assertEquals(expected, service.determineScholarship(profile));
        }
    }

    // =========================================================================
    // Section 9 - MC/DC Coverage (MC-01 to MC-22)
    // =========================================================================

    @Nested
    @DisplayName("Section 9 - MC/DC Coverage (MC-01 to MC-22)")
    class Section9McdcTests {

        @ParameterizedTest(name = "{0} (D2): isValidProfile(gpa={1}) -> {2}")
        @CsvSource({
                "MC-01, -0.001, IAE_GPA",
                "MC-02, 10.001, IAE_GPA",
                "MC-03, 5,      true"
        })
        void d2GpaRange(String id, double gpa, String expected) {
            assertIsValidOutcome(new StudentProfile(gpa, 0.0, 0.0, 0, 0), expected);
        }

        @ParameterizedTest(name = "{0} (D5): isValidProfile(disability={1}) -> {2}")
        @CsvSource({
                "MC-04, -1,  IAE_DISABILITY",
                "MC-05, 101, IAE_DISABILITY",
                "MC-06, 50,  true"
        })
        void d5DisabilityRange(String id, int disability, String expected) {
            assertIsValidOutcome(new StudentProfile(5.0, 0.0, 0.0, disability, 0), expected);
        }

        @ParameterizedTest(name = "{0} (D7): meetsExcellence(gpa={1}, income={2}) -> {3}")
        @CsvSource({
                "MC-07, 9,     25000, true",
                "MC-08, 8.499, 25000, false",
                "MC-09, 9,     30000, false"
        })
        void d7Excellence(String id, double gpa, double income, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, 0);
            assertEquals(expected, service.meetsExcellenceRequirements(profile));
        }

        @ParameterizedTest(name = "{0} (D8): meetsResidence(gpa={1}, income={2}, distance={3}) -> {4}")
        @CsvSource({
                "MC-10, 7,     15000, 60,        true",
                "MC-11, 6.499, 15000, 60,        false",
                "MC-12, 8.5,   15000, 60,        false",
                "MC-13, 7,     20000, 60,        false",
                "MC-14, 7,     15000, 50,        false",
                "MC-15, 7,     15000, 20000.001, false"
        })
        void d8Residence(String id, double gpa, double income, double distance, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, distance, 0, 0);
            assertEquals(expected, service.meetsResidenceRequirements(profile));
        }

        @ParameterizedTest(name = "{0} (D9): meetsLargeFamily(gpa={1}, income={2}, siblings={3}) -> {4}")
        @CsvSource({
                "MC-16, 5,     14999.999, 3, true",
                "MC-17, 4.999, 14999.999, 3, false",
                "MC-18, 5,     15000,     3, false",
                "MC-19, 5,     14999.999, 2, false"
        })
        void d9LargeFamily(String id, double gpa, double income, int siblings, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, income, 10.0, 0, siblings);
            assertEquals(expected, service.meetsLargeFamilyRequirements(profile));
        }

        @ParameterizedTest(name = "{0} (D10): meetsInclusion(disability={1}, gpa={2}) -> {3}")
        @CsvSource({
                "MC-20, 33, 5,     true",
                "MC-21, 32, 5,     false",
                "MC-22, 33, 4.999, false"
        })
        void d10Inclusion(String id, int disability, double gpa, boolean expected) {
            StudentProfile profile = new StudentProfile(gpa, 40000.0, 10.0, disability, 0);
            assertEquals(expected, service.meetsInclusionRequirements(profile));
        }
    }
}
