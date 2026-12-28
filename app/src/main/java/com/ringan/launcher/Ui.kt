package com.ringan.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun alertBuilder(ctx: Context): AlertDialog.Builder =
    AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)

/** Dialog input nama (dipakai untuk membuat / mengganti nama koleksi). */
fun askName(ctx: Context, title: String, initial: String, hint: String = "Nama koleksi", onOk: (String) -> Unit) {
    val input = EditText(ctx).apply {
        setText(initial)
        this.hint = hint
        isSingleLine = true
        setSelection(text.length)
    }
    val wrap = FrameLayout(ctx).apply {
        setPadding(ctx.dp(20), ctx.dp(8), ctx.dp(20), 0)
        addView(input, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
    alertBuilder(ctx).setTitle(title).setView(wrap)
        .setPositiveButton("OK") { _, _ ->
            val n = input.text.toString().trim()
            if (n.isNotEmpty()) onOk(n) else ctx.toast("Nama tidak boleh kosong")
        }
        .setNegativeButton("Batal", null)
        .show()
}

fun openApp(ctx: Context, app: AppEntry) {
    try {
        val i = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.pkg, app.activity))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        ctx.startActivity(i)
    } catch (e: Exception) {
        ctx.toast("Tidak bisa membuka ${app.label}")
    }
}

/** Intent uninstall bawaan sistem untuk satu paket. */
fun uninstallIntent(pkg: String): Intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg"))

/** Konfirmasi lalu buka layar uninstall sistem untuk satu aplikasi. */
fun confirmUninstall(activity: Activity, app: AppEntry) {
    alertBuilder(activity)
        .setTitle("Uninstall ${app.label}?")
        .setMessage("Aplikasi ini akan dihapus dari HP.")
        .setPositiveButton("Uninstall") { _, _ ->
            try {
                activity.startActivity(uninstallIntent(app.pkg))
            } catch (e: Exception) {
                activity.toast("Tidak bisa membuka layar uninstall sistem")
            }
        }
        .setNegativeButton("Batal", null)
        .show()
}

fun openAppInfo(ctx: Context, app: AppEntry) {
    try {
        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + app.pkg))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    } catch (e: Exception) {
        ctx.toast("Tidak bisa membuka info aplikasi")
    }
}

/** Minta sistem menjadikan aplikasi ini launcher default. */
fun requestDefaultLauncher(activity: Activity) {
    try {
        if (Build.VERSION.SDK_INT >= 29) {
            val rm = activity.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                activity.startActivity(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
    } catch (e: Exception) {
        try {
            activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (e2: Exception) {
            activity.toast("Buka Setelan → Aplikasi → Aplikasi default → Aplikasi Home")
        }
    }
}
