package com.techshastri.hvac.ductsizecalculator

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.reward.RewardItem
import com.google.android.gms.ads.reward.RewardedVideoAd
import com.google.android.gms.ads.reward.RewardedVideoAdListener
import com.google.android.material.button.MaterialButton
import com.techshastri.hvac.ductsizecalculator.constantsdata.PREF_NAME
import com.techshastri.hvac.ductsizecalculator.constantsdata.PREF_TIME_LONG


class PopUpDialog : DialogFragment(), RewardedVideoAdListener {


    private lateinit var builder: AlertDialog.Builder
    private lateinit var mRewardedViedo: RewardedVideoAd
    private lateinit var btAdFree: MaterialButton
    private lateinit var btProApp: MaterialButton

    private var _viewModel: AdRemovalViewModel? = null
    private val viewModel
        get() = _viewModel!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        builder = AlertDialog.Builder(activity)
        val inflater = activity?.layoutInflater
        val view = inflater?.inflate(R.layout.popup_dialog, null)
        builder.setView(view)
        builder.setTitle("Ad Removal")

        val d: AlertDialog = builder.create()
        d.show()
        d.window?.setLayout(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        /* val lp : WindowManager.LayoutParams  =  WindowManager.LayoutParams()
         lp.copyFrom(d.getWindow()?.getAttributes());
         lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
         lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
         d.getWindow()?.setAttributes(lp);*/


        _viewModel = ViewModelProvider(this).get(AdRemovalViewModel::class.java)

        btAdFree = view!!.findViewById(R.id.bt_ad_free)

        btProApp = view!!.findViewById(R.id.bt_buy_pro)

        MobileAds.initialize(activity)
        mRewardedViedo = MobileAds.getRewardedVideoAdInstance(activity)
        mRewardedViedo.rewardedVideoAdListener = this
        mRewardedViedo.loadAd(getString(R.string.rewardedVideos), AdRequest.Builder().build())




        btAdFree?.setOnClickListener(View.OnClickListener {
            // Toast.makeText(activity, "hhh", Toast.LENGTH_SHORT).show()
            creatingRewardedApp()
        })


        btProApp?.setOnClickListener(View.OnClickListener {
            //  Toast.makeText(activity, "buy pro", Toast.LENGTH_SHORT).show()
        })
        return d
    }


    private fun creatingRewardedApp() {
        if (mRewardedViedo.isLoaded) {
            mRewardedViedo.show()
            btAdFree.isEnabled = false
        } else {
            Toast.makeText(activity, "Wait for Ad to load", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRewardedVideoAdClosed() {
        mRewardedViedo.loadAd(getString(R.string.rewardedVideos), AdRequest.Builder().build())
        btAdFree.isEnabled = true

    }

    override fun onRewardedVideoAdLeftApplication() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onRewardedVideoAdLoaded() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onRewardedVideoAdOpened() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onRewardedVideoCompleted() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onRewarded(p0: RewardItem?) {
        //    Toast.makeText(activity, "Congrats ! You are rewarded", Toast.LENGTH_SHORT).show()
        val sharedPref: SharedPreferences =
            activity!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val timeDelay = System.currentTimeMillis() + 60_000
        editor.putLong(PREF_TIME_LONG, timeDelay).apply()
        viewModel.updateHideTillTimeDelay(timeDelay)
    }

    override fun onRewardedVideoStarted() {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

    override fun onRewardedVideoAdFailedToLoad(p0: Int) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }

}
