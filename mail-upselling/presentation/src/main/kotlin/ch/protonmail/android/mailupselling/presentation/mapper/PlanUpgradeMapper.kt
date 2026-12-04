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

package ch.protonmail.android.mailupselling.presentation.mapper

import ch.protonmail.android.mailupselling.domain.model.BlackFridayPhase
import ch.protonmail.android.mailupselling.domain.model.BlackFridaySupported
import ch.protonmail.android.mailupselling.domain.model.FallPromoPhase
import ch.protonmail.android.mailupselling.domain.model.FallPromoSupported
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeIds
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeSupportedTags
import ch.protonmail.android.mailupselling.domain.model.SpringPromoPhase
import ch.protonmail.android.mailupselling.domain.model.SpringPromoSupported
import ch.protonmail.android.mailupselling.domain.model.SummerCampaignPhase
import ch.protonmail.android.mailupselling.domain.model.SummerCampaignSupported
import ch.protonmail.android.mailupselling.domain.model.UpsellingEntryPoint
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentBlackFridayPhase
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentFallPromoPhase
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentSpringPromoPhase
import ch.protonmail.android.mailupselling.domain.usecase.GetCurrentSummerCampaignPhase
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceListUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import me.proton.android.core.payment.domain.model.ProductOfferDetail
import javax.inject.Inject

internal class PlanUpgradeMapper @Inject constructor(
    private val getCurrentBlackFridayPhase: GetCurrentBlackFridayPhase,
    private val getCurrentSpringPromoPhase: GetCurrentSpringPromoPhase,
    private val getCurrentSummerCampaignPhase: GetCurrentSummerCampaignPhase,
    private val getCurrentFallPromoPhase: GetCurrentFallPromoPhase
) {

    suspend fun resolveVariant(
        monthlyInstance: ProductOfferDetail?,
        yearlyInstance: ProductOfferDetail?,
        entryPoint: UpsellingEntryPoint
    ): PlanUpgradeVariant {
        val instances = listOfNotNull(monthlyInstance, yearlyInstance)
        val currentSpringPromoPhase = getCurrentSpringPromoPhase()
        val currentBlackFridayPhase = getCurrentBlackFridayPhase()
        val currentSummerCampaignPhase = getCurrentSummerCampaignPhase()
        val currentFallPromoPhase = getCurrentFallPromoPhase()

        return when {
            // A plan can be tagged as BF + Intro OR Sp26 + intro OR summer26 + intro OR fall26 + intro,
            // so the extra checks on the entryPoint/phases are required.
            entryPoint is BlackFridaySupported &&
                currentBlackFridayPhase is BlackFridayPhase.Active &&
                instances.containsTag(PlanUpgradeSupportedTags.BlackFriday) ->

                when (currentBlackFridayPhase) {
                    BlackFridayPhase.Active.Wave2 -> PlanUpgradeVariant.BlackFriday.Wave2
                    BlackFridayPhase.Active.Wave1 -> PlanUpgradeVariant.BlackFriday.Wave1
                }

            entryPoint == UpsellingEntryPoint.Feature.PlusUnlimited &&
                instances.containsTag(PlanUpgradeSupportedTags.BlackFriday) -> PlanUpgradeVariant.BlackFriday.Wave1

            entryPoint is FallPromoSupported &&
                currentFallPromoPhase is FallPromoPhase.Active &&
                instances.containsTag(PlanUpgradeSupportedTags.FallPromo) ->
                when (currentFallPromoPhase) {
                    FallPromoPhase.Active.Wave2 -> PlanUpgradeVariant.FallPromo.Wave2
                    FallPromoPhase.Active.Wave1 -> PlanUpgradeVariant.FallPromo.Wave1
                }

            entryPoint is SummerCampaignSupported &&
                currentSummerCampaignPhase is SummerCampaignPhase.Active &&
                instances.containsTag(PlanUpgradeSupportedTags.SummerCampaign) ->
                when (currentSummerCampaignPhase) {
                    SummerCampaignPhase.Active.Wave2 -> PlanUpgradeVariant.SummerCampaign.Wave2
                    SummerCampaignPhase.Active.Wave1 -> PlanUpgradeVariant.SummerCampaign.Wave1
                }

            entryPoint is SpringPromoSupported &&
                currentSpringPromoPhase is SpringPromoPhase.Active &&
                instances.containsTag(PlanUpgradeSupportedTags.SpringOffer) ->
                when (currentSpringPromoPhase) {
                    SpringPromoPhase.Active.Wave2 -> PlanUpgradeVariant.SpringPromo.Wave2
                    SpringPromoPhase.Active.Wave1 -> PlanUpgradeVariant.SpringPromo.Wave1
                }

            instances.containsTag(PlanUpgradeSupportedTags.IntroductoryPrice) -> PlanUpgradeVariant.IntroductoryPrice
            entryPoint.supportsHeaderVariants() -> PlanUpgradeVariant.SocialProof
            instances.areUnlimitedPlans() -> PlanUpgradeVariant.Normal.Unlimited
            else -> PlanUpgradeVariant.Normal.MailPlus
        }
    }

    fun resolveListUiModel(
        shorterCycleUiModel: PlanUpgradeInstanceUiModel,
        longerCycleUiModel: PlanUpgradeInstanceUiModel,
        variant: PlanUpgradeVariant,
        entryPoint: UpsellingEntryPoint.Feature
    ): PlanUpgradeInstanceListUiModel.Data {
        return when {
            entryPoint == UpsellingEntryPoint.Feature.PlusUnlimited &&
                variant !is PlanUpgradeVariant.BlackFriday &&
                shorterCycleUiModel is PlanUpgradeInstanceUiModel.Standard &&
                longerCycleUiModel is PlanUpgradeInstanceUiModel.Standard -> {
                PlanUpgradeInstanceListUiModel.Data.PlusToUnlimited(
                    shorterCycleUiModel,
                    longerCycleUiModel
                )
            }

            variant == PlanUpgradeVariant.SocialProof -> {
                PlanUpgradeInstanceListUiModel.Data.SocialProof(shorterCycleUiModel, longerCycleUiModel)
            }

            variant is PlanUpgradeVariant.BlackFriday -> {
                PlanUpgradeInstanceListUiModel.Data.BlackFriday(variant, shorterCycleUiModel, longerCycleUiModel)
            }

            variant is PlanUpgradeVariant.SpringPromo -> {
                PlanUpgradeInstanceListUiModel.Data.SpringPromo(variant, shorterCycleUiModel, longerCycleUiModel)
            }

            variant is PlanUpgradeVariant.SummerCampaign -> {
                PlanUpgradeInstanceListUiModel.Data.SummerCampaign(variant, shorterCycleUiModel, longerCycleUiModel)
            }

            variant is PlanUpgradeVariant.FallPromo -> {
                PlanUpgradeInstanceListUiModel.Data.FallPromo(variant, shorterCycleUiModel, longerCycleUiModel)
            }

            shorterCycleUiModel is PlanUpgradeInstanceUiModel.Promotional ||
                longerCycleUiModel is PlanUpgradeInstanceUiModel.Promotional -> {
                PlanUpgradeInstanceListUiModel.Data.IntroPrice(shorterCycleUiModel, longerCycleUiModel)
            }

            variant is PlanUpgradeVariant.Normal.Unlimited -> {
                PlanUpgradeInstanceListUiModel.Data.StandardUnlimited(
                    shorterCycleUiModel as PlanUpgradeInstanceUiModel.Standard,
                    longerCycleUiModel as PlanUpgradeInstanceUiModel.Standard
                )
            }

            else -> PlanUpgradeInstanceListUiModel.Data.StandardMailPlus(
                shorterCycleUiModel as PlanUpgradeInstanceUiModel.Standard,
                longerCycleUiModel as PlanUpgradeInstanceUiModel.Standard
            )
        }
    }


    private fun List<ProductOfferDetail>.containsTag(tag: PlanUpgradeSupportedTags) =
        any { it.offer.tags.value.contains(tag.value) }

    private fun List<ProductOfferDetail>.areUnlimitedPlans() =
        any { it.metadata.planName == PlanUpgradeIds.UnlimitedPlanId }

    private fun UpsellingEntryPoint.supportsHeaderVariants() = when (this) {
        UpsellingEntryPoint.Feature.PostOnboarding,
        UpsellingEntryPoint.Feature.PlusUnlimited,
        UpsellingEntryPoint.Feature.Sidebar,
        UpsellingEntryPoint.Feature.Navbar -> false // Keep social proof off for the time being

        UpsellingEntryPoint.Feature.AutoDelete,
        UpsellingEntryPoint.Feature.ContactGroups,
        UpsellingEntryPoint.Feature.Folders,
        UpsellingEntryPoint.Feature.Labels,
        UpsellingEntryPoint.Feature.MobileSignature,
        UpsellingEntryPoint.Feature.ScheduleSend,
        UpsellingEntryPoint.Feature.Snooze,
        UpsellingEntryPoint.Feature.ByoeStorage,
        UpsellingEntryPoint.Feature.ByoeConnectionLimit -> false
    }
}

sealed interface PlanUpgradeMappingError {
    data object InvalidBlackFridayState : PlanUpgradeMappingError
}
