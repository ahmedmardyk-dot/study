package com.study.reminder

import android.content.Context

object Messages {
    private const val PREFS = "study_prefs"
    private const val KEY = "messages"

    val defaults = listOf(
        "سيب التليفون وذاكر! 📚",
        "قوم ذاكر يا علق! 😤",
        "المستقبل مش هيذاكر لنفسه، قوم! 💪",
        "كل دقيقة على الموبايل دقيقة ضايعة من حلمك. ذاكر!"
    )

    fun load(ctx: Context): List<String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        val list = raw?.split("\n")?.map { it.trim() }?.filter { it.isNotEmpty() }
        return if (list.isNullOrEmpty()) defaults else list
    }

    fun save(ctx: Context, text: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, text).apply()
    }

    fun random(ctx: Context): String = load(ctx).random()
}
