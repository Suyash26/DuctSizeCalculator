package com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager

//import com.techshastri.hvac.ductsizecalculator.BuildConfig
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.techshastri.hvac.ductsizecalculator.AdRemovalViewModel
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.*
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentSingleDuctCalculatorBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"


/**
 * A simple [Fragment] subclass.
 * Use the [FragmentSingleDuctCalculator.newInstance] factory method to
 * create an instance of this fragment.
 */
class FragmentSingleDuctCalculator : Fragment() {
    private var _binding: FragmentSingleDuctCalculatorBinding? = null
    private lateinit var mAdView: AdView
    private var hideTillTimeDelay: Long = 0L
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    private var _viewModel: SingleDuctViewModel? = null
    private val viewModel
        get() = _viewModel!!

    private var _viewModelAd: AdRemovalViewModel? = null
    private val viewModelAd
        get() = _viewModelAd!!


    var flowRate: Float? = null
    var secondPara: Float? = null

    private var unitId: Int = BRITISH_UNITS
    private var method: Int = EQUAL_FRICTION_METHOD
    private var currrentResult: Float = 1.0F
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentSingleDuctCalculatorBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _viewModel = ViewModelProvider(this).get(SingleDuctViewModel::class.java)
        _viewModelAd = ViewModelProvider(this).get(AdRemovalViewModel::class.java)

        loadSharedPrefData()
        buttonGroupInitialization()
        onClickListenerEvents()
        initAdMob()

        binding.rectDuctInputLength.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        var side2 = getRecursiveBreadth(s.toString().toFloat())
                        withContext(Dispatchers.Main) {
                            setRecuresiveBreadth(side2)
                            binding.relInputLength.visibility = View.VISIBLE
                            getRecursiveVelocity(s.toString().toFloat(), side2)
                        }


                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            binding.rectDuctBreadth.text = ""
                            binding.rectFrictionInput.text = ""
                            binding.relInputLength.visibility = View.GONE
                        }

                    }
                }
            }
        }
        )

        viewModel.dia.observe(this, Observer { result ->
            //currrentResult = result
            binding.resultCardview.visibility = View.VISIBLE
            calculateRoundDuct(result)
            calculateRectDuct(result)
        })

        viewModel.onHintEditTextParameters(unitId, method)

        viewModel.hintSecondPara.observe(this, Observer { hint ->
            settingUpSecondParameterView(hint)
        })

        viewModel.hintFirstPara.observe(this, Observer { hint ->
            binding.firstPara.hint = hint
        })

    }

    override fun onResume() {
        super.onResume()

        loadSharedPrefData()
        initAdMob()

    }

    suspend fun getRecursiveBreadth(b: Float): Float {
        var breadth = b
        when (unitId) {
            SI_UNITS -> breadth = (b * MM_TO_INCH).toFloat()
        }

        var x2: Float = -1f
        var x1: Float
        var error: Float = 1f
        if (breadth > currrentResult) {
            x1 = Random.nextFloat() * (currrentResult - 0f)
        } else {
            x1 = Random.nextFloat() * (currrentResult * 10000f) // setting large no
        }

        var i: Int = 0
        while (x2 < 0) {
            while (abs(error) > 0.001f) {
                i = i + 1
                x2 = x1 - (
                        (
                                (1.3.pow(8) * breadth.pow(5) * x1.pow(5)) -
                                        (currrentResult.pow(8) * x1.pow(2)) -
                                        (2 * breadth * currrentResult.pow(8) * x1) -
                                        (breadth.pow(2) * currrentResult.pow(8))
                                )
                                /
                                ((1.3.pow(8) * breadth.pow(5) * x1.pow(4) * 5) -
                                        (currrentResult.pow(8) * 2 * x1.pow(1)) -
                                        (2 * breadth * currrentResult.pow(8)
                                                )
                                        )
                        ).toFloat()
                error = x2 - x1
                x1 = x2
            }
        }

        when (unitId) {
            SI_UNITS -> return (x1 * INCH_TO_MM).toFloat()
            else -> return x1
        }
    }

    suspend fun setRecuresiveBreadth(breadth: Float) {
        binding.rectDuctBreadth.text =
            String.format("%.2f", breadth)
    }

    suspend fun getRecursiveVelocity(side1: Float, side2: Float) {

        when (unitId) {
            BRITISH_UNITS -> {
                when (method) {
                    EQUAL_FRICTION_METHOD -> binding.rectFrictionInput.text =
                        String.format("%.3f", (144f * getFirstParameter()) / (side1 * side2))

                    VELOCITY_METHOD -> binding.rectFrictionInput.text = String.format(
                        "%.3f", (0.109136 * getFirstParameter().pow(1.9f) / currrentResult.pow(
                            5.02f
                        ))
                    )
                }
            }
            SI_UNITS -> {
                when (method) {
                    EQUAL_FRICTION_METHOD -> binding.rectFrictionInput.text = String.format(
                        "%.3f",
                        ((getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3000f) / (side1 * side2)).toFloat()
                    )

                    VELOCITY_METHOD -> binding.rectFrictionInput.text = String.format(
                        "%.3f", (0.109136 * getFirstParameter().pow(1.9f) / currrentResult.pow(
                            5.02f
                        ) * InchPerHundFeet_TO_MmPerHundMtr)
                    ) // result in british units
                }
            }
        }
    }

    private fun buttonGroupInitialization() {
        binding.buttonGroup.isSelectionRequired = true
        binding.buttonGroup.check(binding.buttonBritishUnit.id)
        binding.btRadioSecondparameter.check(binding.rbFrictionMethod.id) //default setting
    }

    private fun onClickListenerEvents() {

        binding.btGo.setOnClickListener(View.OnClickListener {
            if (!validateFirstParameter() || !validateSecondParameter()) return@OnClickListener
            viewModel.onGoButtonClick(
                flowRate!!,
                secondPara!!,
                method,
                unitId
            )  //update mutable live data fields

            binding.rectDuctInputLength.editText?.setText("")
            binding.rectDuctBreadth.setText("")
        })

        binding.buttonBritishUnit.setOnClickListener(View.OnClickListener {
            unitId = BRITISH_UNITS
            binding.buttonGroup.check(binding.buttonBritishUnit.id)
            binding.roundDuctUnitLabel.setText("inch")
            binding.rectDuctUnitLabel.setText("Dimension (L x W) in inch")
            binding.rectDuctAspectRatio.setText("Dimension (L x W) in inch")
            when (method) {
                EQUAL_FRICTION_METHOD -> {
                    binding.roundDuctFriction.setText("Velocity")
                    binding.roundDuctFrictionLabel.setText("fpm")
                    //binding.rectDuctFrictionLabel.setText("Velocity in fpm")

                    binding.inputDuctFrictionLabel.setText("Velocity")
                    binding.inputDuctFrictionUnit.setText("fpm")
                }
                VELOCITY_METHOD -> {
                    binding.roundDuctFriction.setText("Friction Loss")
                    binding.roundDuctFrictionLabel.setText("inch wg / 100 ft")
                    //binding.rectDuctFrictionLabel.setText("Friction loss")

                    binding.inputDuctFrictionLabel.setText("Friction Loss")
                    binding.inputDuctFrictionUnit.setText("inch wg / 100 ft")
                }
            }
            binding.rectDuctInputLength.hint = "Length in inches"
            binding.resultCardview.visibility = View.GONE
            binding.rectDuctInputLength.editText?.setText("")
            viewModel.onHintEditTextParameters(unitId, method)
            clearEditTextData()
        })

        binding.buttonSiUnit.setOnClickListener(View.OnClickListener {
            unitId = SI_UNITS
            binding.buttonGroup.check(binding.buttonSiUnit.id)
            binding.roundDuctUnitLabel.setText("mm")
            binding.rectDuctUnitLabel.setText("Dimension (L x W) in mm")
            binding.rectDuctAspectRatio.setText("Dimension (L x W) in mm")
            when (method) {
                EQUAL_FRICTION_METHOD -> {
                    binding.roundDuctFriction.setText("Velocity")
                    binding.roundDuctFrictionLabel.setText("m/s")
                    //binding.rectDuctFrictionLabel.setText("Velocity in m/s")

                    binding.inputDuctFrictionLabel.setText("Velocity")
                    binding.inputDuctFrictionUnit.setText("m/s")
                }
                VELOCITY_METHOD -> {
                    binding.roundDuctFriction.setText("Friction Loss")
                    binding.roundDuctFrictionLabel.setText("mm wg / 100 m")
                    //binding.rectDuctFrictionLabel.setText("Friction loss")

                    binding.inputDuctFrictionLabel.setText("Friction Loss")
                    binding.inputDuctFrictionUnit.setText("mm wg / 100 m")
                }
            }
            binding.rectDuctInputLength.hint = "Length in mm"
            binding.resultCardview.visibility = View.GONE
            binding.rectDuctInputLength.editText?.setText("")
            viewModel.onHintEditTextParameters(unitId, method)

            clearEditTextData()
        })

        binding.btRadioSecondparameter.setOnCheckedChangeListener { group, checkedId ->
            when (checkedId) {
                binding.rbFrictionMethod.id -> {
                    method = EQUAL_FRICTION_METHOD
                    viewModel.onHintEditTextParameters(unitId, method)
                    //LiveData has been used for hints values
                    binding.resultCardview.visibility = View.GONE
                    when (unitId) {
                        BRITISH_UNITS -> {
                            binding.roundDuctFriction.setText("Velocity")
                            binding.roundDuctFrictionLabel.setText("fpm")
                            //binding.rectDuctFrictionLabel.setText("Velocity in fpm")

                            binding.inputDuctFrictionLabel.setText("Velocity")
                            binding.inputDuctFrictionUnit.setText("fpm")
                        }
                        SI_UNITS -> {
                            binding.roundDuctFriction.setText("Velocity")
                            binding.roundDuctFrictionLabel.setText("m/s")
                            // binding.rectDuctFrictionLabel.setText("Velocity in m/s")

                            binding.inputDuctFrictionLabel.setText("Velocity")
                            binding.inputDuctFrictionUnit.setText("m/s")
                        }
                    }
                    binding.rectDuctInputLength.editText?.setText("")
                    clearEditTextData()
                }
                binding.rbVelocityMethod.id -> {
                    method = VELOCITY_METHOD
                    viewModel.onHintEditTextParameters(unitId, method)
                    //LiveData has been used for hints values
                    when (unitId) {
                        BRITISH_UNITS -> {
                            binding.roundDuctFriction.setText("Friction Loss")
                            binding.roundDuctFrictionLabel.setText("inch wg / 100 ft")
                            // binding.rectDuctFrictionLabel.setText("Rectangular Duct Friction loss")

                            binding.inputDuctFrictionLabel.setText("Friction Loss")
                            binding.inputDuctFrictionUnit.setText("inch wg / 100 ft")
                        }
                        SI_UNITS -> {
                            binding.roundDuctFriction.setText("Friction Loss")
                            binding.roundDuctFrictionLabel.setText("mm wg / 100 m")
                            //binding.rectDuctFrictionLabel.setText("Rectangular Duct Friction loss")

                            binding.inputDuctFrictionLabel.setText("Friction Loss")
                            binding.inputDuctFrictionUnit.setText("mm wg / 100 m")
                        }
                    }
                    binding.resultCardview.visibility = View.GONE
                    binding.rectDuctInputLength.editText?.setText("")
                    clearEditTextData()
                }
            }
        }
    }

    private fun calculateRoundDuct(result: Float) {
        var dia: Float = getResultAsPerUnitSelection(result)
        binding.roundDuctSize.text = String.format("%.2f", dia)
    }

    private fun calculateRectDuct(result: Float) {

        currrentResult = result
        var dia: Float = getResultAsPerUnitSelection(result)
        var length = FloatArray(4)
        var breadth = FloatArray(4)
        var j: Int
        for (i in 0..3) {
            j = i + 1
            breadth[i] = (dia / 1.3F) * ((1 + j).toFloat().pow(0.25F) / (j).toFloat().pow(0.625F))
            length[i] = breadth[i] * (j).toFloat()
        }
        binding.rectLength1.text = String.format("%.1f", length[0])
        binding.rectLength2.text = String.format("%.1f", length[1])
        binding.rectLength3.text = String.format("%.1f", length[2])
        binding.rectLength4.text = String.format("%.1f", length[3])

        binding.rectBreadth1.text = String.format("%.1f", breadth[0])
        binding.rectBreadth2.text = String.format("%.1f", breadth[1])
        binding.rectBreadth3.text = String.format("%.1f", breadth[2])
        binding.rectBreadth4.text = String.format("%.1f", breadth[3])

        // Calculating additional parameters
        when (unitId) {
            BRITISH_UNITS -> {
                when (method) {
                    EQUAL_FRICTION_METHOD -> {
                        binding.roundDuctFrictionValue.text =
                            String.format(
                                "%.3f",
                                (576f / 3.14f * getFirstParameter()) / (dia.pow(2f))
                            )

                        binding.rectFriction1.text =
                            String.format(
                                "%.3f",
                                (144 * getFirstParameter()) / (breadth[0] * length[0])
                            )
                        binding.rectFriction2.text =
                            String.format(
                                "%.3f",
                                (144 * getFirstParameter()) / (breadth[1] * length[1])
                            )
                        binding.rectFriction3.text =
                            String.format(
                                "%.3f",
                                (144 * getFirstParameter()) / (breadth[2] * length[2])
                            )
                        binding.rectFriction4.text =
                            String.format(
                                "%.3f",
                                (144 * getFirstParameter()) / (breadth[3] * length[3])
                            )
                    }
                    VELOCITY_METHOD -> {
                        binding.roundDuctFrictionValue.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / dia.pow(5.02f))
                            )

                        binding.rectFriction1.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / dia.pow(5.02f))
                            )
                        binding.rectFriction2.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / dia.pow(5.02f))
                            )
                        binding.rectFriction3.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / dia.pow(5.02f))
                            )
                        binding.rectFriction4.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / dia.pow(5.02f))
                            )
                    }
                }
            }
            SI_UNITS -> {
                when (method) {
                    EQUAL_FRICTION_METHOD -> {

                        /*Toast.makeText(
                            activity,
                            ((getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3600f) / (breadth[0] * length[0])).toString(),
                            Toast.LENGTH_LONG
                        ).show()*/
                        //  println("Hello cfm ${getFirstParameter() * CFM_TO_M3HR / 3600f} sides ${breadth[0]} ${length[0]}")

                        binding.roundDuctFrictionValue.text =
                            String.format(
                                "%.3f",
                                (576f / 3.14f * getFirstParameter()) / (result.pow(2f)) * FPM_TO_MS
                            )

                        binding.rectFriction1.text =
                            String.format(
                                "%.3f",
                                (getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3600f) / (breadth[0] * length[0])
                            )

                        binding.rectFriction2.text =
                            String.format(
                                "%.3f",
                                (getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3600f) / (breadth[1] * length[1])
                            )
                        binding.rectFriction3.text =
                            String.format(
                                "%.3f",
                                (getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3600f) / (breadth[2] * length[2])
                            )
                        binding.rectFriction4.text =
                            String.format(
                                "%.3f",
                                (getFirstParameter() * CFM_TO_M3HR * 10f.pow(6) / 3000f) / (breadth[3] * length[3])
                            )

                    }
                    VELOCITY_METHOD -> {
                        binding.roundDuctFrictionValue.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / result.pow(5.02f) * InchPerHundFeet_TO_MmPerHundMtr)  // result in british units
                            )
                        binding.rectFriction1.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / result.pow(5.02f) * InchPerHundFeet_TO_MmPerHundMtr)  // result in british units
                            )
                        binding.rectFriction2.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / result.pow(5.02f) * InchPerHundFeet_TO_MmPerHundMtr)  // result in british units
                            )
                        binding.rectFriction3.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / result.pow(5.02f) * InchPerHundFeet_TO_MmPerHundMtr)  // result in british units
                            )
                        binding.rectFriction4.text =
                            String.format(
                                "%.3f",
                                (0.109136 * getFirstParameter().pow(1.9f) / result.pow(5.02f) * InchPerHundFeet_TO_MmPerHundMtr)  // result in british units
                            )
                    }
                }
            }
        }


    }

    private fun settingUpSecondParameterView(hint: String) {
        binding.secondParameter.hint = hint
    }

    private fun getResultAsPerUnitSelection(result: Float): Float {
        when (unitId) {
            BRITISH_UNITS -> {
                return result
            }
            SI_UNITS -> {
                return (result * INCH_TO_MM).toFloat()
            }
            else -> {
                return result
            }
        }
    }

    private fun validateFirstParameter(): Boolean {

        if (binding.firstPara.editText?.text.toString().trim().isEmpty()) {
            binding.firstPara.error = "Field can't be empty!"
            return false
        } else {
            binding.firstPara.error = null
            flowRate = getFirstParameter() // flow rate will be in British Unit
            //flowRate = binding.firstPara.editText?.text.toString().trim().toFloat()
            return true
        }
    }

    private fun validateSecondParameter(): Boolean {

        if (binding.secondParameter.editText?.text.toString().trim().isEmpty()) {
            binding.secondParameter.error = "Field can't be empty!"
            return false
        } else {
            binding.secondParameter.error = null
            secondPara = getSecondParameter() // Second Parameter will be British Unit
            //secondPara = binding.secondParameter.editText?.text.toString().trim().toFloat()
            return true
        }

    }

    private fun getFirstParameter(): Float {
        // Always return in British Units
        when (unitId) {
            BRITISH_UNITS -> {
                return binding.firstPara.editText?.text.toString().trim().toFloat()
            }
            SI_UNITS -> {
                return (binding.firstPara.editText?.text.toString().trim().toFloat() * M3HR_TO_CFM).toFloat()
            }
            else -> {
                return binding.firstPara.editText?.text.toString().trim().toFloat() //m3/hr to cfm
            }
        }
    }

    private fun getSecondParameter(): Float {
        // always return in British Unit
        when (method) {
            EQUAL_FRICTION_METHOD -> {
                when (unitId) {
                    BRITISH_UNITS -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat()
                    SI_UNITS -> return (binding.secondParameter.editText?.text.toString().trim().toFloat() * MmPerHundMtr_TO_InchPerHundFeet).toFloat()
                    else -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat() //m3/hr to cfm
                }
            }
            VELOCITY_METHOD -> {
                when (unitId) {
                    BRITISH_UNITS -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat()
                    SI_UNITS -> return (binding.secondParameter.editText?.text.toString().trim().toFloat() * MS_TO_FPM).toFloat()
                    else -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat() //m3/hr to cfm
                }
            }
            else -> {
                when (unitId) {
                    BRITISH_UNITS -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat()
                    SI_UNITS -> return (binding.secondParameter.editText?.text.toString().trim().toFloat() * 3.28 * 25.4).toFloat()
                    else -> return binding.secondParameter.editText?.text.toString().trim()
                        .toFloat() //m3/hr to cfm
                }
            }
        }

    }

    private fun clearEditTextData() {
        binding.firstPara.editText?.text = null
        binding.secondParameter.editText?.text = null
    }

    // For free version
    private fun initAdMob() {
        MobileAds.initialize(activity)
        mAdView = AdView(activity)
        mAdView.adUnitId = getString(R.string.bannerId_sample)
        //  Toast.makeText(activity,System.currentTimeMillis().toString(),Toast.LENGTH_SHORT).show()
        // Toast.makeText(activity,hideTillTimeDelay.toString(),Toast.LENGTH_SHORT).show()
        if (System.currentTimeMillis() > hideTillTimeDelay) {
            binding.adContainerSingleDuctCalculator.addView(mAdView)
        } else {
            //Toast.makeText(activity,"llll",Toast.LENGTH_SHORT).show()
            binding.adContainerSingleDuctCalculator.removeAllViews()
        }

        loadBanner()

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
        //return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity,adWidth)


    }

    private fun loadSharedPrefData() {
        val sharedPref: SharedPreferences =
            activity!!.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        hideTillTimeDelay = sharedPref.getLong(PREF_TIME_LONG, 0L)
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment FragmentSingleDuctCalculator.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            FragmentSingleDuctCalculator().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
