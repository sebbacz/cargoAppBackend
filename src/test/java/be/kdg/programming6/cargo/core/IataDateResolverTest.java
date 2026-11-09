package be.kdg.programming6.cargo.core;

import be.kdg.programming6.cargo.domain.exception.InvalidTelegramException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IataDateResolverTest {

    private final IataDateResolver resolver = new IataDateResolver();



    @Test
    void readOnTheSameDayShouldGiveThatDay() {
        // Act
        LocalDate date = resolver.dateOf(9, at(2026, 1, 9, 12, 0));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 9), date);
    }

    @Test
    void readJustAfterMidnightTheNextDayShouldGiveTheDayBefore() {
        // Act
        LocalDate date = resolver.dateOf(9, at(2026, 1, 10, 0, 2));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 9), date);
    }

    @Test
    void readJustBeforeMidnightTheDayBeforeShouldGiveTheNextDay() {
        // Act
        LocalDate date = resolver.dateOf(9, at(2026, 1, 8, 23, 58));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 9), date);
    }

    @Test
    void readJustBeforeMidnightOnTheDayItselfShouldGiveThatDay() {
        // Act
        LocalDate date = resolver.dateOf(9, at(2026, 1, 9, 23, 58));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 9), date);
    }

    // month and year boundaries

    @Test
    void aDayEarlyInTheMonthReadAtTheEndOfTheMonthBeforeShouldFallInTheNextMonth() {
        // Act
        LocalDate date = resolver.dateOf(1, at(2026, 1, 31, 10, 0));

        // Assert
        assertEquals(LocalDate.of(2026, 2, 1), date);
    }

    @Test
    void aDayLateInTheMonthReadAtTheStartOfTheNextMonthShouldFallInThePreviousMonth() {
        // Act
        LocalDate date = resolver.dateOf(31, at(2026, 2, 1, 10, 0));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 31), date);
    }

    @Test
    void theNearestDateShouldCrossIntoTheNextYear() {
        // Act
        LocalDate date = resolver.dateOf(2, at(2025, 12, 30, 10, 0));

        // Assert
        assertEquals(LocalDate.of(2026, 1, 2), date);
    }

    @Test
    void theNearestDateShouldCrossIntoThePreviousYear() {
        // Act
        LocalDate date = resolver.dateOf(30, at(2026, 1, 2, 10, 0));

        // Assert
        assertEquals(LocalDate.of(2025, 12, 30), date);
    }

    @Test
    void whenTwoDatesAreEquallyNearTheFutureOneShouldBeTaken() {
        // Act - 15 February 2026: 1 February and 1 March are both 14 days away
        LocalDate date = resolver.dateOf(1, at(2026, 2, 15, 10, 0));

        // Assert
        assertEquals(LocalDate.of(2026, 3, 1), date);
    }

    @Test
    void aDayThatDoesNotExistInTheNearestMonthShouldBeInvalid() {
        // nearest 31st to 20 April would be in April, which has 30 days
        assertThrows(InvalidTelegramException.class, () -> resolver.dateOf(31, at(2026, 4, 20, 10, 0)));
    }

    @Test
    void dayZeroShouldBeInvalid() {
        assertThrows(InvalidTelegramException.class, () -> resolver.dateOf(0, at(2026, 1, 9, 10, 0)));
    }

    @Test
    void dayThirtyTwoShouldBeInvalid() {
        assertThrows(InvalidTelegramException.class, () -> resolver.dateOf(32, at(2026, 1, 9, 10, 0)));
    }

    @Test
    void theReadMomentShouldBeTakenInUtc() {
        // Arrange - 9 January 23:30 UTC is already 10 January in Brussels
        OffsetDateTime brussels = OffsetDateTime.of(2026, 1, 10, 0, 30, 0, 0, ZoneOffset.ofHours(1));

        // Act
        LocalDate date = resolver.dateOf(9, brussels);

        // Assert
        assertEquals(LocalDate.of(2026, 1, 9), date);
    }

    private static OffsetDateTime at(int year, int month, int day, int hour, int minute) {
        return OffsetDateTime.of(year, month, day, hour, minute, 0, 0, ZoneOffset.UTC);
    }
}
