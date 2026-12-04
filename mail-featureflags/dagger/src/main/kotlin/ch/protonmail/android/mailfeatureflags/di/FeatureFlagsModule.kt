/*
 * Copyright (c) 2022 Proton Technologies AG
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

package ch.protonmail.android.mailfeatureflags.di

import ch.protonmail.android.mailfeatureflags.data.local.DefaultFeatureFlagValueProvider
import ch.protonmail.android.mailfeatureflags.data.local.RustFeatureFlagOverrideManager
import ch.protonmail.android.mailfeatureflags.data.local.RustFeatureFlagValueProvider
import ch.protonmail.android.mailfeatureflags.data.local.factory.BooleanFeatureFlagFactory
import ch.protonmail.android.mailfeatureflags.domain.FeatureFlagOverrideManager
import ch.protonmail.android.mailfeatureflags.domain.FeatureFlagValueProvider
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsBgProcessingRelaxedBatteryConstraintEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsBlackFridayUpsellOptedOut
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsBlackFridayWave1Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsBlackFridayWave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsByoeMobileKillswitchOn
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsComposerFormatMenuEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsDebugInspectDbEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsFallPromo2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsFallPromo2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsInjectCssOverrideEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsLastMessageAutoExpandEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsMessageBodyImageCacheEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsMessageWebViewPoolEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsNpsEnabledInApp
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsNpsUserTargeted
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsOnboardingUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsPlusToUnlimitedUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsPushProcessingWithoutWorkerEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsRateOnUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsRegisterDeviceTokenWithWorkerEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsRestrictMessageWebViewHeightEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSdkUpgradesPurchaseEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSdkUpgradesReadEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsShowRatingBoosterEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSpringOffer2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSpringOffer2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSummerCampaign2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSummerCampaign2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsWebViewDarkModeFallbackEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.BgProcessingRelaxedBatteryConstraint
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeConnectionKillswitch
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeExperimentExistingUsers
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeExperimentNewUsers
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeExperimentRollout
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeMobileKillswitch
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeOnboardingKillswitch
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeSidebarKillswitch
import ch.protonmail.android.mailfeatureflags.domain.model.ByoeSpotlightKillswitch
import ch.protonmail.android.mailfeatureflags.domain.model.CategoryView
import ch.protonmail.android.mailfeatureflags.domain.model.ComposerFormatMenu
import ch.protonmail.android.mailfeatureflags.domain.model.ContentSearchEarlyAccess
import ch.protonmail.android.mailfeatureflags.domain.model.ConversationDetailAutoExpandLastMessageEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.ConversationDetailMessageBodyImageCacheEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.ConversationDetailMessageWebViewPoolEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.ConversationDetailWebViewDarkModeFallbackEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.DebugInspectDbEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.FallPromo2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.FallPromo2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.BlackFridayUpsellOptOut
import ch.protonmail.android.mailfeatureflags.domain.model.FeatureFlagDefinition
import ch.protonmail.android.mailfeatureflags.domain.model.InjectDetailCssOverrideEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.MailBlackFriday2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.MailBlackFriday2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.MonthlyToYearlyUpsellExperiment
import ch.protonmail.android.mailfeatureflags.domain.model.MonthlyToYearlyUpsellOptOut
import ch.protonmail.android.mailfeatureflags.domain.model.NpsEnabledInApp
import ch.protonmail.android.mailfeatureflags.domain.model.NpsUserTargeted
import ch.protonmail.android.mailfeatureflags.domain.model.OnboardingUpsellExperiment
import ch.protonmail.android.mailfeatureflags.domain.model.OnboardingUpsellingEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.PlusToUnlimitedUpsellExperiment
import ch.protonmail.android.mailfeatureflags.domain.model.PlusToUnlimitedUpsellOptOut
import ch.protonmail.android.mailfeatureflags.domain.model.PushProcessingWithoutWorker
import ch.protonmail.android.mailfeatureflags.domain.model.RateOnUpsellEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.RegisterDeviceTokenWithWorker
import ch.protonmail.android.mailfeatureflags.domain.model.RestrictMessageWebViewHeight
import ch.protonmail.android.mailfeatureflags.domain.model.SdkUpgradesPurchaseEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.SdkUpgradesReadEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.ShowRatingBoosterEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.SpringOffer2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.SpringOffer2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.SummerCampaign2026Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.SummerCampaign2026Wave2Enabled
import ch.protonmail.android.mailfeatureflags.domain.model.UpsellingEnabled
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@Suppress("TooManyFunctions")
object FeatureFlagsModule {

    @Provides
    @IntoSet
    @Singleton
    fun provideAutoExpandLastMessageConvoDef(): FeatureFlagDefinition = ConversationDetailAutoExpandLastMessageEnabled

    @Provides
    @Singleton
    @IsLastMessageAutoExpandEnabled
    fun provideAutoExpandLastMessageConvoEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(ConversationDetailAutoExpandLastMessageEnabled.key, false)

    @Provides
    @Singleton
    @IsWebViewDarkModeFallbackEnabled
    fun provideWebViewDarkModeFallbackEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(ConversationDetailWebViewDarkModeFallbackEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideWebViewDarkModeFallbackDefinition(): FeatureFlagDefinition =
        ConversationDetailWebViewDarkModeFallbackEnabled

    @Provides
    @Singleton
    @IsMessageWebViewPoolEnabled
    fun provideMessageWebViewPoolEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(ConversationDetailMessageWebViewPoolEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideMessageWebViewPoolDefinition(): FeatureFlagDefinition = ConversationDetailMessageWebViewPoolEnabled

    @Provides
    @Singleton
    @IsMessageBodyImageCacheEnabled
    fun provideMessageBodyImageCacheEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(ConversationDetailMessageBodyImageCacheEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideMessageBodyImageCacheDefinition(): FeatureFlagDefinition = ConversationDetailMessageBodyImageCacheEnabled

    @Provides
    @IntoSet
    @Singleton
    fun provideDetailCssOverrideDefinitions(): FeatureFlagDefinition = InjectDetailCssOverrideEnabled

    @Provides
    @Singleton
    @IsInjectCssOverrideEnabled
    fun provideDetailCssOverrideEnabledOverride(factory: BooleanFeatureFlagFactory) =
        factory.create(InjectDetailCssOverrideEnabled.key, false)

    @Provides
    @Singleton
    @IsUpsellEnabled
    fun provideUpsellEnabled(factory: BooleanFeatureFlagFactory) = factory.create(key = UpsellingEnabled.key, false)

    @Provides
    @Singleton
    @IsOnboardingUpsellEnabled
    fun provideOnboardingUpsellEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = OnboardingUpsellingEnabled.key, false)

    @Provides
    @Singleton
    @IsBlackFridayWave1Enabled
    fun provideBlackFridayWave1Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = MailBlackFriday2026Enabled.key, false)

    @Provides
    @Singleton
    @IsBlackFridayWave2Enabled
    fun provideBlackFridayWave2Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = MailBlackFriday2026Wave2Enabled.key, false)

    @Provides
    @Singleton
    @IsSpringOffer2026Enabled
    fun provideSpringOffer2026Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SpringOffer2026Enabled.key, false)

    @Provides
    @Singleton
    @IsSpringOffer2026Wave2Enabled
    fun provideSpringOffer2026Wave2Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SpringOffer2026Wave2Enabled.key, false)

    @Provides
    @Singleton
    @IsSummerCampaign2026Enabled
    fun provideSummerCampaign2026Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SummerCampaign2026Enabled.key, false)

    @Provides
    @Singleton
    @IsSummerCampaign2026Wave2Enabled
    fun provideSummerCampaign2026Wave2Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SummerCampaign2026Wave2Enabled.key, false)

    @Provides
    @Singleton
    @IsFallPromo2026Enabled
    fun provideFallPromo2026Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = FallPromo2026Enabled.key, false)

    @Provides
    @Singleton
    @IsFallPromo2026Wave2Enabled
    fun provideFallPromo2026Wave2Enabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = FallPromo2026Wave2Enabled.key, false)

    @Provides
    @Singleton
    @IsPlusToUnlimitedUpsellEnabled
    fun providePlusToUnlimitedUpsellEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = PlusToUnlimitedUpsellExperiment.key, false)

    @Provides
    @Singleton
    @IsComposerFormatMenuEnabled
    fun provideComposerFormatMenuEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = ComposerFormatMenu.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideComposerFormatMenuDef(): FeatureFlagDefinition = ComposerFormatMenu

    @Provides
    @IntoSet
    @Singleton
    fun provideDebugInspectDbEnabledDefinition(): FeatureFlagDefinition = DebugInspectDbEnabled

    @Provides
    @Singleton
    @IsDebugInspectDbEnabled
    fun provideIsDebugInspectDbEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = DebugInspectDbEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideDefaultProvider(impl: DefaultFeatureFlagValueProvider): FeatureFlagValueProvider = impl

    @Provides
    @IntoSet
    @Singleton
    fun provideRustProvider(impl: RustFeatureFlagValueProvider): FeatureFlagValueProvider = impl

    @Provides
    @Singleton
    fun provideFeatureFlagOverrideManager(impl: RustFeatureFlagOverrideManager): FeatureFlagOverrideManager = impl

    @Provides
    @IntoSet
    @Singleton
    fun provideUpsellEnabledDefinitions(): FeatureFlagDefinition = UpsellingEnabled

    @Provides
    @IntoSet
    @Singleton
    fun provideObdnUpsellEnabledDefinition(): FeatureFlagDefinition = OnboardingUpsellingEnabled

    @Provides
    @IntoSet
    @Singleton
    fun provideOnboardingUpsellExperimentDef(): FeatureFlagDefinition = OnboardingUpsellExperiment

    @Provides
    @IntoSet
    @Singleton
    fun provideRestrictMessageWebViewHeightDef(): FeatureFlagDefinition = RestrictMessageWebViewHeight

    @Provides
    @Singleton
    @IsRestrictMessageWebViewHeightEnabled
    fun provideRestrictMessageWebViewHeight(factory: BooleanFeatureFlagFactory) =
        factory.create(key = RestrictMessageWebViewHeight.key, false)

    @Provides
    @Singleton
    @IsShowRatingBoosterEnabled
    fun provideIsShowRatingBoosterEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = ShowRatingBoosterEnabled.key, false)

    @Provides
    @Singleton
    @IsNpsUserTargeted
    fun provideIsNpsUserTargeted(factory: BooleanFeatureFlagFactory) = factory.create(key = NpsUserTargeted.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideNpsUserTargetedDef(): FeatureFlagDefinition = NpsUserTargeted

    @Provides
    @Singleton
    @IsNpsEnabledInApp
    fun provideIsNpsEnabledInApp(factory: BooleanFeatureFlagFactory) = factory.create(key = NpsEnabledInApp.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideNpsEnabledInAppDef(): FeatureFlagDefinition = NpsEnabledInApp

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeExperimentNewUsersDef(): FeatureFlagDefinition = ByoeExperimentNewUsers

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeExperimentExistingUsersDef(): FeatureFlagDefinition = ByoeExperimentExistingUsers

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeExperimentRolloutDef(): FeatureFlagDefinition = ByoeExperimentRollout

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeEnabledDef(): FeatureFlagDefinition = ByoeEnabled

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeMobileKillswitchDef(): FeatureFlagDefinition = ByoeMobileKillswitch

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeConnectionKillswitchDef(): FeatureFlagDefinition = ByoeConnectionKillswitch

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeOnboardingKillswitchDef(): FeatureFlagDefinition = ByoeOnboardingKillswitch

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeSpotlightKillswitchDef(): FeatureFlagDefinition = ByoeSpotlightKillswitch

    @Provides
    @IntoSet
    @Singleton
    fun provideByoeSidebarKillswitchDef(): FeatureFlagDefinition = ByoeSidebarKillswitch

    @Provides
    @Singleton
    @IsBlackFridayUpsellOptedOut
    fun provideIsBlackFridayUpsellOptedOut(factory: BooleanFeatureFlagFactory) =
        factory.create(key = BlackFridayUpsellOptOut.key, false)

    @Provides
    @Singleton
    @IsByoeMobileKillswitchOn
    fun provideIsByoeMobileKillswitchOn(factory: BooleanFeatureFlagFactory) =
        factory.create(key = ByoeMobileKillswitch.key, false)

    @Provides
    @Singleton
    @IsRateOnUpsellEnabled
    fun provideIsRateOnUpsellEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = RateOnUpsellEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideRateOnUpsellEnabledDef(): FeatureFlagDefinition = RateOnUpsellEnabled

    @Provides
    @IntoSet
    @Singleton
    fun provideCategoryViewEnabledDef(): FeatureFlagDefinition = CategoryView

    @Provides
    @Singleton
    @IsPushProcessingWithoutWorkerEnabled
    fun providePushProcessingWithoutWorker(factory: BooleanFeatureFlagFactory) =
        factory.create(PushProcessingWithoutWorker.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun providePushProcessingWithoutWorkerDef(): FeatureFlagDefinition = PushProcessingWithoutWorker

    @Provides
    @Singleton
    @IsRegisterDeviceTokenWithWorkerEnabled
    fun provideRegisterDeviceTokenWithWorker(factory: BooleanFeatureFlagFactory) =
        factory.create(RegisterDeviceTokenWithWorker.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideRegisterDeviceTokenWithWorkerDef(): FeatureFlagDefinition = RegisterDeviceTokenWithWorker

    @Provides
    @Singleton
    @IsBgProcessingRelaxedBatteryConstraintEnabled
    fun provideBgProcessingNewConstraintEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(BgProcessingRelaxedBatteryConstraint.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideBgProcessingNewConstraintDef(): FeatureFlagDefinition = BgProcessingRelaxedBatteryConstraint

    @Provides
    @Singleton
    @IsSdkUpgradesReadEnabled
    fun provideSdkUpgradesReadEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SdkUpgradesReadEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideContentSearchEarlyAccessDef(): FeatureFlagDefinition = ContentSearchEarlyAccess

    @Provides
    @IntoSet
    @Singleton
    fun provideSdkUpgradesReadEnabledDef(): FeatureFlagDefinition = SdkUpgradesReadEnabled

    @Provides
    @Singleton
    @IsSdkUpgradesPurchaseEnabled
    fun provideSdkUpgradesPurchaseEnabled(factory: BooleanFeatureFlagFactory) =
        factory.create(key = SdkUpgradesPurchaseEnabled.key, false)

    @Provides
    @IntoSet
    @Singleton
    fun provideSdkUpgradesPurchaseEnabledDef(): FeatureFlagDefinition = SdkUpgradesPurchaseEnabled

    @Provides
    @IntoSet
    @Singleton
    fun providePlusToUnlimitedExperimentDef(): FeatureFlagDefinition = PlusToUnlimitedUpsellExperiment

    @Provides
    @IntoSet
    @Singleton
    fun providePlusToUnlimitedOptOutDef(): FeatureFlagDefinition = PlusToUnlimitedUpsellOptOut

    @Provides
    @IntoSet
    @Singleton
    fun provideMonthlyToYearlyExperimentDef(): FeatureFlagDefinition = MonthlyToYearlyUpsellExperiment

    @Provides
    @IntoSet
    @Singleton
    fun provideMonthlyToYearlyOptOutDef(): FeatureFlagDefinition = MonthlyToYearlyUpsellOptOut

    @Provides
    @IntoSet
    @Singleton
    fun provideBlackFridayOptOutDef(): FeatureFlagDefinition = BlackFridayUpsellOptOut
}
