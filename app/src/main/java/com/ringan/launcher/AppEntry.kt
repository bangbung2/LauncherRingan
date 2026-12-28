package com.ringan.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Satu aplikasi yang bisa diluncurkan (satu entri per paket). */
data class AppEntry(
    val pkg: String,
    val activity: String,
    val label: String,
    val firstInstall: Long
) {
    val labelLower: String = label.lowercase()
}

object AppLoader {

    @Suppress("DEPRECATION")
    fun load(context: Context): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            emptyList()
        }
        val self = context.packageName
        val seen = HashSet<String>()
        val out = ArrayList<AppEntry>(resolved.size)
        for (ri in resolved) {
            val ai = ri.activityInfo ?: continue
            val pkg = ai.packageName ?: continue
            if (pkg == self) continue
            if (!seen.add(pkg)) continue
            val label = try {
                ri.loadLabel(pm).toString().trim().ifEmpty { pkg }
            } catch (e: Exception) {
                pkg
            }
            val install = try {
                pm.getPackageInfo(pkg, 0).firstInstallTime
            } catch (e: Exception) {
                0L
            }
            out.add(AppEntry(pkg, ai.name, label, install))
        }
        return out
    }
}
