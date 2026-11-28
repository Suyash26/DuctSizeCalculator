package com.techshastri.hvac.ductsizecalculator.constantsdata

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat.startActivity

const val BRITISH_UNITS: Int = 1
const val SI_UNITS: Int = 2
const val CUSTOM_UNITS: Int = 3

const val EQUAL_FRICTION_METHOD = 11
const val VELOCITY_METHOD = 12
const val STATIC_REGAIN_METHOD = 13

const val MM_TO_INCH : Double = 1/25.4
const val INCH_TO_MM : Double = 25.4

const val FPM_TO_MS : Double = 0.00508
const val MS_TO_FPM : Double = 196.85

const val CFM_TO_M3HR : Double = 1.699
const val M3HR_TO_CFM : Double = 0.5885

const val M_TO_FT : Double = 3.28
const val FT_TO_M : Double = 1/3.28

const val InchPerHundFeet_TO_MmPerHundMtr = 25.4 * 3.28
const val MmPerHundMtr_TO_InchPerHundFeet = 1 / (25.4 * 3.28)

const val LENGTH_UNIT = 51
const val AREA_UNIT = 52
const val VOLUME_UNIT = 53

const val FLOW_UNIT = 54
const val SPEED_UNIT = 55
const val FRICTION_UNIT = 56

const val PRESSURE_UNIT = 57
const val TEMP_UNIT = 58
const val WEIGHT_UNIT = 59

const val PREF_NAME = "com.techshastri.hvac.ductsizecalculator.PREF_NAME"
const val PREF_TIME_LONG = "com.techshastri.hvac.ductsizecalculator.PREF_TIME_LONG"

class sourceData{
    companion object{
        fun shareIntent(ctx:Context){
            val sharingIntent = Intent(Intent.ACTION_SEND)
            val appPackageName: String = ctx!!.applicationContext!!.packageName
            var strAppLink: String
            try {
                strAppLink = "http://play.google.com/store/apps/details?id=" + appPackageName
            } catch (e: Exception) {
                strAppLink = "http://play.google.com/store/apps/details?id=" + appPackageName
            }
            sharingIntent.setType("text/plain")
            var shareBody: String = "Designing HVAC ducting is not faster!\n" +
                    "Select the suitable duct size form the available options. To know more, download Duct Size Calculator." +
                    "\n\n" + strAppLink
            val shareSubject: String = "Duct Size Calculator"
            sharingIntent.putExtra(Intent.EXTRA_SUBJECT,shareSubject)
            sharingIntent.putExtra(Intent.EXTRA_TEXT,shareBody)
            ctx.startActivity(Intent.createChooser(sharingIntent,"share using"))

        }
    }
}


