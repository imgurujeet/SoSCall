package com.imgurujeet.soscall.data.contacts


import android.content.Context
import android.provider.ContactsContract

object ContactFetcher {

    fun fetchContacts(context: Context): List<PhoneContact> {

        val contacts = mutableListOf<PhoneContact>()

        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null, null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val phoneIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (it.moveToNext()) {
                val name = it.getString(nameIdx)
                val phone = it.getString(phoneIdx)
                contacts.add(PhoneContact(name, phone))
            }
        }

        return contacts
    }
}
