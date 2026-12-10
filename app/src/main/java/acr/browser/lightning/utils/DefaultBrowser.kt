package acr.browser.lightning.utils

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.core.net.toUri

/**
 * Returns true if the system browser role can be requested through [RoleManager] (API 29+).
 */
@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.Q)
fun Context.canRequestBrowserRole(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
        getSystemService(RoleManager::class.java)?.isRoleAvailable(RoleManager.ROLE_BROWSER) == true

/**
 * Returns true if this app is the system's default browser.
 */
fun Context.isDefaultBrowser(): Boolean {
    if (canRequestBrowserRole()) {
        return getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_BROWSER)
    }
    val resolveInfo = packageManager.resolveActivity(
        Intent(Intent.ACTION_VIEW, "https://".toUri()),
        PackageManager.MATCH_DEFAULT_ONLY
    )
    return resolveInfo?.activityInfo?.packageName == packageName
}

/**
 * Returns an intent that lets the user make this app the default browser. On API 29+ this is the
 * system role request dialog and must be launched for a result. On older versions it opens the
 * system's default apps settings, or this app's details page if that screen is unavailable.
 */
fun Context.createDefaultBrowserIntent(): Intent {
    if (canRequestBrowserRole()) {
        return getSystemService(RoleManager::class.java)
            .createRequestRoleIntent(RoleManager.ROLE_BROWSER)
    }
    return createDefaultAppsSettingsIntent()
}

/**
 * Returns an intent that opens the system's default apps settings, or this app's details page if
 * that screen is unavailable. Useful when the role request dialog can no longer be shown, for
 * example after the user has declined it twice.
 */
fun Context.createDefaultAppsSettingsIntent(): Intent {
    val defaultApps = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
    if (defaultApps.resolveActivity(packageManager) != null) {
        return defaultApps
    }
    return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
}
