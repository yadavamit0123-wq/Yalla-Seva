package com.yallaseva.utils

import android.content.Context
import android.location.Address
import android.location.Geocoder
import java.io.IOException
import java.util.Locale

class LocationHelper(private val context: Context) {

    fun getAddressFromLocation(latitude: Double, longitude: Double): String {
        val geocoder = Geocoder(context, Locale.getDefault())
        var addressText = ""

        try {
            val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val sb = StringBuilder()

                for (i in 0 until address.maxAddressLineIndex) {
                    sb.append(address.getAddressLine(i)).append("\n")
                }

                sb.append(address.locality).append(", ")
                sb.append(address.postalCode).append(", ")
                sb.append(address.countryName)
                addressText = sb.toString()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }

        return addressText
    }
}
