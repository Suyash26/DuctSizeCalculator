package com.techshastri.hvac.ductsizecalculator.varsity

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.ads.*
import com.techshastri.hvac.ductsizecalculator.AdRemovalViewModel
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.*
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentVarsityBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER

const val EXTRA_VARSITY_ACTIVITY =
    "com.techshastri.hvac.ductsizecalculator.varsity.EXTRA_VARSITY_ACTIVITY"

class FragmentVarsity : Fragment() {
    private lateinit var mAdView: AdView
    private var _binding: FragmentVarsityBinding? = null
    private var hideTillTimeDelay: Long = 0L
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    private var _viewModelAd: AdRemovalViewModel? = null
    private val viewModelAd
        get() = _viewModelAd!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentVarsityBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        loadSharedPrefData()

        initAdMob()

        binding.varsityVelocityMethod.setOnClickListener(View.OnClickListener {
            val intent = Intent(activity, VarsityDuctingMethod::class.java)
            intent.putExtra(EXTRA_VARSITY_ACTIVITY, VELOCITY_METHOD)
            startActivity(intent)
        })
        binding.varsityEqualFrictionMethod.setOnClickListener(View.OnClickListener {
            val intent = Intent(activity, VarsityDuctingMethod::class.java)
            intent.putExtra(EXTRA_VARSITY_ACTIVITY, EQUAL_FRICTION_METHOD)
            startActivity(intent)
        })
        binding.varsityStaticRegain.setOnClickListener(View.OnClickListener {
            val intent = Intent(activity, VarsityDuctingMethod::class.java)
            intent.putExtra(EXTRA_VARSITY_ACTIVITY, STATIC_REGAIN_METHOD)
            startActivity(intent)
        })
    }

    override fun onResume() {
        super.onResume()
        _viewModelAd = ViewModelProvider(this).get(AdRemovalViewModel::class.java)

        viewModelAd.hideTillTimeDelay.observe(this, Observer {
            loadSharedPrefData()
            initAdMob()
        })

    }

    private fun initAdMob() {
        MobileAds.initialize(activity)
        mAdView = AdView(activity)
        mAdView.adUnitId = getString(R.string.bannerId_varsity_frag)
        if (System.currentTimeMillis() > hideTillTimeDelay) {
            binding.adContainerUnitVarsity.addView(mAdView)
        } else {
            binding.adContainerUnitVarsity.removeAllViews()
        }
        loadBanner()
        mAdView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                super.onAdLoaded()
                binding.adContainerUnitVarsity.visibility = View.VISIBLE
            }

            override fun onAdFailedToLoad(p0: Int) {
                super.onAdFailedToLoad(p0)
                binding.adContainerUnitVarsity.visibility = View.GONE
            }
        }
    }

    private fun loadBanner() {
        val adRequest = AdRequest.Builder().build()
        val adWidth: Int = getAdSize()
        val adSize = AdSize(adWidth * 2 / 3, adWidth * 2 / 3)
        mAdView.adSize = adSize
        mAdView.loadAd(adRequest)


    }

    private fun getAdSize(): Int {
        val display = activity?.windowManager?.defaultDisplay
        val ourMetric: DisplayMetrics = DisplayMetrics()
        display?.getMetrics(ourMetric)

        val widthPixel = ourMetric.widthPixels
        val density = ourMetric.density
        val adWidth: Int = (widthPixel / density).toInt()

        return adWidth
        // return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity,adWidth)


    }

    private fun loadSharedPrefData() {
        val sharedPref: SharedPreferences =
            activity!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        hideTillTimeDelay = sharedPref.getLong(PREF_TIME_LONG, 0L)
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            FragmentVarsity().apply {
                arguments = Bundle().apply {

                }
            }
    }
}
