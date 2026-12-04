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

import androidx.lifecycle.SavedStateHandle
import arrow.core.Either
import arrow.core.right
import app.cash.turbine.test
import ch.protonmail.android.mailbyoe.domain.model.ByoeTelemetryEvent
import ch.protonmail.android.mailbyoe.domain.model.ByoeUpsellCta
import ch.protonmail.android.mailbyoe.domain.usecase.ReportByoeTelemetryEvent
import ch.protonmail.android.mailcommon.domain.model.DataError
import ch.protonmail.android.mailcommon.presentation.Effect
import ch.protonmail.android.mailevents.domain.AppEventBroadcaster
import ch.protonmail.android.mailevents.domain.model.AppEvent
import ch.protonmail.android.mailfeatureflags.domain.model.FeatureFlag
import ch.protonmail.android.mailsession.domain.repository.EventLoopRepository
import ch.protonmail.android.mailsession.domain.model.User
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUserId
import ch.protonmail.android.mailsession.domain.usecase.ObserveUser
import ch.protonmail.android.mailtelemetry.domain.model.GeneralDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PlanSpecificDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PurchaseFlow
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailtelemetry.domain.model.UpsellExperimentFlag
import ch.protonmail.android.mailtelemetry.domain.model.UpsellModalVariant
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeAttempt
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeCancelledByUser
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeError
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeSuccess
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpsellShown
import ch.protonmail.android.mailupselling.domain.model.BlackFridayPhase
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.UpsellingEntryPoint
import ch.protonmail.android.mailupselling.domain.model.UpsellingTrigger
import ch.protonmail.android.mailupselling.domain.repository.UpsellRatingTriggerRepository
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentBlackFridayPhase
import ch.protonmail.android.mailupselling.domain.usecase.ObservePlanUpgrades
import ch.protonmail.android.mailupselling.domain.usecase.RecordBlackFridayOptOut
import ch.protonmail.android.mailupselling.domain.usecase.RecordPlusToUnlimitedOptOut
import ch.protonmail.android.mailupselling.domain.usecase.ResetPlanUpgradesCache
import ch.protonmail.android.mailupselling.domain.usecase.ResolvePlanBeforeUpgrade
import ch.protonmail.android.mailupselling.presentation.UpsellingContentReducer
import ch.protonmail.android.mailupselling.presentation.model.UpsellContentTheme
import ch.protonmail.android.mailupselling.presentation.model.UpsellingScreenContentOperation.UpsellingScreenContentEvent
import ch.protonmail.android.mailupselling.presentation.model.UpsellingScreenContentState
import ch.protonmail.android.mailupselling.presentation.model.UpsellingTelemetryPayload
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceListUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import ch.protonmail.android.mailupselling.presentation.ui.screen.UpsellingScreen.UpsellingEntryPointKey
import ch.protonmail.android.mailupselling.presentation.ui.screen.UpsellingScreen.UpsellingTriggerKey
import ch.protonmail.android.mailupselling.presentation.usecase.ResolveActiveUpsellTheme
import ch.protonmail.android.test.utils.rule.MainDispatcherRule
import ch.protonmail.android.testdata.user.UserIdTestData
import ch.protonmail.android.testdata.user.UserTestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import me.proton.android.core.payment.domain.model.ProductOfferDetail
import org.junit.Rule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

internal class UpsellingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val appScope = CoroutineScope(mainDispatcherRule.testDispatcher)

    private val savedStateHandle = mockk<SavedStateHandle>()
    private val observePlanUpgrades = mockk<ObservePlanUpgrades>()
    private val upsellingContentReducer = mockk<UpsellingContentReducer>()
    private val eventLoopRepository = mockk<EventLoopRepository>(relaxed = true)
    private val observePrimaryUserId = mockk<ObservePrimaryUserId> {
        coEvery { this@mockk() } returns flowOf(UserIdTestData.userId)
    }
    private val userFlow = MutableStateFlow<Either<DataError, User>>(UserTestData.freeUser.right())
    private val observeUser = mockk<ObserveUser> {
        every { this@mockk(UserIdTestData.userId) } returns userFlow
    }
    private val resetUpgradeCache = mockk<ResetPlanUpgradesCache>()
    private val appEventBroadcaster = mockk<AppEventBroadcaster>()
    private val recordUpgradeAttempt = mockk<RecordUpgradeAttempt>(relaxUnitFun = true)
    private val recordUpgradeCancelledByUser = mockk<RecordUpgradeCancelledByUser>(relaxUnitFun = true)
    private val recordUpgradeError = mockk<RecordUpgradeError>(relaxUnitFun = true)
    private val recordUpgradeSuccess = mockk<RecordUpgradeSuccess>(relaxUnitFun = true)
    private val recordUpsellShown = mockk<RecordUpsellShown>(relaxUnitFun = true)
    private val upsellRatingTriggerRepository = mockk<UpsellRatingTriggerRepository>(relaxUnitFun = true)
    private val resolveActiveUpsellTheme = mockk<ResolveActiveUpsellTheme>(relaxed = true)
    private val recordPlusToUnlimitedOptOut = mockk<RecordPlusToUnlimitedOptOut>(relaxUnitFun = true)
    private val recordBlackFridayOptOut = mockk<RecordBlackFridayOptOut>(relaxUnitFun = true)
    private val resolvePlanBeforeUpgrade = mockk<ResolvePlanBeforeUpgrade> {
        coEvery { this@mockk() } returns "free"
    }
    private val getCurrentBlackFridayPhase = mockk<GetCurrentBlackFridayPhase> {
        coEvery { this@mockk() } returns BlackFridayPhase.None
    }
    private val sdkPurchaseEnabled = mockk<FeatureFlag<Boolean>> {
        coEvery { get() } returns false
    }
    private val reportByoeTelemetryEvent = mockk<ReportByoeTelemetryEvent>(relaxUnitFun = true)

    @AfterTest
    fun teardown() {
        unmockkAll()
    }

    @BeforeTest
    fun setup() {
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.Navbar)
        every {
            savedStateHandle.get<String>(UpsellingTriggerKey)
        } returns Json.encodeToString(UpsellingTrigger.UserTap)
        coEvery { appEventBroadcaster.emit(any()) } just runs
    }

    @Test
    fun `should record upsell shown with the tapped entry point when the screen loads`() = runTest {
        // Given
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(listOf(mockk()))
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }

        // When
        viewModel().state.test { awaitItem() }

        // Then
        coVerify(exactly = 1) {
            recordUpsellShown(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                )
            )
        }
    }

    @Test
    fun `should record upsell shown as dollar promo when the intro price buttons show`() = runTest {
        // Given
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(listOf(mockk()))
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk {
                every { variant } returns PlanUpgradeVariant.IntroductoryPrice
                every { list } returns mockk<PlanUpgradeInstanceListUiModel.Data.IntroPrice> {
                    every { shorterCycle } returns mockk<PlanUpgradeInstanceUiModel.Promotional>()
                }
            }
        }

        // When
        viewModel().state.test { awaitItem() }

        // Then
        coVerify(exactly = 1) {
            recordUpsellShown(
                UserIdTestData.userId,
                GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.DOLLAR_PROMO,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = "intro_price"
                )
            )
        }
    }

    @Test
    fun `should report the auto trigger entry point when the screen opened automatically`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingTriggerKey)
        } returns Json.encodeToString(UpsellingTrigger.AutoTrigger)
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(listOf(mockk()))
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }

        // When
        val vm = viewModel()
        vm.state.test { awaitItem() }
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        val expectedDimensions = GeneralDimensions(
            upsellEntryPoint = UpsellEntryPoint.AUTO_TRIGGER,
            planBeforeUpgrade = "free",
            modalVariant = UpsellModalVariant.COMPARISON_PLUS,
            upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
            promoCampaign = null
        )
        coVerify(exactly = 1) {
            recordUpsellShown(UserIdTestData.userId, expectedDimensions)
            recordUpgradeAttempt(
                UserIdTestData.userId,
                expectedDimensions,
                PlanSpecificDimensions(
                    selectedPlan = "Mail Plus",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should report the post onboarding entry point when the screen opened right after onboarding`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingTriggerKey)
        } returns Json.encodeToString(UpsellingTrigger.PostOnboarding)
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(listOf(mockk()))
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }

        // When
        viewModel().state.test { awaitItem() }

        // Then
        coVerify(exactly = 1) {
            recordUpsellShown(
                UserIdTestData.userId,
                GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.POST_ONBOARDING,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                )
            )
        }
    }

    @Test
    fun `should report the onboarding experiment flag for the onboarding single offer`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.PostOnboarding)
        every {
            savedStateHandle.get<String>(UpsellingTriggerKey)
        } returns Json.encodeToString(UpsellingTrigger.PostOnboarding)
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.PostOnboarding) } returns flowOf(listOf(mockk()))
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }

        // When
        viewModel().state.test { awaitItem() }

        // Then
        coVerify(exactly = 1) {
            recordUpsellShown(
                UserIdTestData.userId,
                GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.POST_ONBOARDING,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailMobileOnboardingUpsellExperiment"),
                    promoCampaign = null
                )
            )
        }
    }

    @Test
    fun `should return loading error when plans fetching returns an empty list`() = runTest {
        // Given
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        val expectedFailure = mockk<UpsellingScreenContentState.Error>()
        coEvery {
            upsellingContentReducer.newStateFrom(UpsellingScreenContentEvent.LoadingError.NoSubscriptions)
        } returns expectedFailure

        // When
        viewModel().state.test {
            assertEquals(expectedFailure, awaitItem())
        }

        coVerify {
            upsellingContentReducer.newStateFrom(UpsellingScreenContentEvent.LoadingError.NoSubscriptions)
        }
        confirmVerified(upsellingContentReducer)
    }

    @Test
    fun `should return loading error when timeout occurs waiting for non-empty plans`() = runTest {
        // Given
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flow {
            emit(emptyList())
            delay(15.seconds)
        }

        val expectedFailure = mockk<UpsellingScreenContentState.Error>()
        coEvery {
            upsellingContentReducer.newStateFrom(UpsellingScreenContentEvent.LoadingError.NoSubscriptions)
        } returns expectedFailure

        // When
        viewModel().state.test {
            awaitItem()

            advanceTimeBy(11.seconds)

            // Then
            assertEquals(expectedFailure, awaitItem())
        }
    }

    @Test
    fun `should return data state when plans fetching returns a valid list`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery {
            upsellingContentReducer.newStateFrom(
                operation = UpsellingScreenContentEvent.DataLoaded(
                    plans = expectedList,
                    upsellingEntryPoint = UpsellingEntryPoint.Feature.Navbar,
                    theme = null
                )
            )
        } returns expectedModel

        // When
        viewModel().state.test {
            // Then
            assertEquals(expectedModel, awaitItem())
        }

        coVerify {
            upsellingContentReducer.newStateFrom(
                UpsellingScreenContentEvent.DataLoaded(
                    plans = expectedList,
                    upsellingEntryPoint = UpsellingEntryPoint.Feature.Navbar,
                    theme = null
                )
            )
        }
        confirmVerified(upsellingContentReducer)
    }

    @Test
    fun `should emit OfferReceived when variant is IntroductoryPrice`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk {
                every { variant } returns PlanUpgradeVariant.IntroductoryPrice
                every { list } returns mockk<PlanUpgradeInstanceListUiModel.Data.IntroPrice> {
                    every { shorterCycle } returns mockk<PlanUpgradeInstanceUiModel.Promotional>()
                }
            }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        viewModel().state.test {
            assertEquals(expectedModel, awaitItem())
        }

        // Then
        coVerify(exactly = 1) { appEventBroadcaster.emit(AppEvent.OfferReceived("intro_price")) }
    }

    @Test
    fun `should emit OfferReceived when variant is BlackFriday Wave1`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave1 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        viewModel().state.test {
            assertEquals(expectedModel, awaitItem())
        }

        // Then
        coVerify(exactly = 1) { appEventBroadcaster.emit(AppEvent.OfferReceived("bf26_wave1")) }
    }

    @Test
    fun `should not emit OfferReceived when variant is Normal`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        viewModel().state.test {
            assertEquals(expectedModel, awaitItem())
        }

        // Then
        coVerify(exactly = 0) { appEventBroadcaster.emit(match { it is AppEvent.OfferReceived }) }
    }

    @Test
    fun `should emit OfferClicked when purchase clicked with promotional variant`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk {
                every { variant } returns PlanUpgradeVariant.IntroductoryPrice
                every { list } returns mockk<PlanUpgradeInstanceListUiModel.Data.IntroPrice> {
                    every { shorterCycle } returns mockk<PlanUpgradeInstanceUiModel.Promotional>()
                }
            }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.state.test {
            assertEquals(expectedModel, awaitItem())
        }
        vm.onPurchaseClicked()

        // Then
        coVerify(exactly = 1) { appEventBroadcaster.emit(AppEvent.OfferClicked("intro_price")) }
    }

    @Test
    fun `should not emit OfferClicked when purchase clicked with normal variant`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)

        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.state.test {
            assertEquals(expectedModel, awaitItem())
        }
        vm.onPurchaseClicked()

        // Then
        coVerify(exactly = 0) { appEventBroadcaster.emit(match { it is AppEvent.OfferClicked }) }
    }

    @Test
    fun `should record upgrade attempt`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Mail Plus",
                    selectedCycle = "Monthly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should record upgrade attempt with the plus to unlimited plan, flag and theme`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.PlusUnlimited)
        coEvery { resolvePlanBeforeUpgrade() } returns "mail2022"
        every { resolveActiveUpsellTheme(UserIdTestData.userId) } returns UpsellContentTheme.Drive
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.PlusUnlimited) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.Unlimited }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Proton Unlimited",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.PLUS_TO_UNLIMITED_DRIVE,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "drive"
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Proton Unlimited",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should record the current black friday wave on a plus to unlimited black friday upgrade attempt`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.PlusUnlimited)
        coEvery { resolvePlanBeforeUpgrade() } returns "mail2022"
        every { resolveActiveUpsellTheme(UserIdTestData.userId) } returns UpsellContentTheme.Drive
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.Active.Wave2
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.PlusUnlimited) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave1 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Proton Unlimited",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave2"
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Proton Unlimited",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should keep the wave read on load when it changes before a plus to unlimited attempt`() = runTest {
        // Given
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.PlusUnlimited)
        coEvery { resolvePlanBeforeUpgrade() } returns "mail2022"
        every { resolveActiveUpsellTheme(UserIdTestData.userId) } returns UpsellContentTheme.Drive
        coEvery { getCurrentBlackFridayPhase() } returnsMany listOf(
            BlackFridayPhase.Active.Wave1,
            BlackFridayPhase.Active.Wave2
        )
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.PlusUnlimited) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave1 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Proton Unlimited",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave1"
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Proton Unlimited",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should keep the layout wave on a free black friday attempt when the wave changes`() = runTest {
        // Given
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.Active.Wave2
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave1 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Proton Unlimited",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = "bf26_wave1"
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Proton Unlimited",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should keep black friday dimensions on a plus to unlimited attempt after the waves end`() = runTest {
        // Given
        coEvery { getCurrentBlackFridayPhase() } returns BlackFridayPhase.None
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(UpsellingEntryPoint.Feature.PlusUnlimited)
        coEvery { resolvePlanBeforeUpgrade() } returns "mail2022"
        every { resolveActiveUpsellTheme(UserIdTestData.userId) } returns UpsellContentTheme.Drive
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.PlusUnlimited) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave1 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeAttempt(
            UpsellingTelemetryPayload(
                selectedPlan = "Proton Unlimited",
                selectedCycle = "Yearly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeAttempt(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.NAVBAR_UPSELL,
                    planBeforeUpgrade = "mail2022",
                    modalVariant = UpsellModalVariant.COMPARISON_UNLIMITED,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7PlusToUnlimitedUpsell"),
                    promoCampaign = "bf26_wave1"
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Proton Unlimited",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should record upgrade cancelled by user`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeCancelledByUser(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeCancelledByUser(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Mail Plus",
                    selectedCycle = "Monthly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should record upgrade error`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeError(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeError(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Mail Plus",
                    selectedCycle = "Monthly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should record upgrade success`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeSuccess(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        coVerify(exactly = 1) {
            recordUpgradeSuccess(
                userId = UserIdTestData.userId,
                generalDimensions = GeneralDimensions(
                    upsellEntryPoint = UpsellEntryPoint.MAILBOX_TOP_BAR,
                    planBeforeUpgrade = "free",
                    modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                    upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailAndroidV7UpsellPlanExperiment"),
                    promoCampaign = null
                ),
                planSpecificDimensions = PlanSpecificDimensions(
                    selectedPlan = "Mail Plus",
                    selectedCycle = "Monthly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.LEGACY
                )
            )
        }
    }

    @Test
    fun `should emit upsell success signal when recording upgrade success`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        val vm = viewModel()
        vm.recordUpgradeSuccess(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // Then
        verify(exactly = 1) { upsellRatingTriggerRepository.emitUpsellSuccess() }
    }

    @Test
    fun `should opt out of Black Friday offers after a Black Friday purchase`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.BlackFriday.Wave2 }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        viewModel().optOutOfBlackFridayAfterPurchase()

        // Then
        coVerify(exactly = 1) { recordBlackFridayOptOut(UserIdTestData.userId) }
        coVerify(exactly = 0) { recordPlusToUnlimitedOptOut(any()) }
    }

    @Test
    fun `should not opt out after a normal purchase`() = runTest {
        // Given
        val expectedList = listOf<ProductOfferDetail>(mockk(), mockk())
        coEvery { observePlanUpgrades(UpsellingEntryPoint.Feature.Navbar) } returns flowOf(expectedList)
        val expectedModel = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { variant } returns PlanUpgradeVariant.Normal.MailPlus }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns expectedModel

        // When
        viewModel().optOutOfBlackFridayAfterPurchase()

        // Then
        coVerify(exactly = 0) { recordBlackFridayOptOut(any()) }
        coVerify(exactly = 0) { recordPlusToUnlimitedOptOut(any()) }
    }

    @Test
    fun `should record the Black Friday opt-out when not showing again from a Black Friday offer`() = runTest {
        // Given
        val viewModel = viewModelShowing(PlanUpgradeVariant.BlackFriday.Wave2)

        // When
        viewModel.recordDoNotShowAgain()

        // Then
        coVerify(exactly = 1) { recordBlackFridayOptOut(UserIdTestData.userId) }
        coVerify(exactly = 0) { recordPlusToUnlimitedOptOut(any()) }
    }

    @Test
    fun `should record the Plus to Unlimited opt-out when not showing again from a regular offer`() = runTest {
        // Given
        val viewModel = viewModelShowing(PlanUpgradeVariant.Normal.Unlimited)

        // When
        viewModel.recordDoNotShowAgain()

        // Then
        coVerify(exactly = 1) { recordPlusToUnlimitedOptOut(UserIdTestData.userId) }
        coVerify(exactly = 0) { recordBlackFridayOptOut(any()) }
    }

    private suspend fun viewModelShowing(variant: PlanUpgradeVariant): UpsellingViewModel {
        coEvery { observePlanUpgrades(any()) } returns flowOf(listOf<ProductOfferDetail>(mockk(), mockk()))
        val model = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk { every { this@mockk.variant } returns variant }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns model
        return viewModel().also { viewModel ->
            viewModel.state.test { assertEquals(model, awaitItem()) }
        }
    }

    @Test
    fun `should close the screen when the subscription changes while it is open`() = runTest {
        // Given
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Error>()
        val vm = viewModel()
        assertEquals(Effect.empty(), vm.closeAfterUpgradedElsewhere.value)

        // When
        userFlow.value = UserTestData.paidUser.right()

        // Then
        assertEquals(Effect.of(Unit), vm.closeAfterUpgradedElsewhere.value)
    }

    @Test
    fun `should not close the screen while the subscription stays the same`() = runTest {
        // Given
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Error>()
        val vm = viewModel()

        // When
        userFlow.value = UserTestData.freeUser.copy(displayName = "renamed").right()

        // Then
        assertEquals(Effect.empty(), vm.closeAfterUpgradedElsewhere.value)
    }

    @Test
    fun `should not close the screen when the subscription changes after the user tapped buy`() = runTest {
        // Given
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Error>()
        val vm = viewModel()
        vm.onPurchaseClicked()

        // When
        userFlow.value = UserTestData.paidUser.right()

        // Then
        assertEquals(Effect.empty(), vm.closeAfterUpgradedElsewhere.value)
    }

    @Test
    fun `should close the screen when the subscription changes after a failed purchase`() = runTest {
        // Given
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Error>()
        val vm = viewModel()
        vm.onPurchaseClicked()
        vm.recordUpgradeError(
            UpsellingTelemetryPayload(
                selectedPlan = "Mail Plus",
                selectedCycle = "Monthly",
                upsellIsPromotional = false,
                modalVariant = UpsellModalVariant.COMPARISON_PLUS,
                isIntroOffer = false
            )
        )

        // When
        userFlow.value = UserTestData.paidUser.right()

        // Then
        assertEquals(Effect.of(Unit), vm.closeAfterUpgradedElsewhere.value)
    }

    @Test
    fun `should not close the screen when the plan ends while it is open`() = runTest {
        // Given
        userFlow.value = UserTestData.paidUser.right()
        coEvery { observePlanUpgrades(any()) } returns flowOf(emptyList())
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns mockk<UpsellingScreenContentState.Error>()
        val vm = viewModel()

        // When
        userFlow.value = UserTestData.freeUser.right()

        // Then
        assertEquals(Effect.empty(), vm.closeAfterUpgradedElsewhere.value)
    }

    private fun viewModel() = UpsellingViewModel(
        savedStateHandle,
        observePlanUpgrades,
        upsellingContentReducer,
        eventLoopRepository,
        observePrimaryUserId,
        observeUser,
        appScope,
        resetUpgradeCache,
        appEventBroadcaster,
        recordUpgradeAttempt,
        recordUpgradeCancelledByUser,
        recordUpgradeError,
        recordUpgradeSuccess,
        recordUpsellShown,
        upsellRatingTriggerRepository,
        resolveActiveUpsellTheme,
        recordPlusToUnlimitedOptOut,
        recordBlackFridayOptOut,
        resolvePlanBeforeUpgrade,
        getCurrentBlackFridayPhase,
        sdkPurchaseEnabled,
        reportByoeTelemetryEvent
    )

    @Test
    fun `given the connection limit upsell, when it shows, then the upsell wall is reported once`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeConnectionLimit)

        // When
        viewModel().state.test { awaitItem() }

        // Then
        verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellWallShown) }
        verify(exactly = 0) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellScreenShown) }
    }

    @Test
    fun `given the storage upsell, when it shows, then the upsell screen is reported once`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage)

        // When
        viewModel().state.test { awaitItem() }

        // Then
        verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellScreenShown) }
        verify(exactly = 0) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellWallShown) }
    }

    @Test
    fun `given another upsell, when it shows, then no BYOE upsell is reported`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.Navbar)

        // When
        viewModel().state.test { awaitItem() }

        // Then
        verify(exactly = 0) { reportByoeTelemetryEvent(any()) }
    }

    @Test
    fun `given the storage upsell, when the default plan is bought, then a primary CTA click is reported`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage)
        val viewModel = viewModel()

        viewModel.state.test {
            awaitItem()

            // When
            viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Yearly))

            // Then
            verify(exactly = 1) {
                reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellCtaClicked(ByoeUpsellCta.Primary))
            }
        }
    }

    @Test
    fun `given the storage upsell, when the other plan is bought, then a secondary CTA click is reported`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage)
        val viewModel = viewModel()

        viewModel.state.test {
            awaitItem()

            // When
            viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Monthly))

            // Then
            verify(exactly = 1) {
                reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellCtaClicked(ByoeUpsellCta.Secondary))
            }
        }
    }

    @Test
    fun `given the storage upsell at an intro price, when its only plan is bought, then a primary CTA is reported`() =
        runTest {
            // Given
            val introPrice = PlanUpgradeInstanceListUiModel.Data.IntroPrice(
                shorterCycle = mockk<PlanUpgradeInstanceUiModel.Promotional.IntroductoryPrice> {
                    every { cycle } returns PlanUpgradeCycle.Monthly
                },
                longerCycle = mockk<PlanUpgradeInstanceUiModel.Standard> {
                    every { cycle } returns PlanUpgradeCycle.Yearly
                }
            )
            givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage, plansList = introPrice)
            val viewModel = viewModel()

            viewModel.state.test {
                awaitItem()

                // When
                viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Monthly))

                // Then
                verify(exactly = 1) {
                    reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellCtaClicked(ByoeUpsellCta.Primary))
                }
            }
        }

    @Test
    fun `given the Black Friday wave 2 storage upsell, when its only plan is bought, then a primary CTA is reported`() =
        runTest {
            // Given
            val blackFridayWave2 = PlanUpgradeInstanceListUiModel.Data.BlackFriday(
                blackFridayVariant = PlanUpgradeVariant.BlackFriday.Wave2,
                shorterCycle = mockk<PlanUpgradeInstanceUiModel.Promotional.BlackFriday> {
                    every { cycle } returns PlanUpgradeCycle.Monthly
                },
                longerCycle = mockk<PlanUpgradeInstanceUiModel.Standard> {
                    every { cycle } returns PlanUpgradeCycle.Yearly
                }
            )
            givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage, plansList = blackFridayWave2)
            val viewModel = viewModel()

            viewModel.state.test {
                awaitItem()

                // When
                viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Monthly))

                // Then
                verify(exactly = 1) {
                    reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellCtaClicked(ByoeUpsellCta.Primary))
                }
            }
        }

    @Test
    fun `given the storage upsell, when the purchase succeeds or fails, then the outcome is reported`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeStorage)
        val viewModel = viewModel()

        // When
        viewModel.recordUpgradeSuccess(byoePayload(cycle = PlanUpgradeCycle.Yearly))
        viewModel.recordUpgradeError(byoePayload(cycle = PlanUpgradeCycle.Yearly))
        viewModel.recordUpgradeCancelledByUser(byoePayload(cycle = PlanUpgradeCycle.Yearly))

        // Then
        verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellSucceeded) }
        verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellFailed("upgrade_error")) }
        verify(exactly = 0) { reportByoeTelemetryEvent(ofType<ByoeTelemetryEvent.UpsellCtaClicked>()) }
    }

    @Test
    fun `given the connection limit upsell, when the default plan is bought, then a primary CTA click is reported`() =
        runTest {
            // Given
            givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeConnectionLimit)
            val viewModel = viewModel()

            viewModel.state.test {
                awaitItem()

                // When
                viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Yearly))

                // Then
                verify(exactly = 1) {
                    reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellCtaClicked(ByoeUpsellCta.Primary))
                }
            }
        }

    @Test
    fun `given the connection limit upsell, when the purchase succeeds or fails, then the outcome is reported`() =
        runTest {
            // Given
            givenPlansLoadedFor(UpsellingEntryPoint.Feature.ByoeConnectionLimit)
            val viewModel = viewModel()

            // When
            viewModel.recordUpgradeSuccess(byoePayload(cycle = PlanUpgradeCycle.Yearly))
            viewModel.recordUpgradeError(byoePayload(cycle = PlanUpgradeCycle.Yearly))
            viewModel.recordUpgradeCancelledByUser(byoePayload(cycle = PlanUpgradeCycle.Yearly))

            // Then
            verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellSucceeded) }
            verify(exactly = 1) { reportByoeTelemetryEvent(ByoeTelemetryEvent.UpsellFailed("upgrade_error")) }
        }

    @Test
    fun `given another upsell, when a plan is bought, then no BYOE upsell outcome is reported`() = runTest {
        // Given
        givenPlansLoadedFor(UpsellingEntryPoint.Feature.Navbar)
        val viewModel = viewModel()

        // When
        viewModel.recordUpgradeAttempt(byoePayload(cycle = PlanUpgradeCycle.Yearly))
        viewModel.recordUpgradeSuccess(byoePayload(cycle = PlanUpgradeCycle.Yearly))
        viewModel.recordUpgradeError(byoePayload(cycle = PlanUpgradeCycle.Yearly))

        // Then
        verify(exactly = 0) { reportByoeTelemetryEvent(any()) }
    }

    private fun givenPlansLoadedFor(
        entryPoint: UpsellingEntryPoint.Feature,
        plansList: PlanUpgradeInstanceListUiModel.Data = PlanUpgradeInstanceListUiModel.Data.StandardMailPlus(
            shorterCycle = mockk { every { cycle } returns PlanUpgradeCycle.Monthly },
            longerCycle = mockk { every { cycle } returns PlanUpgradeCycle.Yearly }
        )
    ) {
        every {
            savedStateHandle.get<String>(UpsellingEntryPointKey)
        } returns Json.encodeToString<UpsellingEntryPoint>(entryPoint)
        coEvery { observePlanUpgrades(entryPoint) } returns flowOf(listOf<ProductOfferDetail>(mockk()))
        val loaded = mockk<UpsellingScreenContentState.Data> {
            every { plans } returns mockk {
                every { variant } returns PlanUpgradeVariant.Normal.MailPlus
                every { list } returns plansList
            }
        }
        coEvery { upsellingContentReducer.newStateFrom(any()) } returns loaded
    }

    private fun byoePayload(cycle: PlanUpgradeCycle) = UpsellingTelemetryPayload(
        selectedPlan = "Mail Plus",
        selectedCycle = cycle.name,
        upsellIsPromotional = false,
        modalVariant = UpsellModalVariant.COMPARISON_PLUS,
        isIntroOffer = false
    )
}
