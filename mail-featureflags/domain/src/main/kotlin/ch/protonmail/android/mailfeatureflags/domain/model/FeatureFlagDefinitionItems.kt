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

package ch.protonmail.android.mailfeatureflags.domain.model

data object DebugInspectDbEnabled : FeatureFlagDefinition(
    key = "debug_observe_db_enabled",
    name = "Attach to DB for debug inspection",
    category = FeatureFlagCategory.Global,
    description = "(Only on debuggable builds) Enables attaching AS DB inspector (read only) to rust DB",
    defaultValue = false
)

data object UpsellingEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7Upselling",
    name = "Enable Feature Upsell",
    category = FeatureFlagCategory.Upselling,
    description = "Makes the upsell flow available for all supported entry points",
    defaultValue = false
)

data object OnboardingUpsellingEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7OnboardingUpselling",
    name = "Enable Onboarding Upsell",
    category = FeatureFlagCategory.Upselling,
    description = "Makes the upsell flow available during the onboarding",
    defaultValue = true
)

data object OnboardingUpsellExperiment : FeatureFlagDefinition(
    key = "MailMobileOnboardingUpsellExperiment",
    name = "Onboarding upsell A/B/C/D test",
    category = FeatureFlagCategory.Upselling,
    description = "MailMobileOnboardingUpsellExperiment: picks the onboarding upsell screen. " +
        "Control = A, SingleOffer = B, FreeVisible = C, FreeVisibleIntro = D.",
    defaultValue = false,
    variants = listOf("Control", "SingleOffer", "FreeVisible", "FreeVisibleIntro")
)

data object MailBlackFriday2026Enabled : FeatureFlagDefinition(
    key = "MailMobileBlackFriday2026Wave1",
    name = "Enable BF 26 (Wave 1)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables BF 26 wave 1.",
    defaultValue = false
)

data object MailBlackFriday2026Wave2Enabled : FeatureFlagDefinition(
    key = "MailMobileBlackFriday2026Wave2",
    name = "Enable BF 26 (Wave 2)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables BF 26 wave 2.",
    defaultValue = false
)

data object SpringOffer2026Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7SpringOffer2026",
    name = "Enable Spring Offer 26 (Wave 1)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Spring 26 wave 1.",
    defaultValue = false
)

data object SpringOffer2026Wave2Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7SpringOffer2026Wave2",
    name = "Enable Spring Offer 26 (Wave 2)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Spring 26 wave 2.",
    defaultValue = false
)

data object SummerCampaign2026Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7SummerCampaign2026",
    name = "Enable Summer Campaign 26 (Wave 1)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Summer Campaign 26 wave 1.",
    defaultValue = false
)

data object SummerCampaign2026Wave2Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7SummerCampaign2026Wave2",
    name = "Enable Summer Campaign 26 (Wave 2)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Summer Campaign 26 wave 2.",
    defaultValue = false
)

data object FallPromo2026Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7BackToSchool2026",
    name = "Enable Fall Promo 26 (Wave 1)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Fall Promo 26 wave 1.",
    defaultValue = false
)

data object FallPromo2026Wave2Enabled : FeatureFlagDefinition(
    key = "MailAndroidV7BackToSchool2026Wave2",
    name = "Enable Fall Promo 26 (Wave 2)",
    category = FeatureFlagCategory.Upselling,
    description = "Enables Fall Promo 26 wave 2.",
    defaultValue = false
)

data object ComposerFormatMenu : FeatureFlagDefinition(
    key = "MailAndroidV7ComposerFormatMenu",
    name = "Composer format menu",
    category = FeatureFlagCategory.Composer,
    description = "Show format actions (e.g. clear formatting) in the text selection toolbar in Composer",
    defaultValue = false
)

data object ConversationDetailAutoExpandLastMessageEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7LastMessageAutoExpand",
    name = "Auto expand last message in convo details",
    category = FeatureFlagCategory.Details,
    description = "Automatically expands the last non-draft message in the conversation details",
    defaultValue = false
)

data object ConversationDetailWebViewDarkModeFallbackEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7WebViewDarkModeFallback",
    name = "Apply WebView dark mode fallback for unsupported devices",
    category = FeatureFlagCategory.Details,
    description = "Disables CSS media-query-based dark mode rendering if it is not supported (WebView < v100)",
    defaultValue = false
)

data object InjectDetailCssOverrideEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7CssHeightOverride",
    name = "Inject CSS override in HTML messages",
    category = FeatureFlagCategory.Details,
    description = "Fix 0-height webview measurements by injecting additional CSS",
    defaultValue = false
)

data object RestrictMessageWebViewHeight : FeatureFlagDefinition(
    key = "MailAndroidV7RestrictMessageWebViewHeight",
    name = "Restrict message WebView height",
    category = FeatureFlagCategory.Details,
    description = "Restrict the height of the message web view in order to avoid crashes.",
    defaultValue = false
)

data object ConversationDetailMessageWebViewPoolEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7MessageWebViewPool",
    name = "Conversation WebView pooling",
    category = FeatureFlagCategory.Details,
    description = "Reuse message WebViews when scrolling back in a conversation to reduce reloads and blank content.",
    defaultValue = false
)

data object ConversationDetailMessageBodyImageCacheEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7MessageBodyImageCache",
    name = "Conversation image cache",
    category = FeatureFlagCategory.Details,
    description = "Keep loaded message body images in memory while a conversation is open, so reloads skip the proxy.",
    defaultValue = false
)

data object ShowRatingBoosterEnabled : FeatureFlagDefinition(
    key = "RatingAndroidMail",
    name = "Show rating booster",
    category = FeatureFlagCategory.Rating,
    description = "Show the rating app store dialog",
    defaultValue = false
)

data object NpsUserTargeted : FeatureFlagDefinition(
    key = "NPSFeedbackAndroidMail",
    name = "NPS survey: user targeted (backend)",
    category = FeatureFlagCategory.Rating,
    description = "Set by the backend for users it wants to survey, and turned off once they answer.",
    defaultValue = false
)

data object NpsEnabledInApp : FeatureFlagDefinition(
    key = "MailAndroidV7NpsSurvey",
    name = "NPS survey: enabled in this app (client)",
    category = FeatureFlagCategory.Rating,
    description = "Turns the survey on for this app version. Users still need the backend flag.",
    defaultValue = false
)

data object ByoeEnabled : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmail",
    name = "BYOE master switch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmail: Master switch for BYOE, shared with web. " +
        "When off, BYOE is hidden on mobile and web.",
    defaultValue = false
)

// The variant payloads the SDK matches on for the BYOE experiments.
private val ByoeExperimentVariants = listOf("ControlGroup", "Treatment1", "Treatment2")

data object ByoeExperimentNewUsers : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileExperimentNewUsers",
    name = "BYOE experiment for new users",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileExperimentNewUsers: BYOE Exp 2, read at the onboarding. " +
        "Only Treatment1 and Treatment2 users see the BYOE page.",
    defaultValue = false,
    variants = ByoeExperimentVariants
)

data object ByoeExperimentExistingUsers : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileExperimentExistingUsers",
    name = "BYOE experiment for existing users",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileExperimentExistingUsers: BYOE Exp 1, for users past the " +
        "onboarding. Only Treatment1 and Treatment2 users see the spotlight.",
    defaultValue = false,
    variants = ByoeExperimentVariants
)

data object ByoeExperimentRollout : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileExperimentRollout",
    name = "BYOE rollout for existing users",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileExperimentRollout: Gives BYOE settings to the existing users " +
        "outside Exp 1, without a guidance screen.",
    defaultValue = false
)

data object ByoeMobileKillswitch : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileKillswitch",
    name = "BYOE mobile killswitch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileKillswitch: When on, hides all BYOE on mobile. Web is not affected.",
    defaultValue = false
)

data object ByoeConnectionKillswitch : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileSettingsConnectionKillswitch",
    name = "BYOE settings connection killswitch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileSettingsConnectionKillswitch: When on, Settings only list " +
        "the connected accounts and the guidance screens are hidden.",
    defaultValue = false
)

data object ByoeOnboardingKillswitch : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileOnboardingKillswitch",
    name = "BYOE onboarding killswitch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileOnboardingKillswitch: When on, hides the BYOE page in the onboarding.",
    defaultValue = false
)

data object ByoeSpotlightKillswitch : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileSpotlightKillswitch",
    name = "BYOE spotlight killswitch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileSpotlightKillswitch: When on, hides the BYOE spotlight.",
    defaultValue = false
)

data object ByoeSidebarKillswitch : FeatureFlagDefinition(
    key = "InboxBringYourOwnEmailMobileSidebarKillswitch",
    name = "BYOE sidebar killswitch",
    category = FeatureFlagCategory.Byoe,
    description = "InboxBringYourOwnEmailMobileSidebarKillswitch: When on, hides the BYOE banner in the sidebar.",
    defaultValue = false
)

data object RateOnUpsellEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7RateOnUpsell",
    name = "Rate on upsell",
    category = FeatureFlagCategory.Rating,
    description = "Show the rating dialog after a successful upsell",
    defaultValue = false
)

data object CategoryView : FeatureFlagDefinition(
    key = "CategoryView",
    name = "Enable category view",
    category = FeatureFlagCategory.Mailbox,
    description = "Enables category view",
    defaultValue = false
)

data object PushProcessingWithoutWorker : FeatureFlagDefinition(
    key = "MailAndroidV7PushProcessing",
    name = "Enable push processing without worker",
    category = FeatureFlagCategory.Notifications,
    description = "Do not schedule a worker to process notifications, but process them directly when received.",
    defaultValue = false
)

data object RegisterDeviceTokenWithWorker : FeatureFlagDefinition(
    key = "MailAndroidV7RegisterDeviceTokenWorker",
    name = "Register device token with worker",
    category = FeatureFlagCategory.Notifications,
    description = "Register the FCM device token from a worker so it can complete while the app is backgrounded.",
    defaultValue = false
)

data object BgProcessingRelaxedBatteryConstraint : FeatureFlagDefinition(
    key = "MailAndroidV7BgProcessingRelaxedConstraints",
    name = "Relax battery-not-low constraint for background processing",
    category = FeatureFlagCategory.Global,
    description = "When enabled, the periodic background execution worker does not require the battery to be not low.",
    defaultValue = false
)

data object UpsellPlanExperiment : FeatureFlagDefinition(
    key = "MailAndroidV7UpsellPlanExperiment",
    name = "Upsell plan experiment",
    category = FeatureFlagCategory.Upselling,
    description = "Determines MailPlus vs Unlimited upsell via the Unleash variant payload.",
    defaultValue = false
)

data object ContentSearchEarlyAccess : FeatureFlagDefinition(
    key = "ContentSearchEarlyAccess",
    name = "Content Search early access",
    category = FeatureFlagCategory.Settings,
    description = "Grants content search access. Only Rust reads it, the app asks Rust instead.",
    defaultValue = false
)

data object SdkUpgradesReadEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7SdkPaymentUpgradesRead",
    name = "Use Payments SDK for upgrades read",
    category = FeatureFlagCategory.Upselling,
    description = "When ON, fetches upgrade products through the Payments SDK instead of the legacy path.",
    defaultValue = false
)

data object SdkUpgradesPurchaseEnabled : FeatureFlagDefinition(
    key = "MailAndroidV7SdkPaymentUpgradesPurchase",
    name = "Use Payments SDK for upgrades purchase",
    category = FeatureFlagCategory.Upselling,
    description = "When ON, purchases upgrades through the Payments SDK instead of the legacy path.",
    defaultValue = false
)

data object PlusToUnlimitedUpsellExperiment : FeatureFlagDefinition(
    key = "MailAndroidV7PlusToUnlimitedUpsell",
    name = "Plus to Unlimited upsell experiment",
    category = FeatureFlagCategory.Upselling,
    description = "Turns the Plus to Unlimited upsell on or off. When off, no entry points are shown.",
    defaultValue = false
)

data object PlusToUnlimitedUpsellOptOut : FeatureFlagDefinition(
    key = "MailPlusToUnlimitedUpsellOptOut",
    name = "Plus to Unlimited upsell opt-out",
    category = FeatureFlagCategory.Upselling,
    description = "Set when a user hides the Plus to Unlimited upsell. It stays hidden on all their devices.",
    defaultValue = false
)

data object MonthlyToYearlyUpsellExperiment : FeatureFlagDefinition(
    key = "MailMobileMonthlyToYearlyUpsell",
    name = "Monthly to yearly upsell experiment",
    category = FeatureFlagCategory.Upselling,
    description = "Turns the monthly to yearly billing upsell on or off. When off, no entry points are shown.",
    defaultValue = false
)

data object MonthlyToYearlyUpsellOptOut : FeatureFlagDefinition(
    key = "MailMonthlyToYearlyUpsellOptOut",
    name = "Monthly to yearly upsell opt-out",
    category = FeatureFlagCategory.Upselling,
    description = "Set when a user hides the monthly to yearly upsell. It stays hidden on all their devices.",
    defaultValue = false
)

data object BlackFridayUpsellOptOut : FeatureFlagDefinition(
    key = "MailBlackFridayUpsellOptOut",
    name = "Black Friday upsell opt-out",
    category = FeatureFlagCategory.Upselling,
    description = "Set when a user hides the Black Friday upsell. It stays hidden on all their devices.",
    defaultValue = false
)
