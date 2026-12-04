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

package ch.protonmail.android.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ch.protonmail.android.MainActivity
import ch.protonmail.android.R
import ch.protonmail.android.design.compose.component.ProtonModalBottomSheetDefaults
import ch.protonmail.android.design.compose.component.ProtonModalBottomSheetLayout
import ch.protonmail.android.design.compose.component.ProtonSnackbarHostState
import ch.protonmail.android.design.compose.component.ProtonSnackbarType
import ch.protonmail.android.design.compose.theme.ProtonDimens
import ch.protonmail.android.design.compose.theme.ProtonTheme
import ch.protonmail.android.feature.contentsearch.HomeContentSearchBottomSheetViewAction
import ch.protonmail.android.feature.contentsearch.HomeContentSearchBottomSheetViewModel
import ch.protonmail.android.feature.spotlight.HomeAnnouncementAction
import ch.protonmail.android.feature.spotlight.HomeAnnouncementViewModel
import ch.protonmail.android.mailbyoe.domain.model.ByoeSurface
import ch.protonmail.android.mailbyoe.presentation.R as ByoeR
import ch.protonmail.android.mailcommon.presentation.ConsumableLaunchedEffect
import ch.protonmail.android.mailspotlight.domain.model.Announcement
import ch.protonmail.android.mailcommon.presentation.Effect
import ch.protonmail.android.mailcommon.presentation.SnackbarError
import ch.protonmail.android.mailcommon.presentation.SnackbarNormal
import ch.protonmail.android.mailcommon.presentation.SnackbarType
import ch.protonmail.android.mailcommon.presentation.SnackbarUndo
import ch.protonmail.android.mailcommon.presentation.compose.UndoableOperationSnackbar
import ch.protonmail.android.mailcommon.presentation.extension.navigateBack
import ch.protonmail.android.mailcommon.presentation.model.ActionResult
import ch.protonmail.android.mailcomposer.domain.model.MessageSendingStatus
import ch.protonmail.android.mailcomposer.domain.model.SendErrorReason
import ch.protonmail.android.mailcomposer.presentation.mapper.SendErrorReasonMapper
import ch.protonmail.android.mailcontentsearch.domain.model.ContentSearchChangeSource
import ch.protonmail.android.mailcontentsearch.presentation.bottomsheet.ContentSearchBottomSheet
import ch.protonmail.android.maildetail.presentation.model.RawMessageDataType
import ch.protonmail.android.maildetail.presentation.ui.ConversationDetail
import ch.protonmail.android.mailmessage.domain.model.DraftAction
import ch.protonmail.android.mailmessage.domain.model.MessageId
import ch.protonmail.android.mailnotifications.presentation.model.NotificationsPermissionStateType
import ch.protonmail.android.mailnotifications.presentation.viewmodel.NotificationsPermissionViewModel
import ch.protonmail.android.mailnotifications.ui.NotificationsPermissionBottomSheet
import ch.protonmail.android.mailnps.presentation.R as NpsR
import ch.protonmail.android.mailnps.presentation.model.NpsOperation.NpsAction
import ch.protonmail.android.mailnps.presentation.ui.NpsBottomSheet
import ch.protonmail.android.mailnps.presentation.ui.NpsBottomSheetContent
import ch.protonmail.android.mailnps.presentation.viewmodel.NpsViewModel
import ch.protonmail.android.mailonboarding.presentation.viewmodel.OnboardingStepAction
import ch.protonmail.android.mailonboarding.presentation.viewmodel.OnboardingStepViewModel
import ch.protonmail.android.mailsession.data.mapper.toUserId
import ch.protonmail.android.mailsettings.domain.model.ToolbarType
import ch.protonmail.android.mailsidebar.presentation.Sidebar
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailupselling.domain.model.UpsellingEntryPoint
import ch.protonmail.android.mailupselling.domain.model.UpsellingTrigger
import ch.protonmail.android.mailupselling.presentation.model.UpsellingVisibility
import ch.protonmail.android.mailupselling.presentation.ui.onboarding.OnboardingUpsellScreen
import ch.protonmail.android.mailupselling.presentation.ui.screen.UpsellingScreen
import ch.protonmail.android.mailupselling.presentation.viewmodel.BlackFridayModalUpsellViewModel
import ch.protonmail.android.mailupselling.presentation.viewmodel.FallPromoModalUpsellViewModel
import ch.protonmail.android.mailupselling.presentation.viewmodel.SpringPromoModalUpsellViewModel
import ch.protonmail.android.mailupselling.presentation.viewmodel.SummerCampaignModalUpsellViewModel
import ch.protonmail.android.navigation.deeplinks.DeepLinkNavigationEffect
import ch.protonmail.android.navigation.model.Destination.Dialog
import ch.protonmail.android.navigation.model.Destination.Screen
import ch.protonmail.android.navigation.model.HomeState
import ch.protonmail.android.navigation.onboarding.Onboarding
import ch.protonmail.android.navigation.route.addAppIconSettings
import ch.protonmail.android.navigation.route.addAppSettings
import ch.protonmail.android.navigation.route.addAutoLockIntervalSettings
import ch.protonmail.android.navigation.route.addAutoLockPinScreen
import ch.protonmail.android.navigation.route.addAutoLockSettings
import ch.protonmail.android.navigation.route.addBugReporting
import ch.protonmail.android.navigation.route.addByoeSpotlight
import ch.protonmail.android.navigation.route.addCombinedContactsSetting
import ch.protonmail.android.navigation.route.addComposer
import ch.protonmail.android.navigation.route.addContactDetails
import ch.protonmail.android.navigation.route.addContactGroupDetails
import ch.protonmail.android.navigation.route.addContactSearch
import ch.protonmail.android.navigation.route.addContacts
import ch.protonmail.android.navigation.route.addContentSearchScreen
import ch.protonmail.android.navigation.route.addContentSearchSetUp
import ch.protonmail.android.navigation.route.addContentSearchSettings
import ch.protonmail.android.navigation.route.addConversationDetail
import ch.protonmail.android.navigation.route.addCustomizeToolbarSettings
import ch.protonmail.android.navigation.route.addEditSwipeActionsSettings
import ch.protonmail.android.navigation.route.addEmailSignatureSettings
import ch.protonmail.android.navigation.route.addEntireMessageBody
import ch.protonmail.android.navigation.route.addExportLogsSettings
import ch.protonmail.android.navigation.route.addFeatureFlagsOverrides
import ch.protonmail.android.navigation.route.addFeatureSpotlight
import ch.protonmail.android.navigation.route.addGmailConnection
import ch.protonmail.android.navigation.route.addGmailIntro
import ch.protonmail.android.navigation.route.addLanguageSettings
import ch.protonmail.android.navigation.route.addMailbox
import ch.protonmail.android.navigation.route.addMobileSignatureSettings
import ch.protonmail.android.navigation.route.addMonthlyToYearlyUpsellSheet
import ch.protonmail.android.navigation.route.addNotificationsSettings
import ch.protonmail.android.navigation.route.addPinDialog
import ch.protonmail.android.navigation.route.addPrivacySettings
import ch.protonmail.android.navigation.route.addRawMessageData
import ch.protonmail.android.navigation.route.addRemoveAccountDialog
import ch.protonmail.android.navigation.route.addSetMessagePassword
import ch.protonmail.android.navigation.route.addSettings
import ch.protonmail.android.navigation.route.addSignOutAccountDialog
import ch.protonmail.android.navigation.route.addSignatureMenuSettings
import ch.protonmail.android.navigation.route.addSwipeActionsSettings
import ch.protonmail.android.navigation.route.addThemeSettings
import ch.protonmail.android.navigation.route.addUpsellingRoutes
import ch.protonmail.android.navigation.route.addWebAccountSettings
import ch.protonmail.android.navigation.route.addWebEmailCategoriesSettings
import ch.protonmail.android.navigation.route.addWebEmailSettings
import ch.protonmail.android.navigation.route.addWebFolderAndLabelSettings
import ch.protonmail.android.navigation.route.addWebPrivacyAndSecuritySettings
import ch.protonmail.android.navigation.route.addWebSpamFilterSettings
import ch.protonmail.android.navigation.transitions.RouteTransitions
import ch.protonmail.android.uicomponents.snackbar.DismissableSnackbarHost
import io.sentry.compose.withSentryObservableEffect
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.proton.android.core.accountmanager.presentation.manager.addAccountsManager
import me.proton.android.core.accountmanager.presentation.switcher.v1.AccountSwitchEvent
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Suppress("ComplexMethod")
fun Home(
    activityActions: MainActivity.Actions,
    launcherActions: Launcher.Actions,
    viewModel: HomeViewModel = hiltViewModel(),
    onboardingStepViewModel: OnboardingStepViewModel = hiltViewModel(),
    notificationsPermissionViewModel: NotificationsPermissionViewModel = hiltViewModel(),
    blackFridayModalUpsellViewModel: BlackFridayModalUpsellViewModel = hiltViewModel(),
    springPromoModalUpsellViewModel: SpringPromoModalUpsellViewModel = hiltViewModel(),
    summerCampaignModalUpsellViewModel: SummerCampaignModalUpsellViewModel = hiltViewModel(),
    fallPromoModalUpsellViewModel: FallPromoModalUpsellViewModel = hiltViewModel(),
    announcementViewModel: HomeAnnouncementViewModel = hiltViewModel(),
    contentSearchBottomSheetViewModel: HomeContentSearchBottomSheetViewModel = hiltViewModel(),
    npsViewModel: NpsViewModel = hiltViewModel()
) {
    val navController = rememberNavController().withSentryObservableEffect()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestinationRoute = navBackStackEntry?.destination?.route

    val snackbarHost = remember { ProtonSnackbarHostState(defaultType = ProtonSnackbarType.NORM) }
    // Measured height of the snackbar host (0.dp when hidden), used to lift the mailbox/detail
    // floating controls so multi-line snackbars never overlap them.
    var snackbarHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle(HomeState.Initial)
    val onboardingEligibilityState by onboardingStepViewModel.onboardingEligibilityState.collectAsStateWithLifecycle()
    val notificationsPermissionsState by notificationsPermissionViewModel.state.collectAsStateWithLifecycle()
    val blackFridayEligibilityState by blackFridayModalUpsellViewModel.state.collectAsStateWithLifecycle()
    val springSaleEligibilityState by springPromoModalUpsellViewModel.state.collectAsStateWithLifecycle()
    val summerCampaignEligibilityState by summerCampaignModalUpsellViewModel.state.collectAsStateWithLifecycle()
    val fallPromoEligibilityState by fallPromoModalUpsellViewModel.state.collectAsStateWithLifecycle()
    val announcementState by announcementViewModel.state.collectAsStateWithLifecycle()
    val contentSearchBottomSheetState by contentSearchBottomSheetViewModel.state.collectAsStateWithLifecycle()
    val isSearchMobileDataOn by contentSearchBottomSheetViewModel.isMobileDataEnabled.collectAsStateWithLifecycle()
    val npsState by npsViewModel.state.collectAsStateWithLifecycle()

    val interstitialPriority by remember {
        derivedStateOf {
            resolveHomeInterstitialPriority(
                onboardingEligibilityState,
                notificationsPermissionsState,
                contentSearchBottomSheetState,
                blackFridayEligibilityState,
                springSaleEligibilityState,
                summerCampaignEligibilityState,
                fallPromoEligibilityState
            )
        }
    }
    var bottomSheetType: BottomSheetType by remember { mutableStateOf(BottomSheetType.Onboarding) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var onboardingShown by rememberSaveable { mutableStateOf(false) }

    fun openAutoUpsell(wave: UpsellingVisibility) {
        val trigger = if (onboardingShown) UpsellingTrigger.PostOnboarding else UpsellingTrigger.AutoTrigger
        onboardingShown = false
        navController.navigate(Screen.FeatureUpselling(UpsellingEntryPoint.Feature.Navbar, wave, trigger))
    }

    ConsumableLaunchedEffect(state.navigateToEffect) {
        viewModel.navigateTo(navController, it)
    }

    val browserContext = LocalContext.current
    ConsumableLaunchedEffect(state.openInBrowserEffect) { link ->
        browserContext.openInBrowser(link)
    }

    val featureMissingSnackbarMessage = stringResource(id = R.string.feature_coming_soon)
    val npsThankYouMessage = stringResource(id = NpsR.string.nps_thank_you)
    val gmailImportInProgressMessage = stringResource(id = ByoeR.string.byoe_gmail_import_in_progress)
    fun showFeatureMissingSnackbar() {
        scope.launch {
            snackbarHost.showSnackbar(message = featureMissingSnackbarMessage, type = ProtonSnackbarType.NORM)
        }
    }

    fun showErrorSnackbar(text: String) = scope.launch {
        snackbarHost.showSnackbar(
            message = text,
            type = ProtonSnackbarType.ERROR
        )
    }

    fun showNormalSnackbar(text: String) = scope.launch {
        snackbarHost.showSnackbar(
            message = text,
            type = ProtonSnackbarType.NORM
        )
    }


    val undoActionEffect = remember { mutableStateOf(Effect.empty<ActionResult>()) }
    UndoableOperationSnackbar(snackbarHostState = snackbarHost, actionEffect = undoActionEffect.value)
    fun showUndoableOperationSnackbar(actionResult: ActionResult) = scope.launch {
        undoActionEffect.value = Effect.of(actionResult)
    }

    fun showSnackbar(snackbarType: SnackbarType) {
        when (snackbarType) {
            is SnackbarError -> showErrorSnackbar(snackbarType.message)
            is SnackbarNormal -> showNormalSnackbar(snackbarType.message)
            is SnackbarUndo -> showUndoableOperationSnackbar(snackbarType.result)
        }
    }

    val draftDiscardedMessage = stringResource(id = R.string.mailbox_draft_discarded)
    fun showDraftDiscardedSnackbar() = scope.launch {
        showNormalSnackbar(text = draftDiscardedMessage)
    }

    val draftSavedText = stringResource(id = R.string.mailbox_draft_saved)
    val draftSavedDiscardText = stringResource(id = R.string.mailbox_draft_discard)
    fun showDraftSavedSnackbar(messageId: MessageId) = scope.launch {
        val result = snackbarHost.showSnackbar(
            message = draftSavedText,
            type = ProtonSnackbarType.NORM,
            actionLabel = draftSavedDiscardText

        )
        when (result) {
            SnackbarResult.ActionPerformed -> {
                viewModel.discardDraft(messageId)
                showDraftDiscardedSnackbar()
            }

            SnackbarResult.Dismissed -> Unit
        }
    }

    val sendingMessageText = stringResource(id = R.string.mailbox_message_sending)
    fun showMessageSendingSnackbar() = scope.launch {
        snackbarHost.showSnackbar(message = sendingMessageText, type = ProtonSnackbarType.NORM)
    }

    val schedulingMessageText = stringResource(id = R.string.mailbox_message_scheduling)
    fun showMessageSchedulingSnackbar() = scope.launch {
        snackbarHost.showSnackbar(message = schedulingMessageText, type = ProtonSnackbarType.NORM)
    }

    val schedulingMessageOfflineText = stringResource(id = R.string.mailbox_message_scheduling_offline)
    fun showMessageSchedulingOfflineSnackbar() = scope.launch {
        snackbarHost.showSnackbar(message = schedulingMessageOfflineText, type = ProtonSnackbarType.NORM)
    }


    val undoActionText = stringResource(id = R.string.undo_button_label)
    val messageSentText = stringResource(id = R.string.mailbox_message_sending_success)
    fun showMessageSentWithUndoSnackbar(messageId: MessageId) = scope.launch {
        val result = snackbarHost.showSnackbar(
            type = ProtonSnackbarType.NORM,
            message = messageSentText,
            actionLabel = undoActionText,
            duration = SnackbarDuration.Indefinite
        )
        when (result) {
            SnackbarResult.ActionPerformed -> viewModel.undoSendMessage(messageId)
            SnackbarResult.Dismissed -> Unit
        }
    }

    val messageScheduledText = stringResource(id = R.string.mailbox_message_scheduled_for_sending_success)
    fun showMessageScheduleSentWithUndoSnackbar(messageId: MessageId, formattedDate: String) = scope.launch {
        val message = messageScheduledText.format(formattedDate)
        val result = snackbarHost.showSnackbar(
            type = ProtonSnackbarType.NORM,
            message = message,
            actionLabel = undoActionText,
            duration = SnackbarDuration.Long
        )
        when (result) {
            SnackbarResult.ActionPerformed -> viewModel.undoScheduleSendMessage(messageId)
            SnackbarResult.Dismissed -> Unit
        }
    }

    fun showMessageSentWithoutUndoSnackbar() = scope.launch {
        snackbarHost.showSnackbar(
            type = ProtonSnackbarType.NORM,
            message = messageSentText
        )
    }

    fun hideMessageSentSnackbar() = scope.launch {
        snackbarHost.snackbarHostState.currentSnackbarData?.dismiss()
    }

    val sendingMessageOfflineText = stringResource(id = R.string.mailbox_message_sending_offline)
    fun showMessageSendingOfflineSnackbar() = scope.launch {
        snackbarHost.showSnackbar(message = sendingMessageOfflineText, type = ProtonSnackbarType.NORM)
    }

    val context = LocalContext.current
    val errorSendingMessageActionText = stringResource(id = R.string.mailbox_message_sending_error_action)
    fun showErrorSendingMessageSnackbar(messageId: MessageId, reason: SendErrorReason) = scope.launch {
        val result = snackbarHost.showSnackbar(
            type = ProtonSnackbarType.ERROR,
            message = SendErrorReasonMapper.toSendErrorMessage(context, reason),
            actionLabel = errorSendingMessageActionText,
            duration = SnackbarDuration.Long
        )
        when (result) {
            SnackbarResult.ActionPerformed -> viewModel.navigateToDraft(messageId)
            SnackbarResult.Dismissed -> Unit
        }
    }

    val undoSendErrorMessage = stringResource(R.string.undo_failure_message)
    fun showUndoSendErrorSnackbar() = showSnackbar(snackbarType = SnackbarError(undoSendErrorMessage))

    val cancellingScheduleSendMessage = stringResource(R.string.cancelling_scheduled_send_message)
    fun showCancellingScheduledMessageSnackbar() =
        showSnackbar(snackbarType = SnackbarNormal(cancellingScheduleSendMessage))

    ConsumableLaunchedEffect(state.messageSendingStatusEffect) { sendingStatus ->
        when (sendingStatus) {
            is MessageSendingStatus.MessageSentFinal -> {
                showMessageSentWithoutUndoSnackbar()
                viewModel.confirmMessageAsSeen(sendingStatus.messageId)
            }

            is MessageSendingStatus.SendMessageError ->
                showErrorSendingMessageSnackbar(sendingStatus.messageId, sendingStatus.reason)

            is MessageSendingStatus.NoStatus -> {}
            is MessageSendingStatus.MessageSentUndoable -> {
                showMessageSentWithUndoSnackbar(sendingStatus.messageId)

                // If a new event arrives, we need to make sure the dismissal is still happening.
                withContext(NonCancellable) {
                    delay(sendingStatus.timeRemainingForUndo.inWholeMilliseconds)
                    hideMessageSentSnackbar()
                    viewModel.confirmMessageAsSeen(sendingStatus.messageId)
                }
            }

            is MessageSendingStatus.MessageScheduledUndoable -> {
                val formattedDate = viewModel.formatTime(sendingStatus.deliveryTime)
                showMessageScheduleSentWithUndoSnackbar(sendingStatus.messageId, formattedDate)
                viewModel.confirmMessageAsSeen(sendingStatus.messageId)
            }

            is MessageSendingStatus.UndoSendError -> {
                val badRequestMessage = sendingStatus.badRequestMessage
                if (badRequestMessage != null) {
                    showErrorSnackbar(badRequestMessage)
                } else {
                    showUndoSendErrorSnackbar()
                }
            }

            is MessageSendingStatus.CancellingScheduleSend -> {
                showCancellingScheduledMessageSnackbar()
            }
        }
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // Prevents the drawer to briefly flash by setting alpha to 0f, it's a workaround
    // due to M3 library DrawerState behaviour.
    // See https://issuetracker.google.com/issues/366272542#comment1
    var drawerAlpha by rememberSaveable {
        mutableFloatStateOf(0f)
    }

    LaunchedEffect(Unit) {
        delay(500.milliseconds)
        drawerAlpha = 1f
    }

    // To be kept in place as long as Drawer is part of the Home Scaffold
    LaunchedEffect(currentDestinationRoute) {
        if (currentDestinationRoute != null && currentDestinationRoute != Screen.Mailbox.route && drawerState.isOpen) {
            drawerState.close()
        }
    }

    DeepLinkNavigationEffect(
        navController = navController,
        onUserSwitched = { email ->
            Toast.makeText(
                context,
                context.getString(R.string.notification_switched_account, email),
                Toast.LENGTH_LONG
            ).show()
        }
    )

    // When the window is wider than the sheet, the sheet is capped to its max width and centered, so it never
    // reaches the window edges. Applying horizontal insets there would offset the content towards the cutout side,
    // as windowInsetsPadding is not position aware.
    val isSheetWidthCapped = LocalConfiguration.current.screenWidthDp.dp > BottomSheetDefaults.SheetMaxWidth

    var preventBottomSheetDismissal by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !preventBottomSheetDismissal }
    )

    // [onHidden] runs once the sheet is fully hidden, for actions that would otherwise interrupt hiding it.
    fun dismissBottomSheet(onHidden: () -> Unit = {}) {
        scope.launch { bottomSheetState.hide() }
            .invokeOnCompletion {
                when (bottomSheetType) {
                    is BottomSheetType.NotificationsPermissions -> {
                        notificationsPermissionViewModel.trackPermissionRequested()
                    }

                    BottomSheetType.Onboarding -> {
                        onboardingStepViewModel.submit(OnboardingStepAction.MarkOnboardingComplete)
                    }

                    BottomSheetType.OnboardingUpsell -> {
                        onboardingStepViewModel.submit(OnboardingStepAction.MarkPendingUpsellShown)
                    }

                    BottomSheetType.ContentSearch -> {
                        contentSearchBottomSheetViewModel.submit(HomeContentSearchBottomSheetViewAction.Dismiss)
                    }

                    BottomSheetType.Nps -> npsViewModel.submit(NpsAction.SheetDismissed)
                }

                if (!bottomSheetState.isVisible) {
                    showBottomSheet = false
                }
                onHidden()
            }
    }

    val onBottomSheetDismissed: () -> Unit = { dismissBottomSheet() }

    // Dismissing the content search sheet opts the user in, so every dismissal path starts indexing.
    val onContentSearchSheetDismissed: () -> Unit = {
        contentSearchBottomSheetViewModel.submit(
            HomeContentSearchBottomSheetViewAction.EnableForPrimaryUser(ContentSearchChangeSource.Onboarding)
        )
        onBottomSheetDismissed()
        preventBottomSheetDismissal = false
    }

    // A notification deep-link navigates away while the sheet stays on top of the new screen.
    // Treat leaving the mailbox as a dismissal so the sheet closes and indexing still starts.
    // The sheet state is a key because showBottomSheet only turns true once the show animation ends.
    // The deep-link can land before that.
    LaunchedEffect(currentDestinationRoute, showBottomSheet, bottomSheetType) {
        if (showBottomSheet &&
            bottomSheetType == BottomSheetType.ContentSearch &&
            currentDestinationRoute != Screen.Mailbox.route
        ) {
            onContentSearchSheetDismissed()
        }
    }

    // Offered by the mailbox once the user is back from the message reader, unless another sheet is open.
    fun showNpsSurvey() {
        if (bottomSheetState.isVisible) return
        bottomSheetType = BottomSheetType.Nps
        // The sheet can be swiped away, and a previous sheet may have blocked that.
        preventBottomSheetDismissal = false
        // ModalBottomSheet slides itself in when it enters the composition, so no show() beforehand.
        showBottomSheet = true
    }

    // The NPS ViewModel closes the sheet after Share and thanks the user.
    ConsumableLaunchedEffect(npsState.dismiss) {
        onBottomSheetDismissed()
    }
    ConsumableLaunchedEffect(npsState.showThankYou) {
        showNormalSnackbar(npsThankYouMessage)
    }

    LaunchedEffect(interstitialPriority) {
        // Home is a wrapper, so we can't rely on navigation here
        if (navController.currentDestination?.route != Screen.Mailbox.route) return@LaunchedEffect

        when (val priority = interstitialPriority) {
            is HomeInterstitialPriority.Loading -> Unit
            is HomeInterstitialPriority.Onboarding -> {
                onboardingShown = true
                bottomSheetType = BottomSheetType.Onboarding
                scope.launch { bottomSheetState.show() }
                    .invokeOnCompletion { showBottomSheet = true }
            }

            // Handled by a dedicated effect below
            is HomeInterstitialPriority.OnboardingUpsell,
            is HomeInterstitialPriority.NotificationsPermissions -> Unit

            is HomeInterstitialPriority.ContentSearch -> {
                bottomSheetType = BottomSheetType.ContentSearch
                scope.launch { bottomSheetState.show() }
                    .invokeOnCompletion { showBottomSheet = true }
            }

            is HomeInterstitialPriority.BlackFriday -> {
                blackFridayModalUpsellViewModel.recordModalSeen(priority.state.wave)
                openAutoUpsell(priority.state.wave)
            }

            is HomeInterstitialPriority.SpringPromo -> {
                springPromoModalUpsellViewModel.saveModalSeenTimestamp(priority.state.wave)
                openAutoUpsell(priority.state.wave)
            }

            is HomeInterstitialPriority.SummerCampaign -> {
                summerCampaignModalUpsellViewModel.saveModalSeenTimestamp(priority.state.wave)
                openAutoUpsell(priority.state.wave)
            }

            is HomeInterstitialPriority.FallPromo -> {
                fallPromoModalUpsellViewModel.saveModalSeenTimestamp(priority.state.wave)
                openAutoUpsell(priority.state.wave)
            }

            is HomeInterstitialPriority.None -> {
                if (showBottomSheet) {
                    scope.launch { bottomSheetState.hide() }
                        .invokeOnCompletion { showBottomSheet = false }
                }
            }
        }
    }

    // Onboarding can hand over to the Gmail connection, which leaves the mailbox before these sheets are due.
    // Re-key on the destination so they show once the user is back in the mailbox.
    LaunchedEffect(interstitialPriority, currentDestinationRoute) {
        if (currentDestinationRoute != Screen.Mailbox.route || bottomSheetState.isVisible) return@LaunchedEffect

        val sheetType = when (val priority = interstitialPriority) {
            is HomeInterstitialPriority.OnboardingUpsell -> BottomSheetType.OnboardingUpsell
            is HomeInterstitialPriority.NotificationsPermissions ->
                BottomSheetType.NotificationsPermissions(priority.type)

            else -> return@LaunchedEffect
        }
        bottomSheetType = sheetType
        scope.launch { bottomSheetState.show() }
            .invokeOnCompletion { showBottomSheet = true }
    }

    // The SDK's announcements come after Home's own prompts, on the mailbox with no message open. Re-keyed on the
    // destination, so one popped off the back stack before it appeared, e.g. by a notification, opens again when the
    // user is back in the mailbox (ET-6768).
    val isReadyForAnnouncement = interstitialPriority is HomeInterstitialPriority.None &&
        currentDestinationRoute == Screen.Mailbox.route
    LaunchedEffect(isReadyForAnnouncement) {
        announcementViewModel.submit(HomeAnnouncementAction.HomeReadinessChanged(isReadyForAnnouncement))
    }
    ConsumableLaunchedEffect(announcementState.navigateTo) { announcement ->
        if (navController.currentDestination?.route != Screen.Mailbox.route) return@ConsumableLaunchedEffect
        when (announcement) {
            is Announcement.ContentSearchWhatsNew -> navController.navigate(Screen.FeatureSpotlight.route)
            is Announcement.ByoeSpotlight -> navController.navigate(Screen.ByoeSpotlight(announcement.treatment))
        }
    }

    val contentSearchErrorString = stringResource(R.string.home_content_search_error_snackbar)
    val contentSearchErrorActionString = stringResource(R.string.home_content_search_error_snackbar_action)
    ConsumableLaunchedEffect(state.contentIndexingErrorEffect) {
        if (navController.currentDestination?.route == Screen.ContentSearchSettings.route) {
            return@ConsumableLaunchedEffect
        }

        val result = snackbarHost.showSnackbar(
            message = contentSearchErrorString,
            actionLabel = contentSearchErrorActionString,
            duration = SnackbarDuration.Long,
            type = ProtonSnackbarType.ERROR
        )
        when (result) {
            SnackbarResult.ActionPerformed -> navController.navigate(Screen.ContentSearchSettings.route)
            SnackbarResult.Dismissed -> Unit
        }
    }

    val eventHandler: (AccountSwitchEvent) -> Unit = {
        when (it) {
            is AccountSwitchEvent.OnAccountSelected -> {
                launcherActions.onSwitchToAccount(it.userId.toUserId())
                navController.popBackStack(Screen.Mailbox.route, inclusive = false)
            }

            is AccountSwitchEvent.OnAddAccount ->
                launcherActions.onSignIn(null)

            is AccountSwitchEvent.OnManageAccount ->
                navController.navigate(Screen.AccountSettings.route)

            is AccountSwitchEvent.OnManageAccounts ->
                navController.navigate(Screen.AccountsManager.route)

            is AccountSwitchEvent.OnRemoveAccount ->
                navController.navigate(Dialog.RemoveAccount(it.userId.toUserId()))

            is AccountSwitchEvent.OnSignIn ->
                launcherActions.onSignIn(it.userId.toUserId())

            is AccountSwitchEvent.OnSignOut ->
                navController.navigate(Dialog.SignOut(it.userId.toUserId()))

            is AccountSwitchEvent.OnSetPrimaryAccountAvatar ->
                showErrorSnackbar(featureMissingSnackbarMessage)
        }
    }

    val openOnboardingSingleOffer = {
        preventBottomSheetDismissal = false
        dismissBottomSheet {
            navController.navigate(
                Screen.FeatureUpselling(
                    UpsellingEntryPoint.Feature.PostOnboarding,
                    UpsellingVisibility.Normal.MailPlus,
                    UpsellingTrigger.PostOnboarding
                )
            )
        }
    }

    // The NPS sheet draws its gradient and drag handle itself, over the whole sheet.
    val isNpsSheet = bottomSheetType is BottomSheetType.Nps

    ProtonModalBottomSheetLayout(
        showBottomSheet = showBottomSheet,
        sheetState = bottomSheetState,
        contentWindowInsets = {
            if (isSheetWidthCapped) WindowInsets(0) else WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
        },
        shape = if (isNpsSheet) NpsBottomSheet.Shape else ProtonTheme.shapes.bottomSheet,
        containerColor = if (isNpsSheet) Color.Transparent else ProtonTheme.colors.backgroundInvertedNorm,
        dragHandle = if (isNpsSheet) null else ProtonModalBottomSheetDefaults.DragHandle,
        sheetContent = {
            when (val type = bottomSheetType) {
                is BottomSheetType.NotificationsPermissions -> NotificationsPermissionBottomSheet(
                    onRequest = launcherActions.onRequestNotificationPermission,
                    uiModel = type.permissionsState.uiModel,
                    onDismiss = onBottomSheetDismissed
                ).also {
                    preventBottomSheetDismissal = false
                }

                is BottomSheetType.Onboarding -> Onboarding(
                    actions = Onboarding.Actions(
                        onExitOnboarding = {
                            onBottomSheetDismissed()
                            preventBottomSheetDismissal = false
                        },
                        onUpsellingError = {
                            showErrorSnackbar(it)
                        },
                        onOpenSingleOffer = openOnboardingSingleOffer,
                        onExploreGmail = { treatment ->
                            preventBottomSheetDismissal = false
                            // Navigating recomposes the sheet, which would block it from hiding halfway.
                            dismissBottomSheet {
                                navController.navigate(Screen.GmailIntro(ByoeSurface.OnboardingScreen, treatment))
                            }
                        }
                    )
                ).also {
                    preventBottomSheetDismissal = true
                }

                is BottomSheetType.OnboardingUpsell -> OnboardingUpsellScreen(
                    actions = OnboardingUpsellScreen.Actions(
                        onDismiss = {
                            onBottomSheetDismissed()
                            preventBottomSheetDismissal = false
                        },
                        onOpenSingleOffer = openOnboardingSingleOffer,
                        onPurchased = {
                            onBottomSheetDismissed()
                            preventBottomSheetDismissal = false
                        },
                        onError = { showErrorSnackbar(it) }
                    )
                ).also {
                    preventBottomSheetDismissal = true
                }

                BottomSheetType.ContentSearch -> ContentSearchBottomSheet(
                    isMobileDataEnabled = isSearchMobileDataOn,
                    actions = ContentSearchBottomSheet.Actions(
                        onDismiss = onContentSearchSheetDismissed,
                        onToggleMobileData = { enabled ->
                            contentSearchBottomSheetViewModel.submit(
                                HomeContentSearchBottomSheetViewAction.ToggleMobileData(enabled)
                            )
                        }
                    )
                ).also {
                    preventBottomSheetDismissal = true
                }

                is BottomSheetType.Nps -> NpsBottomSheetContent(
                    state = npsState,
                    actions = NpsBottomSheet.Actions(
                        onScoreSelected = { npsViewModel.submit(NpsAction.ScoreSelected(it)) },
                        onCommentChanged = { npsViewModel.submit(NpsAction.CommentChanged(it)) },
                        onShareClicked = { npsViewModel.submit(NpsAction.ShareClicked) }
                    )
                ).also {
                    preventBottomSheetDismissal = false
                }
            }
        },
        dismissOnBack = false,
        onDismissed = onBottomSheetDismissed
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier
                        .alpha(drawerAlpha)
                        .widthIn(max = ProtonDimens.sideBarMaximumWidth),
                    drawerContentColor = ProtonTheme.colors.sidebarTextNorm,
                    drawerContainerColor = ProtonTheme.colors.sidebarBackground,
                    windowInsets = WindowInsets(0),
                    drawerShape = RectangleShape
                ) {
                    Sidebar(
                        drawerState = drawerState,
                        navigationActions = buildSidebarActions(navController, launcherActions)
                    )
                }

            },
            scrimColor = ProtonTheme.colors.blenderNorm,
            gesturesEnabled = currentDestinationRoute == Screen.Mailbox.route
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0)
                ) { contentPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Mailbox.route,
                        enterTransition = { RouteTransitions.defaultEnterTransition() },
                        exitTransition = { RouteTransitions.defaultExitTransition() },
                        popEnterTransition = { RouteTransitions.defaultPopEnterTransition() },
                        popExitTransition = { RouteTransitions.defaultPopExitTransition() },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(contentPadding)
                    ) {
                        // home
                        addConversationDetail(
                            snackbarHeight = { snackbarHeight },
                            actions = ConversationDetail.Actions(
                                onExit = { notifyUserMessage ->
                                    navController.navigateBack()
                                    notifyUserMessage?.let { showUndoableOperationSnackbar(it) }
                                    viewModel.recordViewOfMailboxScreen()
                                },
                                showUndoableOperationSnackbar = { notifyUserMessage ->
                                    notifyUserMessage?.let {
                                        showUndoableOperationSnackbar(
                                            it
                                        )
                                    }
                                },
                                openMessageBodyLink = activityActions.openInActivityInNewTask,
                                handleProtonCalendarRequest = activityActions.openProtonCalendarIntentValues,
                                onAddLabel = { navController.navigate(Screen.FolderAndLabelSettings.route) },
                                onAddFolder = { navController.navigate(Screen.FolderAndLabelSettings.route) },
                                showFeatureMissingSnackbar = { showFeatureMissingSnackbar() },
                                onReply = {
                                    navController.navigate(Screen.MessageActionComposer(DraftAction.Reply(it)))
                                },
                                onReplyAll = {
                                    navController.navigate(
                                        Screen.MessageActionComposer(
                                            DraftAction.ReplyAll(it)
                                        )
                                    )
                                },
                                onForward = {
                                    navController.navigate(
                                        Screen.MessageActionComposer(
                                            DraftAction.Forward(it)
                                        )
                                    )
                                },
                                onViewContactDetails = { showFeatureMissingSnackbar() },
                                onAddContact = { _ ->
                                    showFeatureMissingSnackbar()
                                },
                                onComposeNewMessage = {
                                    navController.navigate(
                                        Screen.MessageActionComposer(
                                            DraftAction.ComposeToAddresses(
                                                listOf(it)
                                            )
                                        )
                                    )
                                },
                                openComposerForDraftMessage = { navController.navigate(Screen.EditDraftComposer(it)) },
                                showSnackbar = { message, type ->
                                    scope.launch {
                                        snackbarHost.showSnackbar(
                                            message = message,
                                            type = type
                                        )
                                    }
                                },
                                recordMailboxScreenView = { viewModel.recordViewOfMailboxScreen() },
                                onExitWithOpenInComposer = {
                                    val popToMailboxOption = NavOptions.Builder()
                                        .setPopUpTo(Screen.Mailbox.route, false)
                                        .build()
                                    navController.navigate(
                                        route = Screen.EditDraftComposer(it),
                                        navOptions = popToMailboxOption
                                    )
                                },
                                onNavigateToUpselling = { entryPoint, type ->
                                    navController.navigate(
                                        Screen.FeatureUpselling(entryPoint, type, UpsellingTrigger.UserTap)
                                    )
                                },
                                onCustomizeToolbar = {
                                    navController.navigate(Screen.EditToolbarScreen(ToolbarType.Conversation))
                                },
                                onCustomizeMessageToolbar = {
                                    navController.navigate(Screen.EditToolbarScreen(ToolbarType.Message))
                                },
                                onViewEntireMessageClicked = { msgId, showInline, showRemote, vmPreference ->
                                    navController.navigate(
                                        Screen.EntireMessageBody(
                                            messageId = msgId,
                                            shouldShowEmbeddedImages = showInline,
                                            shouldShowRemoteContent = showRemote,
                                            viewModePreference = vmPreference
                                        )
                                    )
                                },
                                onViewMessageHeaders = { messageId ->
                                    navController.navigate(Screen.RawMessageData(messageId, RawMessageDataType.Headers))
                                },
                                onViewMessageHtml = { messageId ->
                                    navController.navigate(Screen.RawMessageData(messageId, RawMessageDataType.HTML))
                                }
                            )
                        )
                        addEntireMessageBody(
                            navController,
                            onOpenMessageBodyLink = activityActions.openInActivityInNewTask
                        )
                        addRawMessageData(
                            navController
                        )
                        addMailbox(
                            navController,
                            openDrawerMenu = { scope.launch { drawerState.open() } },
                            showSnackbar = { showSnackbar(it) },
                            onEvent = eventHandler,
                            showFeatureMissingSnackbar = { showFeatureMissingSnackbar() },
                            onShowRatingBooster = activityActions.launchRatingBooster,
                            onShowNps = { showNpsSurvey() },
                            snackbarHeight = { snackbarHeight }
                        )
                        addContentSearchScreen(
                            navController,
                            showSnackbar = { showSnackbar(it) },
                            snackbarHeight = { snackbarHeight }
                        )
                        addAccountsManager(
                            navController,
                            route = Screen.AccountsManager.route,
                            onCloseClicked = { navController.navigateBack() },
                            onEvent = eventHandler
                        )
                        addComposer(
                            navController,
                            activityActions,
                            showDraftSavedSnackbar = { showDraftSavedSnackbar(it) },
                            showMessageSendingSnackbar = { showMessageSendingSnackbar() },
                            showMessageSendingOfflineSnackbar = { showMessageSendingOfflineSnackbar() },
                            showMessageSchedulingSnackbar = { showMessageSchedulingSnackbar() },
                            showMessageSchedulingOfflineSnackbar = { showMessageSchedulingOfflineSnackbar() },
                            showDraftDiscardedSnackbar = { showDraftDiscardedSnackbar() }
                        )

                        addSetMessagePassword(navController)
                        addSignOutAccountDialog(navController)
                        addRemoveAccountDialog(navController)
                        addMonthlyToYearlyUpsellSheet(navController)
                        addSettings(navController, activityActions)
                        addAppSettings(navController, showFeatureMissingSnackbar = { showFeatureMissingSnackbar() })
                        // settings
                        addWebAccountSettings(navController)
                        addWebEmailSettings(navController)
                        addWebEmailCategoriesSettings(navController)
                        addWebFolderAndLabelSettings(navController)
                        addWebSpamFilterSettings(navController)
                        addWebPrivacyAndSecuritySettings(navController)
                        addContacts(
                            navController,
                            showErrorSnackbar = { message ->
                                scope.launch {
                                    snackbarHost.showSnackbar(
                                        message = message,
                                        type = ProtonSnackbarType.ERROR
                                    )
                                }
                            },
                            showFeatureMissingSnackbar = {
                                showFeatureMissingSnackbar()
                            }
                        )
                        addContactDetails(
                            navController,
                            onShowErrorSnackbar = {
                                showErrorSnackbar(it)
                            },
                            onMessageContact = {
                                navController.navigate(
                                    Screen.MessageActionComposer(
                                        DraftAction.ComposeToAddresses(
                                            listOf(it)
                                        )
                                    )
                                )
                            },
                            showFeatureMissingSnackbar = {
                                showFeatureMissingSnackbar()
                            }
                        )
                        addContactSearch(
                            navController
                        )
                        addContactGroupDetails(
                            navController,
                            onShowErrorSnackbar = {
                                showErrorSnackbar(it)
                            },
                            onSendGroupMessage = { groupName, members ->
                                navController.navigate(
                                    Screen.MessageActionComposer(
                                        DraftAction.ComposeToContactGroup(groupName, members)
                                    )
                                )
                            },
                            onOpenContact = {
                                navController.navigate(Screen.ContactDetails(it))
                            },
                            showFeatureMissingSnackbar = {
                                showFeatureMissingSnackbar()
                            }
                        )
                        addCombinedContactsSetting(navController)
                        addEditSwipeActionsSettings(navController)
                        addLanguageSettings(navController)
                        addPrivacySettings(navController)
                        addAutoLockSettings(navController)
                        addMobileSignatureSettings(navController)
                        addEmailSignatureSettings(navController)
                        addSignatureMenuSettings(navController)
                        addAutoLockPinScreen(
                            onClose = { navController.navigateBack() },
                            onShowSuccessSnackbar = { showNormalSnackbar(it) }
                        )
                        addAppIconSettings(navController, onLearnMoreClick = activityActions.openInActivityInNewTask)
                        addContentSearchSettings(navController)
                        addGmailConnection(
                            navController,
                            onImportStarted = { showNormalSnackbar(gmailImportInProgressMessage) }
                        )
                        addPinDialog(navController)
                        addSwipeActionsSettings(navController)
                        addThemeSettings(navController)
                        addAutoLockIntervalSettings(navController)
                        addNotificationsSettings(navController)
                        addCustomizeToolbarSettings(navController)
                        addExportLogsSettings(navController)
                        addFeatureFlagsOverrides(navController)
                        addBugReporting(navController, onShowNormalSnackbar = { showNormalSnackbar(it) })
                        addUpsellingRoutes(
                            UpsellingScreen.Actions.Empty.copy(
                                onSuccess = { navController.navigateBack() },
                                onDismiss = { navController.navigateBack() },
                                onUpgrade = { message -> scope.launch { showNormalSnackbar(message) } },
                                onError = { message -> scope.launch { showErrorSnackbar(message) } }
                            )
                        )
                        addFeatureSpotlight(
                            onShown = {
                                announcementViewModel.submit(
                                    HomeAnnouncementAction.Shown(Announcement.ContentSearchWhatsNew)
                                )
                            },
                            onBack = {
                                announcementViewModel.submit(HomeAnnouncementAction.ContentSearchAnswered)
                                navController.navigateBack()
                            },
                            onTurnOn = {
                                announcementViewModel.submit(HomeAnnouncementAction.ContentSearchAnswered)
                                navController.navigateBack()
                                contentSearchBottomSheetViewModel.submit(
                                    HomeContentSearchBottomSheetViewAction.RequestToEnable
                                )
                            }
                        )
                        addContentSearchSetUp(navController)
                        addByoeSpotlight(
                            onShown = { treatment ->
                                announcementViewModel.submit(
                                    HomeAnnouncementAction.Shown(Announcement.ByoeSpotlight(treatment))
                                )
                            },
                            // The spotlight stays below the connection page, so cancelling the page returns to it.
                            onConnect = { treatment, importEmails ->
                                announcementViewModel.submit(
                                    HomeAnnouncementAction.ByoeSpotlightConnected(Announcement.ByoeSpotlight(treatment))
                                )
                                navController.navigate(Screen.GmailConnection(importEmails, ByoeSurface.Spotlight))
                            },
                            onLater = { treatment, method ->
                                announcementViewModel.submit(
                                    HomeAnnouncementAction.ByoeSpotlightDismissed(
                                        Announcement.ByoeSpotlight(treatment),
                                        method
                                    )
                                )
                                navController.navigateBack()
                            }
                        )
                        addGmailIntro(
                            // The intro stays below the connection page, so cancelling the page returns to it.
                            onConnect = { surface, importEmails ->
                                navController.navigate(Screen.GmailConnection(importEmails, surface))
                            },
                            onLater = { surface, method ->
                                // Declining the intro from onboarding dismisses the onboarding page it came from.
                                if (surface == ByoeSurface.OnboardingScreen) {
                                    announcementViewModel.submit(
                                        HomeAnnouncementAction.ByoeOnboardingPageDismissed(method)
                                    )
                                }
                                navController.navigateBack()
                            }
                        )
                    }
                }

                DismissableSnackbarHost(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        // Above the keyboard as well as the navigation bar: the window no longer
                        // resizes around the IME, so without this the snackbar hides behind it. The
                        // IME inset already covers the navigation bar, hence the union rather than
                        // both paddings, which would stack.
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        // Measured inside that padding, so this excludes the inset but still
                        // includes the snackbar's own margin (0 when no snackbar is shown).
                        .onSizeChanged { snackbarHeight = with(density) { it.height.toDp() } },
                    protonSnackbarHostState = snackbarHost
                )
            }
        }
    }
}

private fun buildSidebarActions(navController: NavHostController, launcherActions: Launcher.Actions) =
    Sidebar.NavigationActions(
        onSettings = { navController.navigate(Screen.Settings.route) },
        onLabelAdd = { navController.navigate(Screen.FolderAndLabelSettings.route) },
        onFolderAdd = { navController.navigate(Screen.FolderAndLabelSettings.route) },
        onSubscription = launcherActions.onSubscription,
        onContacts = { navController.navigate(Screen.Contacts.route) },
        onReportBug = { navController.navigate(Screen.BugReporting.route) },
        onApplicationLogs = { navController.navigate(Screen.ApplicationLogs.route) },
        onUpselling = { entryPoint, type ->
            navController.navigate(Screen.FeatureUpselling(entryPoint, type, UpsellingTrigger.UserTap))
        },
        onMonthlyToYearlyUpselling = {
            navController.navigate(Dialog.MonthlyToYearlyUpsell(UpsellEntryPoint.NAVBAR_UPSELL))
        },
        onConnectGmail = { treatment ->
            navController.navigate(Screen.GmailIntro(ByoeSurface.SidebarBanner, treatment))
        }
    )

private sealed interface BottomSheetType {
    data object Onboarding : BottomSheetType
    data object OnboardingUpsell : BottomSheetType
    data class NotificationsPermissions(val permissionsState: NotificationsPermissionStateType) : BottomSheetType
    data object ContentSearch : BottomSheetType
    data object Nps : BottomSheetType
}

