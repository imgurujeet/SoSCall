package com.imgurujeet.soscall.data.contacts

import android.content.Context

class PhoneContactRepository {

    fun getDeviceContacts(context: Context): List<PhoneContact?> {
        return ContactFetcher.fetchContacts(context)
    }

    fun getEmergencyContacts(context: Context): List<PhoneContact?> {
        return EmergencyContactsStorage.load(context)
    }

    fun saveEmergencyContacts(context: Context, list: List<PhoneContact?>) {
        EmergencyContactsStorage.save(context, list)
    }
}
