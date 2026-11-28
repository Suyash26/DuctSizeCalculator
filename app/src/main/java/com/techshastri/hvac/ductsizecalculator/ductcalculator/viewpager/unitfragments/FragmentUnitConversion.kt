package com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.unitfragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.techshastri.hvac.ductsizecalculator.AdRemovalViewModel
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.*
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentMultipleDuctCalculatorBinding

class FragmentUnitConversion : Fragment() {
    private lateinit var mAdView: AdView
    private var _binding: FragmentMultipleDuctCalculatorBinding? = null
    private var hideTillTimeDelay: Long = 0L
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    private var _viewModelAd: AdRemovalViewModel? = null
    private val viewModelAd
        get() = _viewModelAd!!

    private var buttonGroupId: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMultipleDuctCalculatorBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadSharedPrefData()
        initAdMob()
        settingUpToggleButtonGroups()
        onClickListeners()
        childFragmentManager.beginTransaction().replace(
            binding.fragmentContainer.id,
            FragmentUnitConversionData.newInstance(LENGTH_UNIT),
            FragmentUnitConversionData::class.java.simpleName + "Length"
        ).commit()

    }

    override fun onResume() {
        super.onResume()

        loadSharedPrefData()
        initAdMob()
    }

    private fun settingUpToggleButtonGroups() {
        binding.buttonGroupUnits1.check(binding.buttonLength.id)
        binding.buttonGroupUnits2.clearChecked()
        binding.buttonGroupUnits3.clearChecked()
        buttonGroupId = 1
    }

    private fun onClickListeners() {
        binding.buttonLength.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 1
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(LENGTH_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "Length"
            ).commit()

        })

        binding.buttonArea.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 1
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(AREA_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "Area"
            ).commit()
        })

        binding.buttonVolume.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 1
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(VOLUME_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "Volume"
            ).commit()
        })

        binding.buttonFlowrate.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits1.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 2
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(FLOW_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "FLOW"
            ).commit()
        })
        binding.buttonSpeed.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits1.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 2
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(SPEED_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "SPEED"
            ).commit()
        })
        binding.buttonFriction.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits1.clearChecked()
            binding.buttonGroupUnits3.clearChecked()
            buttonGroupId = 2
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(FRICTION_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "FRICTION"
            ).commit()
        })

        binding.buttonPressure.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits1.clearChecked()
            buttonGroupId = 3
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(PRESSURE_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "PRESSURE"
            ).commit()
        })
        binding.buttonTemp.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits1.clearChecked()
            buttonGroupId = 3
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(TEMP_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "TEMP"
            ).commit()
        })
        binding.buttonWeight.setOnClickListener(View.OnClickListener {
            binding.buttonGroupUnits2.clearChecked()
            binding.buttonGroupUnits1.clearChecked()
            buttonGroupId = 3
            childFragmentManager.beginTransaction().replace(
                binding.fragmentContainer.id,
                FragmentUnitConversionData.newInstance(WEIGHT_UNIT),
                FragmentUnitConversionData.javaClass.simpleName + "WEIGHT"
            ).commit()
        })


    }

    // For free version

    private fun initAdMob() {
        MobileAds.initialize(activity)
        mAdView = AdView(activity)
        mAdView.adUnitId = getString(R.string.bannerId_unitConverter)
        if (System.currentTimeMillis() > hideTillTimeDelay) {
            binding.adContainerUnitConverter.addView(mAdView)
        } else {
            binding.adContainerUnitConverter.removeAllViews()
        }
        loadBanner()
    }

    private fun loadBanner() {
        val adRequest = AdRequest.Builder().build()
        val adSize: AdSize = getAdSize()
        //   val adSize = AdSize(adWidth * 2 / 3, adWidth * 2 / 3)
        mAdView.adSize = adSize
        mAdView.loadAd(adRequest)
    }

    private fun getAdSize(): AdSize {
        val display = activity?.windowManager?.defaultDisplay
        val ourMetric: DisplayMetrics = DisplayMetrics()
        display?.getMetrics(ourMetric)

        val widthPixel = ourMetric.widthPixels
        val density = ourMetric.density
        val adWidth: Int = (widthPixel / density).toInt()

        //return adWidth
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)


    }

    private fun loadSharedPrefData() {
        val sharedPref: SharedPreferences =
            activity!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        hideTillTimeDelay = sharedPref.getLong(PREF_TIME_LONG, 0L)
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


}
