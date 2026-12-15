package net.onefivefour.echolist.feature.tasksettings.ui

import net.onefivefour.echolist.core.notifications.domain.NotificationPermissionRequester

import net.onefivefour.echolist.core.notifications.domain.NotificationPermissionChecker

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.boolean
import io.kotest.property.checkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceInterval

/**
 * Property-based tests for MainTaskSettingsViewModel notification toggle logic.
 *
 * **Validates: Requirements 1.3, 1.4, 1.5, 2.3, 3.1, 3.4, 4.2, 4.3**
 */
@OptIn(ExperimentalCoroutinesApi::class, io.kotest.common.ExperimentalKotest::class)
internal class MainTaskSettingsViewModelNotificationPropertyTest : FunSpec({

    val testDispatcher = StandardTestDispatcher()

    beforeEach {
        Dispatchers.setMain(testDispatcher)
    }

    afterEach {
        Dispatchers.resetMain()
    }

    test("Feature: notification-permission-toggle, Property 1: Toggle-Konsistenz") {
        // **Validates: Requirements 1.3, 2.3**
        checkAll(PropTestConfig(iterations = 100), Arb.boolean()) { isEnabled ->
            runTest(testDispatcher) {
                val resultBus = MainTaskSettingsResultBus()
                val vm = MainTaskSettingsViewModel(
                    mainTaskId = "task-1",
                    currentDueDate = "2026-01-01",
                    currentRecurrence = "FREQ=DAILY",
                    isCurrentNotificationEnabled = !isEnabled,
                    permissionChecker = object : NotificationPermissionChecker {
                        override suspend fun isGranted(): Boolean = true
                    },
                    permissionRequester = object : NotificationPermissionRequester {
                        override suspend fun request(): Boolean = true
                    },
                    resultBus = resultBus
                )

                val resultDeferred = async { resultBus.results.first() }
                vm.onNotificationToggleChanged(isEnabled)
                testScheduler.advanceUntilIdle()

                val result = resultDeferred.await()
                result.isNotificationEnabled shouldBe isEnabled
            }
        }
    }

    test("Feature: notification-permission-toggle, Property 2: Recurrence.Off erhält die Notification-Einstellung") {
        // **Validates: Requirements 1.4, 1.5**
        checkAll(PropTestConfig(iterations = 100), Arb.boolean()) { isNotificationInitiallyEnabled ->
            runTest(testDispatcher) {
                val resultBus = MainTaskSettingsResultBus()
                val vm = MainTaskSettingsViewModel(
                    mainTaskId = "task-1",
                    currentDueDate = "2026-01-01",
                    currentRecurrence = "FREQ=DAILY",
                    isCurrentNotificationEnabled = isNotificationInitiallyEnabled,
                    permissionChecker = object : NotificationPermissionChecker {
                        override suspend fun isGranted(): Boolean = true
                    },
                    permissionRequester = object : NotificationPermissionRequester {
                        override suspend fun request(): Boolean = true
                    },
                    resultBus = resultBus
                )

                vm.onRecurrenceIntervalSelected(RecurrenceInterval.Off)

                val state = vm.uiState.value
                state.shouldBeInstanceOf<MainTaskSettingsUiState.Ready>()
                state.isNotificationEnabled shouldBe isNotificationInitiallyEnabled
                state.isNotificationToggleEnabled shouldBe true
            }
        }
    }

    test("Feature: notification-permission-toggle, Property 3: Berechtigungsprüfungs-Guard (onScreenLeaving)") {
        // **Validates: Requirements 3.1, 3.4**
        checkAll(PropTestConfig(iterations = 100), Arb.boolean(), Arb.boolean()) { isNotificationEnabled, isRecurrenceDisabled ->
            runTest(testDispatcher) {
                var wasCheckerCalled = false
                val resultBus = MainTaskSettingsResultBus()
                val vm = MainTaskSettingsViewModel(
                    mainTaskId = "task-1",
                    currentDueDate = "2026-01-01",
                    currentRecurrence = when {
                        isRecurrenceDisabled -> ""
                        else -> "FREQ=DAILY"
                    },
                    isCurrentNotificationEnabled = isNotificationEnabled,
                    permissionChecker = object : NotificationPermissionChecker {
                        override suspend fun isGranted(): Boolean {
                            wasCheckerCalled = true
                            return true
                        }
                    },
                    permissionRequester = object : NotificationPermissionRequester {
                        override suspend fun request(): Boolean = true
                    },
                    resultBus = resultBus
                )

                vm.onScreenLeaving()
                testScheduler.advanceUntilIdle()

                val shouldCallChecker = isNotificationEnabled
                wasCheckerCalled shouldBe shouldCallChecker
            }
        }
    }

    test(
        "Feature: notification-permission-toggle, Property 4: " +
            "Berechtigungsverweigerung erzwingt Deaktivierung (onScreenLeaving)"
    ) {
        // **Validates: Requirements 4.2, 4.3**
        checkAll(
            PropTestConfig(iterations = 100),
            Arb.boolean()
        ) { shouldRequesterThrow ->
            runTest(testDispatcher) {
                val resultBus = MainTaskSettingsResultBus()
                val vm = MainTaskSettingsViewModel(
                    mainTaskId = "task-1",
                    currentDueDate = "2026-01-15",
                    currentRecurrence = "FREQ=DAILY",
                    isCurrentNotificationEnabled = true,
                    permissionChecker = object : NotificationPermissionChecker {
                        override suspend fun isGranted(): Boolean = false
                    },
                    permissionRequester = object : NotificationPermissionRequester {
                        override suspend fun request(): Boolean {
                            if (shouldRequesterThrow) {
                                throw RuntimeException("Permission dialog failed")
                            }
                            return false
                        }
                    },
                    resultBus = resultBus
                )

                val resultDeferred = async { resultBus.results.first() }
                vm.onScreenLeaving()
                testScheduler.advanceUntilIdle()

                val result = resultDeferred.await()
                result.isNotificationEnabled shouldBe false
            }
        }
    }
})