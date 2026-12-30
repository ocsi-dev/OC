@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.ocsigram.lite.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import org.ocsigram.lite.AppContainer
import org.ocsigram.lite.R
import org.ocsigram.lite.common.AppError
import org.ocsigram.lite.ui.auth.AuthUiState
import org.ocsigram.lite.ui.auth.AuthViewModel
import org.ocsigram.lite.ui.auth.CodeScreen
import org.ocsigram.lite.ui.auth.EmailCodeScreen
import org.ocsigram.lite.ui.auth.EmailScreen
import org.ocsigram.lite.ui.auth.PasswordScreen
import org.ocsigram.lite.ui.auth.PhoneScreen
import org.ocsigram.lite.ui.auth.RegistrationScreen
import org.ocsigram.lite.ui.auth.WelcomeScreen
import org.ocsigram.lite.ui.design.OcsiBackground
import org.ocsigram.lite.ui.design.OcsiConnectionBanner
import org.ocsigram.lite.ui.design.OcsiLoadingIndicator
import org.ocsigram.lite.ui.design.OcsiCard
import org.ocsigram.lite.ui.design.OcsiHeader
import org.ocsigram.lite.ui.design.OcsiIcons
import org.ocsigram.lite.ui.design.foundation.OcsiSpace
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import org.ocsigram.lite.ui.home.HomeScreen
import org.ocsigram.lite.tdlib.AuthState
import org.ocsigram.lite.tdlib.ConnectionState
import org.ocsigram.lite.tdlib.CodeDelivery
import org.ocsigram.lite.ui.common.userMessage
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.flow.collectLatest
import org.ocsigram.lite.ui.design.OcsiSnackbarHost
import org.ocsigram.lite.ui.design.OcsiSnackbarVisuals
import org.ocsigram.lite.common.notify.NoticeKind
import org.ocsigram.lite.common.notify.NoticeText
import org.ocsigram.lite.ui.design.LocalNoticeBottomOffset
import org.ocsigram.lite.ui.common.ErrorReportSheet

@Composable
fun OcsiRoot(container: AppContainer) {
    val viewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                AuthViewModel(
                    container.authRepository,
                    container.appSettings,
                    container.analytics,
                    container.notifications,
                )
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(stateScreenKey(state)) {
        val name = when (stateScreenKey(state)) {
            "welcome" -> "welcome"
            "phone" -> "login_phone"
            "code" -> "login_code"
            "password" -> "login_password"
            "registration" -> "login_registration"
            "email" -> "login_email"
            "email_code" -> "login_email_code"
            "unsupported" -> "login_info"
            "failed" -> "login_info"
            "home" -> "home"
            else -> null
        }
        if (name != null) container.analytics.logScreen(name)
    }
    CompositionLocalProvider(LocalNoticeBottomOffset provides remember { mutableStateOf(0.dp) }) {
        OcsiRootContent(state, viewModel, container)
    }
}

@Composable
private fun OcsiRootContent(state: AuthUiState, viewModel: AuthViewModel, container: AppContainer) {
    var phone by rememberSaveable { mutableStateOf("") }
    val noticeOffset by LocalNoticeBottomOffset.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val reportToShow by container.notifications.reportToShow.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        container.notifications.notices.collectLatest { notice ->
            val message = when (val text = notice.text) {
                is NoticeText.Res -> context.getString(text.id, *text.args.toTypedArray())
                is NoticeText.Err -> text.error.userMessage(context)
            }
            val actionLabel = (notice.action?.label as? NoticeText.Res)?.let {
                context.getString(it.id, *it.args.toTypedArray())
            }
            val visuals = OcsiSnackbarVisuals(
                message = message,
                kind = notice.kind,
                hasReport = notice.report != null,
                actionLabel = actionLabel,
                duration = if (
                    notice.kind == NoticeKind.Info ||
                    notice.kind == NoticeKind.Success
                ) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            val result = snackbarHostState.showSnackbar(visuals)
            if (result == SnackbarResult.ActionPerformed) {
                notice.report?.let(container.notifications::showReport)
                    ?: notice.action?.onClick?.invoke()
            }
        }
    }
    BackHandler(
        enabled = stateScreenKey(state) in setOf("code", "password", "registration", "email", "email_code"),
    ) {
        when (state.authState) {
            is AuthState.WaitCode,
            is AuthState.WaitPassword,
            is AuthState.WaitRegistration,
            AuthState.WaitEmailAddress,
            is AuthState.WaitEmailCode -> viewModel.editPhone()
            else -> Unit
        }
    }

    OcsiPageBackground(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            val banner = connectionBanner(state.connectionState)
            if (banner != null && state.authState !is AuthState.Ready) {
                OcsiConnectionBanner(
                    message = banner,
                    modifier = Modifier.align(Alignment.TopCenter).safeDrawingPadding()
                        .padding(
                            start = 64.dp,
                            end = 64.dp,
                            top = OcsiSpace.extraLarge,
                        )
                        .widthIn(max = 352.dp),
                )
            }
            if (!state.isReady) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    OcsiLoadingIndicator()
                }
            } else {
                AnimatedContent(
                    targetState = state,
                    contentKey = { stateScreenKey(it) },
                    label = "authScreen",
                ) { shown ->
                    val key = stateScreenKey(shown)
                    when (key) {
                        "welcome" -> WelcomeScreen(onContinue = viewModel::continueWelcome)
                        "loading" -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            OcsiLoadingIndicator()
                        }
                        "phone" -> PhoneScreen(
                            state = shown,
                            phone = phone,
                            onPhoneChange = { phone = it },
                            onSubmit = viewModel::submitPhone,
                            onBack = viewModel::goBack,
                        )
                        "code" -> {
                            val waitCode = shown.authState as AuthState.WaitCode
                            val deliveryText = when (waitCode.delivery) {
                                CodeDelivery.TELEGRAM_APP -> stringResource(R.string.code_telegram)
                                CodeDelivery.SMS -> stringResource(R.string.code_sms, waitCode.phoneNumber)
                                CodeDelivery.CALL -> stringResource(R.string.code_call, waitCode.phoneNumber)
                                CodeDelivery.OTHER -> stringResource(R.string.code_other)
                            }
                            CodeScreen(
                                state = shown,
                                delivery = waitCode.delivery,
                                deliveryText = deliveryText,
                                length = waitCode.length,
                                canResend = waitCode.canResend,
                                resendWait = resendSeconds(waitCode.timeoutSeconds),
                                onSubmit = viewModel::submitCode,
                                onResend = viewModel::resendCode,
                                onEditPhone = viewModel::editPhone,
                            )
                        }
                        "password" -> {
                            val waitPassword = shown.authState as AuthState.WaitPassword
                            PasswordScreen(
                                state = shown,
                                hint = waitPassword.hint,
                                onSubmit = viewModel::submitPassword,
                                onEditPhone = viewModel::editPhone,
                            )
                        }
                        "registration" -> {
                            val registration = shown.authState as AuthState.WaitRegistration
                            RegistrationScreen(
                                state = shown,
                                termsText = registration.termsText,
                                minUserAge = registration.minUserAge,
                                onRegister = viewModel::registerUser,
                                onEditPhone = viewModel::editPhone,
                            )
                        }
                        "email" -> EmailScreen(
                            state = shown,
                            onSubmit = viewModel::submitEmail,
                            onEditPhone = viewModel::editPhone,
                        )
                        "email_code" -> {
                            val emailCode = shown.authState as AuthState.WaitEmailCode
                            EmailCodeScreen(
                                state = shown,
                                emailPattern = emailCode.emailPattern,
                                length = emailCode.length,
                                onSubmit = viewModel::submitEmailCode,
                                onResend = viewModel::resendEmailCode,
                                onEditPhone = viewModel::editPhone,
                            )
                        }
                        "unsupported" -> UnsupportedContent(viewModel)
                        "failed" -> FailedContent(shown, context, viewModel)
                        "home" -> HomeScreen(
                            chatRepository = container.chatRepository,
                            connectionState = state.connectionState,
                            appSettings = container.appSettings,
                            onLogOut = viewModel::logOut,
                            notifications = container.notifications,
                            onChatClick = {
                                container.notifications.info(R.string.chat_action_soon)
                            },
                        )
                    }
                }
            }

            OcsiSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 8.dp + noticeOffset),
            )
        }
    }
    reportToShow?.let { report ->
        ErrorReportSheet(
            report = report,
            notifications = container.notifications,
            onDismiss = container.notifications::dismissReport,
        )
    }
}

@Composable
private fun OcsiPageBackground(modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    if (isDark) {
        OcsiBackground(modifier, content)
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surface),
            content = content,
        )
    }
}

@Composable
private fun UnsupportedContent(viewModel: AuthViewModel) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        OcsiCard(modifier = Modifier.widthIn(max = 480.dp).padding(OcsiSpace.extraLarge)) {
            OcsiHeader(
                OcsiIcons.Info,
                MaterialShapes.Pentagon.toShape(),
                stringResource(R.string.unsupported_title),
                stringResource(R.string.unsupported_text),
            )
            Spacer(Modifier.height(OcsiSpace.large))
            TextButton(onClick = viewModel::editPhone) {
                Text(stringResource(R.string.change_phone))
            }
        }
    }
}

@Composable
private fun FailedContent(state: AuthUiState, context: Context, viewModel: AuthViewModel) {
    val error = (state.authState as? AuthState.Failed)?.error
    val message = error?.userMessage(context) ?: stringResource(R.string.general_error)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        OcsiCard(modifier = Modifier.widthIn(max = 480.dp).padding(OcsiSpace.extraLarge)) {
            OcsiHeader(
                OcsiIcons.Error,
                MaterialShapes.SoftBoom.toShape(),
                stringResource(R.string.failed_title),
                null,
            )
            Spacer(Modifier.height(OcsiSpace.large))
            Text(message)
            Spacer(Modifier.height(OcsiSpace.medium))
            TextButton(onClick = viewModel::retryAfterFailure) {
                Text(stringResource(R.string.retry_action))
            }
            if (error != null) {
                TextButton(onClick = { viewModel.openFailureReport(error) }) {
                    Text(stringResource(R.string.notice_open_report))
                }
            }
        }
    }
}

private fun stateScreenKey(state: AuthUiState): String = when {
    !state.isReady -> "loading"
    !state.welcomeShown &&
        (state.authState is AuthState.WaitParameters || state.authState is AuthState.WaitPhone) -> "welcome"
    state.authState is AuthState.WaitParameters ||
        state.authState is AuthState.LoggingOut ||
        state.authState is AuthState.Closed -> "loading"
    state.authState is AuthState.WaitPhone ||
        state.editingPhone -> "phone"
    state.authState is AuthState.WaitCode -> "code"
    state.authState is AuthState.WaitPassword -> "password"
    state.authState is AuthState.WaitRegistration -> "registration"
    state.authState is AuthState.WaitEmailAddress -> "email"
    state.authState is AuthState.WaitEmailCode -> "email_code"
    state.authState is AuthState.Unsupported -> "unsupported"
    state.authState is AuthState.Failed -> "failed"
    state.authState is AuthState.Ready -> "home"
    else -> "loading"
}

private fun connectionBanner(state: ConnectionState): String? = when (state) {
    ConnectionState.WaitingForNetwork -> "Нет сети"
    ConnectionState.Connecting,
    ConnectionState.ConnectingToProxy -> "Подключение…"
    ConnectionState.Updating -> "Обновление…"
    ConnectionState.Ready -> null
}

private fun resendSeconds(timeout: Int): Int = timeout.coerceAtLeast(0)
