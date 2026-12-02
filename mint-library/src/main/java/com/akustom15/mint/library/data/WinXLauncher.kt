package com.akustom15.mint.library.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

/**
 * Direct Apply para Win-X Launcher (Internity Labs).
 *
 * Guía oficial: https://www.internitylabs.com/icon-pack-integration.html
 * (revisada por ellos contra el código del launcher del 30-11-2026:
 * Standard 34.4, Ultimate 12.0, Foldables 12.0).
 *
 * A diferencia de los demás launchers, Win-X muestra una confirmación encima del
 * dashboard y devuelve un resultado, así que se lanza con
 * ActivityResultContracts.StartActivityForResult desde la pantalla, no con
 * startActivity + FLAG_ACTIVITY_NEW_TASK.
 *
 * Los IDs llevan mayúsculas: hay que escribirlos exactamente así.
 */
object WinXLauncher {
    const val PACKAGE_STANDARD = "com.InternityLabs.Launcher.WinX"
    const val PACKAGE_ULTIMATE = "com.InternityLabs.Launcher.WinX.Ultimate"
    const val PACKAGE_FOLDABLES = "com.InternityLabs.Launcher.WinX.Foldables"

    const val ACTION_APPLY = "com.InternityLabs.Launcher.WinX.intent.action.APPLY_ICON_PACK"
    const val EXTRA_ICON_PACK_PACKAGE = "com.InternityLabs.Launcher.WinX.intent.extra.ICON_PACK_PACKAGE"

    private val PACKAGES = setOf(PACKAGE_STANDARD, PACKAGE_ULTIMATE, PACKAGE_FOLDABLES)

    fun isWinX(launcher: LauncherInfo): Boolean = launcher.packageName in PACKAGES

    /**
     * Intent listo para lanzar, o null si esa edición no soporta Direct Apply
     * (versión anterior a la función): en ese caso se muestran los pasos manuales.
     */
    fun buildApplyIntent(context: Context, launcherPackage: String): Intent? {
        val intent = Intent(ACTION_APPLY).setPackage(launcherPackage)
        val pm = context.packageManager
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        if (resolved == null) return null
        // El extra es el applicationId del pack, no su nombre ni una actividad.
        return intent.putExtra(EXTRA_ICON_PACK_PACKAGE, context.packageName)
    }

    /**
     * RESULT_OK = el pack quedó seleccionado (también si ya lo estaba), y Win-X
     * devuelve el package en el mismo extra. RESULT_CANCELED cubre cancelar,
     * pack inválido o fallo: la guía pide no cambiar nada en ese caso.
     */
    fun wasApplied(context: Context, resultCode: Int, data: Intent?): Boolean {
        if (resultCode != Activity.RESULT_OK) return false
        val returned = data?.getStringExtra(EXTRA_ICON_PACK_PACKAGE)
        return returned == null || returned == context.packageName
    }
}
