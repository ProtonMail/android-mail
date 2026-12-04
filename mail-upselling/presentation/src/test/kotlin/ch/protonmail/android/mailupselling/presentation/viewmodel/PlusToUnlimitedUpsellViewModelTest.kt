/*
 * Copyright (c) 2026 Proton Technologies AG
 * This file is part of Proton Technologies AG and Proton Mail.
 *
 * Proton Mail is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Proton Mail is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Proton Mail. If not, see <https://www.gnu.org/licenses/>.
 */

package ch.protonmail.android.mailupselling.presentation.viewmodel

import app.cash.turbine.test
import arrow.core.left
import arrow.core.right
import ch.protonmail.android.mailcommon.domain.model.DataError
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUserId
import ch.protonmail.android.mailtelemetry.domain.model.GeneralDimensions
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailtelemetry.domain.model.UpsellExperimentFlag
import ch.protonmail.android.mailtelemetry.domain.model.UpsellModalVariant
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpsellButtonTapped
import ch.protonmail.android.mailupselling.domain.model.BlackFridayPhase
import ch.protonmail.android.mailupselling.domain.model.PlusToUnlimitedOffer
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentBlackFridayPhase
import ch.protonmail.android.mailupselling.domain.usecase.ObservePlusToUnlimitedEligibility
import ch.protonmail.android.mailupselling.domain.usecase.ResolvePlanBeforeUpgrade
import ch.protonmail.android.mailupselling.presentation.model.PlusToUnlimitedEntryPointState
import ch.protonmail.android.mailupselling.presentation.model.UpsellContentTheme
import ch.protonmail.android.mailupselling.presentation.usecase.ResolveActiveUpsellTheme
import ch.protonmail.android.test.utils.rule.MainDispatcherRule
import ch.protonmail.android.testdata.user.UserIdTestData
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import me.proton.core.domain.entity.UserId
import org.junit.Rule
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class PlusToUnlimitedUpsellViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observePrimaryUserId = mockk<ObservePrimaryUserId> {
        every { this@mockk() } returns MutableStateFlow<UserId?>(UserIdTestData.userId)
    }
    private val observePlusToUnlimitedEligibility = mockk<ObservePlusToUnlimitedEligibility>()
    private val resolveActiveUpsellTheme = mockk<ResolveActiveUpsellTheme> {
        every { this@mockk(UserIdTestData.userId) } returns UpsellContentTheme.Drive
    }

    private val resolvePlanBeforeUpgrade = mockk<ResolvePlanBeforeUpgrade> {
        coEvery { this@mockk() } returns "mail2022"
    }
    private val recordUpsellButtonTapped = mockk<RecordUpsellButtonTapped> {
        coEvery { this@mockk(any(), any()) } just Runs
    }
    private val getCurrentBlackFridayPhase = mockk<GetCurrentBlackFridayPhase> {
        coEvery { this@mockk() } returns BlackFridayPhase.None
    }

    private fun viewModel() = PlusToUnlimitedUpsellViewModel(
        observePrimaryUserId,
        observePlusToUnlimitedEligibility,
        resolveActiveUpsellTheme,
        resolvePlanBeforeUpgrade,
        recordUpsellButtonTapped,
        getCurrentBlackFridayPhase
    )

    @AfterTest
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `resolves the active theme when the user is eligible`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.Regular.right())

        // When / Then
        viewModel().state.test {
            assertEquals(PlusToUnlimitedEntryPointState(UpsellContentTheme.Drive, isBlackFriday = false), awaitItem())
        }
    }

    @Test
    fun `resolves the active theme when the user is eligible for Black Friday`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.BlackFriday.right())

        // When / Then
        viewModel().state.test {
            assertEquals(PlusToUnlimitedEntryPointState(UpsellContentTheme.Drive, isBlackFriday = true), awaitItem())
        }
    }

    @Test
    fun `has no theme when the user is not eligible`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.None.right())

        // When / Then
        viewModel().state.test {
            assertEquals(null, awaitItem())
        }
    }

    @Test
    fun `keeps the last known verdict when the eligibility check fails`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.Regular.right(), DataError.Local.Unknown.left())

        // When / Then
        viewModel().state.test {
            assertEquals(PlusToUnlimitedEntryPointState(UpsellContentTheme.Drive, isBlackFriday = false), awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `records the upsell button tap with the plus to unlimited dimensions`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.Regular.right())
        val viewModel = viewModel()

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.recordUpsellButtonTapped(UpsellEntryPoint.NAVBAR_UPSELL)
        }

        // Then
        coVerify {
            recordUpsellButtonTapped(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.PLUS_TO_UNLIMITED_DRIVE,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "drive"
                )
            )
        }
    }

    @Test
    fun `records the black friday wave 1 campaign on the upsell button tap during wave 1`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.BlackFriday.right())
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.Active.Wave1
        val viewModel = viewModel()

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.recordUpsellButtonTapped(UpsellEntryPoint.NAVBAR_UPSELL)
        }

        // Then
        coVerify {
            recordUpsellButtonTapped(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave1"
                )
            )
        }
    }

    @Test
    fun `records the black friday wave 2 campaign on the upsell button tap during wave 2`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.BlackFriday.right())
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.Active.Wave2
        val viewModel = viewModel()

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.recordUpsellButtonTapped(UpsellEntryPoint.NAVBAR_UPSELL)
        }

        // Then
        coVerify {
            recordUpsellButtonTapped(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave2"
                )
            )
        }
    }

    @Test
    fun `records the black friday wave 1 campaign on the upsell button tap after the waves end`() = runTest {
        // Given
        every { observePlusToUnlimitedEligibility(UserIdTestData.userId) } returns
            flowOf(PlusToUnlimitedOffer.BlackFriday.right())
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.None
        val viewModel = viewModel()

        // When
        viewModel.state.test {
            awaitItem()
            viewModel.recordUpsellButtonTapped(UpsellEntryPoint.NAVBAR_UPSELL)
        }

        // Then
        coVerify {
            recordUpsellButtonTapped(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave1"
                )
            )
        }
    }
}
