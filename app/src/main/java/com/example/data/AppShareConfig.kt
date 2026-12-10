package com.example.data

import android.content.Context
import android.content.Intent

object AppShareConfig {
    const val SHARED_APP_URL =
        "https://ais-pre-4zizwvh7qsngueqs73hxci-319674882038.europe-west1.run.app"

    fun shareInvite(context: Context, language: AppLanguage): Boolean {
        val copy = localizedCopy(language)
        val shareText = copy.inviteShareMessage(SHARED_APP_URL)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, copy.appTitle)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            val chooser = Intent.createChooser(intent, copy.inviteFriendLabel).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
