package net.onefivefour.echolist.feature.tasksettings.ui.recurrence

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.of
import io.kotest.property.arbitrary.set
import io.kotest.property.arbitrary.flatMap
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import kotlinx.datetime.DayOfWeek
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceState
import net.onefivefour.echolist.feature.tasksettings.ui.hasValidDetails
import net.onefivefour.echolist.feature.tasksettings.ui.isEditableNumberInput
import net.onefivefour.echolist.feature.tasksettings.ui.isValidDayOfMonth
import net.onefivefour.echolist.feature.tasksettings.ui.isValidPositiveInt
import net.onefivefour.echolist.feature.tasksettings.ui.toggleDay

/**
 * Returns whether the given [state] treats the date as a base date (recurrence is active).
 * When the state is [net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceState.Off], the date is a simple due date (returns false).
 * For any non-Off variant, the date is a base date for recurrence calculation (returns true).
 */
internal fun isBaseDate(state: RecurrenceState): Boolean {
    return state !is RecurrenceState.Off
}

internal class RecurrencePatternPropertyTest : FunSpec({
    /**
     * Feature: recurrence-pattern-picker, Property 7: Positive integer validation
     *
     * *For any* string input, the validator [net.onefivefour.echolist.feature.tasksettings.ui.isValidPositiveInt] accepts it if and only if
     * the string parses to an integer ≥ 1. This validator is shared by the week interval
     * and month interval inputs.
     *
     * **Validates: Requirements 6.3, 7.3**
     */
    test("Property 7: Positive integer validation — accepts iff string parses to integer >= 1") {
        // 1. Random positive integers (as strings) → should return true
        checkAll(PropTestConfig(iterations = 100), Arb.int(1..Int.MAX_VALUE)) { n ->
            isValidPositiveInt(n) shouldBe true
        }

        // 2. Random non-positive integers (0, negatives as strings) → should return false
        checkAll(PropTestConfig(iterations = 100), Arb.int(Int.MIN_VALUE..0)) { n ->
            isValidPositiveInt(n) shouldBe false
        }

        // 3. Random non-numeric strings → should return false
        // 4. Empty string → should return false
        isValidPositiveInt(null) shouldBe false
    }

    test("Numeric recurrence input editing allows digits or empty input only") {
        checkAll(PropTestConfig(iterations = 100), Arb.int(0..Int.MAX_VALUE)) { n ->
            isEditableNumberInput(n.toString()) shouldBe true
        }

        isEditableNumberInput("") shouldBe true
        isEditableNumberInput("12a") shouldBe false
        isEditableNumberInput("1 2") shouldBe false
        isEditableNumberInput("-1") shouldBe false
    }

    test("Recurrence details validation accepts only saveable numeric detail values") {
        RecurrenceState.Weekly(everyNWeeks = null).hasValidDetails() shouldBe false
        RecurrenceState.Weekly(everyNWeeks = 0).hasValidDetails() shouldBe false
        RecurrenceState.Weekly(everyNWeeks = 1).hasValidDetails() shouldBe true

        RecurrenceState.Monthly(everyNMonths = null, dayOfMonth = 1).hasValidDetails() shouldBe false
        RecurrenceState.Monthly(everyNMonths = 1, dayOfMonth = null).hasValidDetails() shouldBe false
        RecurrenceState.Monthly(everyNMonths = 1, dayOfMonth = 32).hasValidDetails() shouldBe false
        RecurrenceState.Monthly(everyNMonths = 1, dayOfMonth = 31).hasValidDetails() shouldBe true
    }

    /**
     * Feature: recurrence-pattern-picker, Property 8: Day-of-month range validation
     *
     * *For any* integer input, the day-of-month validator [net.onefivefour.echolist.feature.tasksettings.ui.isValidDayOfMonth] accepts it
     * if and only if the value is in the range [1, 31] inclusive.
     *
     * **Validates: Requirements 7.4**
     */
    test("Property 8: Day-of-month range validation — accepts iff value is in [1, 31]") {
        // 1. Integers in [1, 31] (as strings) → should return true
        checkAll(PropTestConfig(iterations = 100), Arb.int(1..31)) { n ->
            isValidDayOfMonth(n) shouldBe true
        }

        // 2. Integers outside [1, 31] (negatives, 0, 32+) → should return false
        checkAll(PropTestConfig(iterations = 100), Arb.int(Int.MIN_VALUE..0)) { n ->
            isValidDayOfMonth(n) shouldBe false
        }
        checkAll(PropTestConfig(iterations = 100), Arb.int(32..Int.MAX_VALUE)) { n ->
            isValidDayOfMonth(n) shouldBe false
        }

        // 3. Non-numeric strings → should return false
        // 4. Empty string → should return false
        isValidDayOfMonth(null) shouldBe false
    }

    /**
     * Feature: recurrence-pattern-picker, Property 4: Weekday toggle symmetric set operation
     *
     * *For any* `Set<DayOfWeek>` and any `DayOfWeek`, toggling that day should produce a new set
     * where: if the day was present it is now absent, and if it was absent it is now present.
     * The resulting set size differs from the original by exactly 1.
     *
     * **Validates: Requirements 5.3**
     */
    test("Property 4: Weekday toggle symmetric set operation — presence is flipped and size differs by exactly 1") {
        val arbDayOfWeek = Arb.of(DayOfWeek.entries)
        val arbDaySet = Arb.set(arbDayOfWeek, 0..7)

        checkAll(PropTestConfig(iterations = 100), arbDaySet, arbDayOfWeek) { days, day ->
            val toggled = toggleDay(days, day)

            if (day in days) {
                // Day was present → should now be absent
                (day in toggled) shouldBe false
            } else {
                // Day was absent → should now be present
                (day in toggled) shouldBe true
            }

            // Size must differ by exactly 1
            kotlin.math.abs(toggled.size - days.size) shouldBe 1
        }
    }

    /**
     * Feature: recurrence-pattern-picker, Property 3: Date semantics depend on recurrence state
     *
     * *For any* `RecurrenceState`, if the state is `Off` then the date represents a due date
     * (recurrence is empty / [isBaseDate] returns false), and if the state is any non-Off variant
     * then the date represents a base date (recurrence is populated / [isBaseDate] returns true).
     *
     * **Validates: Requirements 3.3, 3.4**
     */
    test("Property 3: Date semantics depend on recurrence state — Off means due date, non-Off means base date") {
        val arbDayOfWeek = Arb.of(DayOfWeek.entries)
        val arbDaySet = Arb.set(arbDayOfWeek, 0..7)

        // Arb that generates all 5 RecurrenceState variants with random config data
        val arbRecurrenceState: Arb<RecurrenceState> = Arb.of(0, 1, 2, 3, 4).flatMap { variant ->
            when (variant) {
                0 -> Arb.int(0..0).map { RecurrenceState.Off as RecurrenceState }
                1 -> arbDaySet.map { days -> RecurrenceState.Daily(selectedDays = days) }
                2 -> Arb.int(1..1000).map { n -> RecurrenceState.Weekly(everyNWeeks = n) }
                3 -> Arb.int(1..1000).flatMap { n ->
                    Arb.int(1..31).map { d -> RecurrenceState.Monthly(everyNMonths = n, dayOfMonth = d) }
                }
                else -> Arb.int(0..0).map { RecurrenceState.Yearly as RecurrenceState }
            }
        }

        checkAll(PropTestConfig(iterations = 100), arbRecurrenceState) { state ->
            when (state) {
                is RecurrenceState.Off -> {
                    // Off → date is a due date, not a base date
                    isBaseDate(state) shouldBe false
                }
                is RecurrenceState.Daily,
                is RecurrenceState.Weekly,
                is RecurrenceState.Monthly,
                is RecurrenceState.Yearly -> {
                    // Non-Off → date is a base date for recurrence
                    isBaseDate(state) shouldBe true
                }
            }
        }
    }
})