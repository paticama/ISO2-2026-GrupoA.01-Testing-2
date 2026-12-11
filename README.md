# ISO2-2026-GrupoA.01-Testing-2

Pair 2: Åsta & Victoria - Maven implementation of **Problem 2 (ET.02.03 - Second Problem: Scholarship Calculation)** for the Software Engineering 2 assignment (Step 1: *Implement the Program*).

## Project Structure

Base package: `es.universidad.scholarship`

- `StudentProfile`: immutable domain model holding student profile data (`gpa`, `familyIncome`, `distanceFromCampus`, `disabilityDegree`, `numberOfSiblings`) and its getters.
- `ScholarshipType`: enum defining the scholarship categories (`EXCELLENCE`, `RESIDENCE`, `LARGE_FAMILY`, `INCLUSION`, `NONE`).
- `ScholarshipService`: service implementing profile validation (`isValidProfile`) and scholarship evaluation (`determineScholarship`, `meetsExcellenceRequirements`, `meetsResidenceRequirements`, `meetsLargeFamilyRequirements`, `meetsInclusionRequirements`).

## Design Assumptions and Ambiguity Resolution

1. **Overlapping Scholarship Eligibility**:
   The problem statement notes that a student may simultaneously meet the criteria for multiple scholarships (for example, `EXCELLENCE` and `INCLUSION`, or `RESIDENCE` and `LARGE_FAMILY`). To ensure `determineScholarship(StudentProfile)` returns exactly one category, all eligibility rules are evaluated and a deterministic priority order is applied:
   1. `EXCELLENCE` (GPA >= 8.5 and family income < €30,000)
   2. `INCLUSION` (disability degree >= 33% and GPA >= 5.0)
   3. `RESIDENCE` (6.5 <= GPA <= 8.4, family income < €20,000, and distance > 50 km)
   4. `LARGE_FAMILY` (GPA >= 5.0, family income < €15,000, and >= 3 siblings)
   5. `NONE` (when none of the above apply)

2. **GPA Boundary Between `RESIDENCE` and `EXCELLENCE` (`8.4 < GPA < 8.5`)**:
   The original statement specifies `6.5–8.4` for `RESIDENCE` and `>= 8.5` for `EXCELLENCE`, leaving a gap between `8.4` and `8.5`. To avoid an uncovered interval, `RESIDENCE` is implemented with an exclusive upper bound of `< 8.5` (`6.5 <= GPA < 8.5`).
   
4. **Validation and Exceptions**:
   - `StudentProfile` does not validate in its constructor so that invalid profiles can be instantiated when testing `ScholarshipService.isValidProfile(StudentProfile)`.
   - `isValidProfile(StudentProfile)` (also invoked by `determineScholarship` and all `meets*Requirements` methods) throws `IllegalArgumentException` if the profile is `null` or any attribute is out of bounds (`gpa` outside `[0.0, 10.0]`, `familyIncome < 0`, `distanceFromCampus < 0`, `disabilityDegree` outside `[0, 100]`, or `numberOfSiblings < 0`).

5. **Return Type of `determineScholarship`**:
   The shared specification listed `ScholarshipCategory` as the return type while defining the enum as `ScholarshipType`; `ScholarshipType` is used for type consistency.

## Building and Testing with Maven

```bash
mvn clean test
```

Reports generated after `mvn test`:
- Test results (Surefire): `target/surefire-reports/`
- Coverage (JaCoCo): `target/site/jacoco/index.html`

## Step 3 - JUnit tests (Pair 1)

Step 3 (JUnit 5 implementation, Surefire & JaCoCo) was done by Pair 1: Antonio Natán Fechete Carpea & Patricia Camacho Rivallo on branch `hotfix/junit-tests` (created from `develop`), implementing every test case of Pair 3's Step 2 design document (`ISO2-2026-GrupoA01-Testing-P2.pdf`).

| Test class | Target units | Tests | Design sections covered |
|---|---|---:|---|
| `StudentProfileTest.java` | **U1** (`StudentProfile`) | 3 | Sec. 4, 6 & 7 (`P1`, `P2`, `P3`) |
| `ScholarshipTypeTest.java` | **U8** (`ScholarshipType`) | 4 | Sec. 4, 6 & 7 (`values()`, `valueOf` valid/lowercase/null) |
| `ScholarshipServiceTest.java` | **U2–U7** (`ScholarshipService`) | 232 | Sec. 4 (U2 boundaries + `S-01..S-10`), Sec. 6 (`TC-U2..TC-U7` + delegation), Sec. 7 (`TC-PW2`, U3, `TC-PW4`, `TC-PW5`, U6, `TC-PW7`), Sec. 8 (`DC-01..DC-12`), Sec. 9 (`MC-01..MC-22`) |

**Results (`mvn clean test`):** **239 tests run, 0 failures, 0 errors**.  
**JaCoCo coverage:** **92.0%** instructions (`263/286`), **100%** branches (`48/48`), **92.3%** lines (`60/65`), and **100%** instructions, branches, and lines across `StudentProfile`, `ScholarshipType`, and `ScholarshipService` (only `ScholarshipApplication.main` remains uncovered as entry-point wiring, excluded from the test design).
