package farida.world_monitor_transport.ingestion.digitraffic;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class AisValuesTest {

    private static final Instant REF = Instant.parse("2026-12-11T11:40:25Z");

    @Test
    void decodesEtaBitField() {
        assertThat(AisValues.decodeEta(807365, REF)).isEqualTo(Instant.parse("2026-12-10T07:05:00Z"));
    }

    @Test
    void etaPicksTheYearClosestToTheReference() {
        int jan2At10 = (1 << 16) | (2 << 11) | (10 << 6);
        assertThat(AisValues.decodeEta(jan2At10, Instant.parse("2026-12-30T00:00:00Z")))
                .isEqualTo(Instant.parse("2027-01-02T10:00:00Z"));
    }

    @Test
    void etaNotAvailableOrInvalidIsNull() {
        assertThat(AisValues.decodeEta(1596, REF)).isNull();
        assertThat(AisValues.decodeEta(0, REF)).isNull();
        assertThat(AisValues.decodeEta(null, REF)).isNull();
        int feb31 = (2 << 16) | (31 << 11);
        assertThat(AisValues.decodeEta(feb31, REF)).isNull();
    }

    @Test
    void speedNotAvailableOrImplausibleIsNull() {
        assertThat(AisValues.speedOrNull(102.3)).isNull();
        assertThat(AisValues.speedOrNull(102.2)).isNull();
        assertThat(AisValues.speedOrNull(54.5)).isNull();
        assertThat(AisValues.speedOrNull(-1.0)).isNull();
        assertThat(AisValues.speedOrNull(12.4)).isEqualTo(12.4);
        assertThat(AisValues.speedOrNull(0.0)).isEqualTo(0.0);
    }

    @Test
    void courseAndHeadingNotAvailableAreNull() {
        assertThat(AisValues.courseOrNull(360.0)).isNull();
        assertThat(AisValues.courseOrNull(359.9)).isEqualTo(359.9);
        assertThat(AisValues.headingOrNull(511)).isNull();
        assertThat(AisValues.headingOrNull(0)).isZero();
    }

    @Test
    void positionValidation() {
        assertThat(AisValues.isValidPosition(60.5, 28.0)).isTrue();
        assertThat(AisValues.isValidPosition(91.0, 181.0)).isFalse();
        assertThat(AisValues.isValidPosition(null, 28.0)).isFalse();
    }

    @Test
    void shipDetails() {
        assertThat(AisValues.draughtMetresOrNull(95)).isEqualTo(9.5);
        assertThat(AisValues.draughtMetresOrNull(0)).isNull();
        assertThat(AisValues.dimensionOrNull(0, 132)).isEqualTo(132);
        assertThat(AisValues.dimensionOrNull(0, 0)).isNull();
        assertThat(AisValues.imoOrNull(0L)).isNull();
        assertThat(AisValues.imoOrNull(9630028L)).isEqualTo(9630028);
        assertThat(AisValues.isValidMmsi(0L)).isFalse();
        assertThat(AisValues.isValidMmsi(1_000_000_000L)).isFalse();
    }

    @Test
    void cleansFreeText() {
        assertThat(AisValues.textOrNull("  RU   LED@@@ ", 120)).isEqualTo("RU LED");
        assertThat(AisValues.textOrNull("@@@@", 120)).isNull();
        assertThat(AisValues.textOrNull("line\nbreak", 120)).isEqualTo("line break");
        assertThat(AisValues.textOrNull("ABCDEFGHIJ", 4)).isEqualTo("ABCD");
    }
}
