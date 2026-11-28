package com.techshastri.hvac.ductsizecalculator.varsity

//import com.techshastri.hvac.ductsizecalculator.free.LoginPage
//import com.techshastri.hvac.ductsizecalculator.BuildConfig
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentPagerAdapter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.firebase.auth.FirebaseAuth
import com.techshastri.hvac.ductsizecalculator.AdRemovalViewModel
import com.techshastri.hvac.ductsizecalculator.PopUpDialog
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.*
import com.techshastri.hvac.ductsizecalculator.databinding.ActivityVarsityDuctingMethodBinding
import com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.ViewPagerAdapter
import com.techshastri.hvac.ductsizecalculator.free.LoginPage

class VarsityDuctingMethod : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var mAdView: AdView
    private lateinit var binding: ActivityVarsityDuctingMethodBinding
    private var hideTillTimeDelay: Long = 0L
    private var _viewModelAd: AdRemovalViewModel? = null
    private val viewModelAd
        get() = _viewModelAd!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVarsityDuctingMethodBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        loadSharedPrefData()
        initAdMob()


        auth = FirebaseAuth.getInstance()

        val intent: Intent = getIntent()
        val varsityMethod = intent.getIntExtra(EXTRA_VARSITY_ACTIVITY, -1)

        setUpViewPager(varsityMethod)
        setUpTitleBar(varsityMethod)
    }

    private fun setUpViewPager(varsityMethod: Int) {
        val viewPagerAdapter =
            ViewPagerAdapter(
                supportFragmentManager,
                FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
            )
        viewPagerAdapter.addFragment(
            VelocityVarsityFragment.newInstance(varsityMethod),
            "Velocity Method"
        )
        viewPagerAdapter.addFragment(
            EqualFrictionVarsityFragment.newInstance(varsityMethod),
            "Equal Friction Method"
        )
        viewPagerAdapter.addFragment(
            StaticRegainVarsityFragment.newInstance(varsityMethod),
            "Static Regain Method"
        )
        binding.myViewPagerVarsity.adapter = viewPagerAdapter
        binding.tabLayoutVarsity.setupWithViewPager(binding.myViewPagerVarsity)

        when (varsityMethod) {
            VELOCITY_METHOD -> binding.myViewPagerVarsity.setCurrentItem(0)
            EQUAL_FRICTION_METHOD -> binding.myViewPagerVarsity.setCurrentItem(1)
            STATIC_REGAIN_METHOD -> binding.myViewPagerVarsity.setCurrentItem(2)
        }

    }

    private fun setUpTitleBar(varsityMethod: Int) {
        this.setSupportActionBar(binding.toolbarDuctingMethodVarsity)
        this.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        this.supportActionBar?.title = "Duct Design Methods"
        /*  if (varsityMethod != -1) {
              when (varsityMethod) {
                  VELOCITY_METHOD -> this.supportActionBar?.title = "Velocity Method"
                  EQUAL_FRICTION_METHOD -> this.supportActionBar?.title = "Equal Friction Method"
                  STATIC_REGAIN_METHOD -> this.supportActionBar?.title = "Static Regain Method"
              }
          }*/

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        menuInflater.inflate(R.menu.menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_share -> {
                sourceData.shareIntent(this)
                //Toast.makeText(activity, "clicked", Toast.LENGTH_SHORT).show()
                return true
            }
            R.id.menu_signing -> {
                if (auth.currentUser != null) {
                    auth.signOut()
                    startActivity(Intent(this, LoginPage::class.java))
                } else {
                    startActivity(Intent(this, LoginPage::class.java))
                }
                return true
            }

            R.id.menu_premium -> {
                val popupDialog: PopUpDialog = PopUpDialog()
                popupDialog.show(supportFragmentManager, "Popup Dialog")
                return true
            }
        }
        return false
    }

    private fun initAdMob() {
        MobileAds.initialize(this)
        mAdView = AdView(this)
        mAdView.adUnitId = getString(R.string.bannerId_methods_frag)
        if (System.currentTimeMillis() > hideTillTimeDelay) {
            binding.adContainerDuctingMethod.addView(mAdView)
        } else {
            binding.adContainerDuctingMethod.removeAllViews()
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
        val display = windowManager?.defaultDisplay
        val ourMetric: DisplayMetrics = DisplayMetrics()
        display?.getMetrics(ourMetric)

        val widthPixel = ourMetric.widthPixels
        val density = ourMetric.density
        val adWidth: Int = (widthPixel / density).toInt()

        //return adWidth
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth)


    }

    override fun onResume() {
        super.onResume()

        loadSharedPrefData()
        initAdMob()
    }

    private fun loadSharedPrefData() {
        val sharedPref: SharedPreferences =
            getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        hideTillTimeDelay = sharedPref.getLong(PREF_TIME_LONG, 0L)
    }

}
