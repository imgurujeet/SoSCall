package com.imgurujeet.soscall.data.contacts

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object EmergencyContactsStorage {

    private const val PREF_NAME = "sos_contacts_storage"
    private const val KEY_CONTACTS = "emergency_contacts"

    private val gson = Gson()

    fun save(context: Context, list: List<PhoneContact?>) {
        val json = gson.toJson(list)
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CONTACTS, json).apply()
    }

    fun load(context: Context): List<PhoneContact?> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_CONTACTS, null) ?: return List(5) { null }

        val type = object : TypeToken<List<PhoneContact?>>() {}.type
        return gson.fromJson(json, type)
    }
}
