/*
 * Copyright (c) 2025 Proton Technologies AG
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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import arrow.core.getOrElse
import ch.protonmail.android.design.compose.viewmodel.stopTimeoutMillis
import ch.protonmail.android.mailcommon.domain.coroutines.AppScope
import ch.protonmail.android.mailevents.domain.AppEventBroadcaster
import ch.protonmail.android.mailevents.domain.model.AppEvent
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsOnboardingUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.FeatureFlag
import ch.protonmail.android.mailsession.domain.model.hasSubscription
import ch.protonmail.android.mailsession.domain.repository.EventLoopRepository
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUser
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUserId
import ch.protonmail.android.mailupselling.domain.model.OnboardingUpsellVariant
import ch.protonmail.android.mailupselling.domain.usecase.GetOnboardingPlanUpgrades
import ch.protonmail.android.mailupselling.domain.usecase.GetOnboardingUpsellVariant
import ch.protonmail.android.mailupselling.domain.usecase.ResetPlanUpgradesCache
import ch.protonmail.android.mailupselling.presentation.OnboardingUpsellingReducer
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellOperation.OnboardingUpsellEvent
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.proton.core.domain.entity.UserId
import javax.inject.Inject

@HiltViewModel
internal class OnboardingUpsellViewModel @Inject constructor(
    observePrimaryUser: ObservePrimaryUser,
    private val onboardingUpsellReducer: OnboardingUpsellingReducer,
    private val getOnboardingPlanUpgrades: GetOnboardingPlanUpgrades,
    private val getOnboardingUpsellVariant: GetOnboardingUpsellVariant,
    @IsOnboardingUpsellEnabled private val isUpsellEnabled: FeatureFlag<Boolean>,
    private val appEventBroadcaster: AppEventBroadcaster,
    private val telemetryTracker: OnboardingUpsellTelemetryTracker,
    private val observePrimaryUserId: ObservePrimaryUserId,
    private val eventLoopRepository: EventLoopRepository,
    private val resetPlanUpgradesCache: ResetPlanUpgradesCache,
    @AppScope private val appScope: CoroutineScope
) : ViewModel() {

    private val variantByUser = mutableMapOf<UserId, OnboardingUpsellVariant>()

    val state: StateFlow<OnboardingUpsellState> = observePrimaryUser()
        .mapLatest { userResult ->
            val user = userResult?.getOrNull()
                ?: return@mapLatest onboardingUpsellReducer.newStateFrom(
                    OnboardingUpsellEvent.LoadingError.NoUserId
                )

            if (!isUpsellEnabled.get()) {
                return@mapLatest onboardingUpsellReducer.newStateFrom(
                    OnboardingUpsellEvent.UnsupportedFlow.NotEnabled
                )
            }

            if (user.hasSubscription()) {
                return@mapLatest onboardingUpsellReducer.newStateFrom(
                    OnboardingUpsellEvent.UnsupportedFlow.PaidUser
                )
            }

            val userId = user.userId
            val productDetails = getOnboardingPlanUpgrades(userId).getOrElse {
                return@mapLatest onboardingUpsellReducer.newStateFrom(
                    OnboardingUpsellEvent.UnsupportedFlow.PlansMismatch
                )
            }

            appEventBroadcaster.emit(AppEvent.SubscriptionOnboardingShown)

            val variant = variantByUser.getOrPut(userId) { getOnboardingUpsellVariant(userId) }
            onboardingUpsellReducer.newStateFrom(
                OnboardingUpsellEvent.DataLoaded(userId, productDetails, variant)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis),
            initialValue = OnboardingUpsellState.Loading
        )

    fun onPlansShown(data: OnboardingUpsellState.Data) = telemetryTracker.recordShown(data)

    fun recordUpgradeAttempt(plan: OnboardingPlanUpgradeUiModel.Paid) = telemetryTracker.recordUpgradeAttempt(plan)

    fun recordUpgradeSuccess(plan: OnboardingPlanUpgradeUiModel.Paid) = telemetryTracker.recordUpgradeSuccess(plan)

    fun recordUpgradeCancelledByUser(plan: OnboardingPlanUpgradeUiModel.Paid) =
        telemetryTracker.recordUpgradeCancelledByUser(plan)

    fun recordUpgradeError(plan: OnboardingPlanUpgradeUiModel.Paid) = telemetryTracker.recordUpgradeError(plan)

    fun onPurchaseSuccess() = appScope.launch {
        val userId = observePrimaryUserId().first() ?: return@launch
        eventLoopRepository.triggerAndWait(userId)
        resetPlanUpgradesCache()
    }
}
