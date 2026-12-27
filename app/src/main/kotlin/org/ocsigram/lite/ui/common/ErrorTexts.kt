package org.ocsigram.lite.ui.common

import android.content.Context
import org.ocsigram.lite.R
import org.ocsigram.lite.common.AppError

fun AppError.userMessage(context: Context): String = when (this) {
    AppError.Offline -> context.getString(R.string.offline)
    is AppError.FloodWait -> context.getString(R.string.flood_wait, seconds)
    AppError.TooManyRequests -> context.getString(R.string.flood_wait, 60)
    AppError.InvalidPhoneNumber -> context.getString(R.string.invalid_phone)
    AppError.PhoneBanned -> context.getString(R.string.phone_banned)
    AppError.InvalidCode -> context.getString(R.string.invalid_code)
    AppError.InvalidPassword -> context.getString(R.string.invalid_password)
    AppError.InvalidEmail -> context.getString(R.string.invalid_email)
    AppError.InvalidName -> context.getString(R.string.invalid_name)
    AppError.CodeExpired -> context.getString(R.string.code_expired)
    AppError.Unauthorized -> context.getString(R.string.general_error)
    is AppError.Server -> context.getString(R.string.server_error)
    AppError.TdlibNotReady -> context.getString(R.string.tdlib_not_ready)
    AppError.Cancelled -> context.getString(R.string.general_error)
    is AppError.PinLimit -> context.getString(R.string.pin_limit, max)
    is AppError.MissingConfig -> context.getString(R.string.missing_config, name)
    is AppError.LibraryLoad -> context.getString(R.string.library_load_error)
    is AppError.Unknown -> if (message == "logout_failed") {
        context.getString(R.string.logout_failed)
    } else {
        context.getString(R.string.general_error)
    }
}
