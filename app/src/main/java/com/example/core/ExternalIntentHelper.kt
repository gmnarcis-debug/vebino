package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import red.line.vebino.BuildConfig
import red.line.vebino.R

object ExternalIntentHelper {

    private const val SUPPORT_EMAIL_INTERNAL = "gmnarcis@gmail.com"
    const val OFFICIAL_PACKAGE_NAME = "red.line.vebino"

    // ── بازار (Cafe Bazaar) ─────────────────────────────────────────
    private const val BAZAAR_PACKAGE_NAME = "com.farsitel.bazaar"
    const val BAZAAR_APP_WEB_URL = "https://cafebazaar.ir/app/red.line.vebino"

    fun buildSupportEmailIntent(subject: String): Intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$SUPPORT_EMAIL_INTERNAL")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL_INTERNAL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }

    /** اولویت: دیپ‌لینک نظردهی → صفحه اپ → وب‌فال‌بک مرورگر */
    fun buildBazaarReviewIntents(): List<Intent> = listOf(
        // 1) صفحه اپ در بازار با تب نظرات باز
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bazaar://details?id=$OFFICIAL_PACKAGE_NAME&showComment=true"),
        ).apply { setPackage(BAZAAR_PACKAGE_NAME) },

        // 2) همان لینک بدون پکیج صریح (اگر کاربر بازار دیگری نصب دارد)
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bazaar://details?id=$OFFICIAL_PACKAGE_NAME&showComment=true"),
        ),

        // 3) صفحه اپ
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bazaar://details?id=$OFFICIAL_PACKAGE_NAME"),
        ).apply { setPackage(BAZAAR_PACKAGE_NAME) },

        // 4) دیپ‌لینک قدیمی نظردهی
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("bazaar://comment?id=$OFFICIAL_PACKAGE_NAME"),
        ).apply { setPackage(BAZAAR_PACKAGE_NAME) },

        // 5) وب‌فال‌بک مرورگر
        Intent(Intent.ACTION_VIEW, Uri.parse(BAZAAR_APP_WEB_URL)),
    )

    fun openSupportEmail(
        context: Context,
        chooserTitle: String,
        noEmailClientMessage: String,
        onError: (String) -> Unit,
    ) {
        val baseIntent = buildSupportEmailIntent("پشتیبانی وبینو | WEBINO v${BuildConfig.VERSION_NAME}")
        val launched = launchWithResolverOrDirect(context, listOf(baseIntent), wrapChooserTitle = chooserTitle)
        if (!launched) {
            onError(noEmailClientMessage)
        }
    }

    fun openBazaarReview(
        context: Context,
        noTargetMessage: String,
        onError: (String) -> Unit,
    ) {
        val launched = launchWithResolverOrDirect(context, buildBazaarReviewIntents())
        if (!launched) {
            onError(noTargetMessage)
        }
    }

    private fun launchWithResolverOrDirect(
        context: Context,
        candidates: List<Intent>,
        wrapChooserTitle: String? = null,
    ): Boolean {
        val pm = context.packageManager
        for (candidate in candidates) {
            if (candidate.resolveActivity(pm) != null) {
                val target = if (wrapChooserTitle != null) {
                    Intent.createChooser(candidate, wrapChooserTitle)
                } else {
                    candidate
                }
                target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val started = runCatching { context.startActivity(target) }.isSuccess
                if (started) return true
            }
        }
        return false
    }
}