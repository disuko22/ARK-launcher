package org.arkikeskus.launcher.model

import android.content.ComponentName
import android.os.UserHandle

/**
 * A launchable application entry, as surfaced by [android.content.pm.LauncherApps].
 * Carries the [UserHandle] so apps in work/private profiles can be launched correctly.
 */
data class AppItem(
    val packageName: String,
    val className: String,
    val user: UserHandle,
    val userSerial: Long,
    val label: String,
    val isHidden: Boolean = false,
    /** The icon the user picked for this app in place of its own, or null (see [CustomIcon]). */
    val customIcon: CustomIcon? = null,
    /**
     * Which copy of the app this is on the home layout. 0 is the app itself; 1, 2, … are extra icons of the
     * same app placed on the home screen ([slotKey] tells them apart). Everything that belongs to the app —
     * its label, icon, badge, hidden state — still goes through [key], which is the same for every copy.
     */
    val instance: Int = 0,
) {
    val componentName: ComponentName get() = ComponentName(packageName, className)

    /** Stable identity for list keys and icon cache keys (unique across user profiles). */
    val key: String get() = "$packageName/$className/$userSerial"

    /** Identity of this icon on the home layout: [key] for the app itself, [key] + "#n" for its n-th copy. */
    val slotKey: String get() = if (instance == 0) key else "$key#$instance"

    /** Package-level identity (per profile) used to match notification badges. */
    val badgeKey: String get() = "$packageName/$userSerial"
}
