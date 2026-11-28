package com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.unitfragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.*
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentUnitConversionDataBinding
import kotlinx.android.synthetic.main.fragment_unit_conversion_data.*
import kotlin.math.pow

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
private const val ARG_PARAM_UNIT = "param_unit"

class FragmentUnitConversionData : Fragment() {

    private var _binding: FragmentUnitConversionDataBinding? = null
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private var param_unit: Int = LENGTH_UNIT
    private var conversionFactor: Array<Array<Float>> = arrayOf()
    private var resultArray = arrayListOf<Float>()
    private var spinner_position: Int = 0
    private var spinnerStringArray: Array<String>? = null
    private var inputUnitValueVar: Float = 1F

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            //param1 = it.getString(ARG_PARAM1)
            //param2 = it.getString(ARG_PARAM2)
            param_unit = it.getInt(ARG_PARAM_UNIT)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentUnitConversionDataBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinner_position = populateSpinner(param_unit)
        initMemberVariables()
        resultArray = initResultValue()
        initRecyclerview()



        binding.spinnerUnitConversion.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {

                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    spinner_position = position
                    resultArray = initResultValue()
                    initRecyclerview()

                }

            }

        binding.inputUnitValue.editText?.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                try {
                    inputUnitValueVar = s.toString().toFloat()
                } catch (e: Exception) {
                    inputUnitValueVar = 0F
                //    binding.inputUnitValue.editText?.setText("0")

                }

                resultArray = initResultValue()
                initRecyclerview()


            }

        })

    }


    private fun populateSpinner(param_unit: Int): Int {
        var spinnerArray: Int = R.array.length
        var position: Int = 0
        when (param_unit) {
            LENGTH_UNIT -> {
                spinnerArray = R.array.length
                position = 4
            }
            AREA_UNIT -> {
                spinnerArray = R.array.area
                position = 4
            }
            VOLUME_UNIT -> {
                spinnerArray = R.array.volume
                position = 4
            }
            FLOW_UNIT -> {
                spinnerArray = R.array.flow
                position = 4
            }
            SPEED_UNIT -> {
                spinnerArray = R.array.speed
                position = 1
            }
            FRICTION_UNIT -> {
                spinnerArray = R.array.friction
                position = 1
            }
            PRESSURE_UNIT -> {
                spinnerArray = R.array.pressure
                position = 3
            }
            TEMP_UNIT -> {
                spinnerArray = R.array.temp
                position = 1
            }
            WEIGHT_UNIT -> {
                spinnerArray = R.array.weight
                position = 1
            }

        }
        ArrayAdapter.createFromResource(
            context!!,
            spinnerArray,
            android.R.layout.simple_spinner_item
        ).also { arrayAdapter ->
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerUnitConversion.adapter = arrayAdapter
        }

        return position

    }

    private fun initMemberVariables() {

        binding.inputUnitValue.editText?.setText("1")
        when (param_unit) {

            LENGTH_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.length)
                conversionFactor = arrayOf(
                    arrayOf( //mm
                        1F,
                        0.1F,
                        0.001F,
                        (1F / 25.4F),
                        (1F / 304.8F),
                        (1F / 914.4F),
                        (0.001F / 1000F),
                        (1F / (914.4F * 1760F))
                    ), arrayOf( //cm
                        10F,
                        1F,
                        0.01F,
                        (10F / 25.4F),
                        (10F / 304.8F),
                        (10F / 914.4F),
                        (0.01F / 1000F),
                        (10F / (914.4F * 1760F))
                    ), arrayOf(//m
                        1000F,
                        100F,
                        1F,
                        (1000F / 25.4F),
                        (1000F / 304.8F),
                        (1000F / 914.4F),
                        (1F / 1000F),
                        (1000F / (914.4F * 1760F))
                    ), arrayOf(//inch
                        25.4F,
                        2.54F,
                        0.0254F,
                        1F,
                        1F / 12F,
                        (1F / (12 * 3F)),
                        (0.0254F / 1000F),
                        (1F / (36F * 1760F))
                    ), arrayOf(//ft
                        304.8F,
                        30.48F,
                        0.3048F,
                        12F,
                        1F,
                        (1F / 3F),
                        (0.3048F / 1000F),
                        (1F / (3F * 1760F))
                    ), arrayOf(//YARD
                        914.4F,
                        91.44F,
                        0.9144F,
                        36F,
                        3F,
                        1F,
                        (0.9144F / 1000F),
                        (1F / 1760F)
                    ), arrayOf(//km
                        1000000F,
                        100000F,
                        1000F,
                        (1000000F / 25.4F),
                        (1000000F / 304.8F),
                        (1000000F / 914.4F),
                        1F,
                        (1000000F / (914.4F * 1760F))
                    ), arrayOf(//miles
                        1609344F,
                        160934.4F,
                        1609.344F,
                        (1760F * 36F),
                        (1760F * 3F),
                        1760F,
                        (1609.344F / 1000F),
                        1F
                    )

                )
                binding.spinnerUnitConversion.setSelection(4)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Length)

            }

            AREA_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.area)
                conversionFactor = arrayOf(
                    arrayOf( //mm^2
                        1F,
                        0.01F,
                        0.00001F,
                        (1F / (25.4F * 25.4F)),
                        (1F / (304.8F * 304.8F)),
                        (1F / (914.4F * 914.4F)),
                        (0.001F / 1000F) * (0.001F / 1000F),
                        (1F / (914.4F * 1760F)) * (1F / (914.4F * 1760F))
                    ), arrayOf( //cm
                        1000F,
                        1F,
                        0.0001F,
                        (10F / 25.4F) * (10F / 25.4F),
                        (10F / 304.8F) * (10F / 304.8F),
                        (10F / 914.4F) * (10F / 914.4F),
                        (0.01F / 1000F) * (0.01F / 1000F),
                        (10F / (914.4F * 1760F)) * (10F / (914.4F * 1760F))
                    ), arrayOf(//m
                        1000000F,
                        10000F,
                        1F,
                        (1000F / 25.4F) * (1000F / 25.4F),
                        (1000F / 304.8F) * (1000F / 304.8F),
                        (1000F / 914.4F) * (1000F / 914.4F),
                        (1F / 1000F) * (1F / 1000F),
                        (1000F / (914.4F * 1760F)) * (1000F / (914.4F * 1760F))
                    ), arrayOf(//inch
                        25.4F * 25.4F,
                        2.54F * 2.54F,
                        0.0254F * 0.0254F,
                        1F,
                        1F / (12F * 12F),
                        (1F / (12 * 3F)) * (1F / (12 * 3F)),
                        (0.0254F / 1000F) * (0.0254F / 1000F),
                        (1F / (36F * 1760F)) * (1F / (36F * 1760F))
                    ), arrayOf(//ft
                        304.8F * 304.8F,
                        30.48F * 30.48F,
                        0.3048F * 0.3048F,
                        12F * 12F,
                        1F,
                        (1F / 9F),
                        (0.3048F / 1000F) * (0.3048F / 1000F),
                        (1F / (3F * 1760F)) * (1F / (3F * 1760F))
                    ), arrayOf(
                        914.4F * 914.4F,
                        91.44F * 91.44F,
                        0.9144F * 0.9144F,
                        36F * 36F,
                        9F,
                        1F,
                        (0.9144F / 1000F) * (0.9144F / 1000F),
                        (1F / 1760F) * (1F / 1760F)
                    ), arrayOf(//km
                        1000000F * 1000000F,
                        100000F * 100000F,
                        1000F * 1000F,
                        (1000000F / 25.4F) * (1000000F / 25.4F),
                        (1000000F / 304.8F) * (1000000F / 304.8F),
                        (1000000F / 914.4F) * (1000000F / 914.4F),
                        1F,
                        (1000000F / (914.4F * 1760F)) * (1000000F / (914.4F * 1760F))
                    ), arrayOf(//miles
                        1609344F * 1609344F,
                        160934.4F * 160934.4F,
                        1609.344F * 1609.344F,
                        (1760F * 36F) * (1760F * 36F),
                        (1760F * 3F) * (1760F * 3F),
                        1760F * 1760F,
                        (1609.344F / 1000F) * (1609.344F / 1000F),
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(4)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Area)
            }

            VOLUME_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.volume)
                conversionFactor = arrayOf(
                    arrayOf( //mm^3
                        1F,
                        0.001F,
                        0.001F * 0.001F * 0.001F,
                        (1F / (25.4F * 25.4F * 25.4F)),
                        (1F / (304.8F * 304.8F * 304.8F)),
                        (1F / (914.4F * 914.4F * 914.4F)),
                        (0.001F / 1000F) * (0.001F / 1000F) * (0.001F / 1000F),
                        (1F / (914.4F * 1760F)) * (1F / (914.4F * 1760F)) * (1F / (914.4F * 1760F))
                    ), arrayOf( //cm^3
                        1000F,
                        1F,
                        0.01F * 0.01F * 0.01F,
                        (10F / 25.4F) * (10F / 25.4F) * (10F / 25.4F),
                        (10F / 304.8F) * (10F / 304.8F) * (10F / 304.8F),
                        (10F / 914.4F) * (10F / 914.4F) * (10F / 914.4F),
                        (0.01F / 1000F) * (0.01F / 1000F) * (0.01F / 1000F),
                        (10F / (914.4F * 1760F)) * (10F / (914.4F * 1760F)) * (10F / (914.4F * 1760F))
                    ), arrayOf(//m^3
                        1000F * 1000F * 1000F,
                        100F * 100F * 100F,
                        1F,
                        (1000F / 25.4F) * (1000F / 25.4F) * (1000F / 25.4F),
                        (1000F / 304.8F) * (1000F / 304.8F) * (1000F / 304.8F),
                        (1000F / 914.4F) * (1000F / 914.4F) * (1000F / 914.4F),
                        (1F / 1000F) * (1F / 1000F) * (1F / 1000F),
                        (1000F / (914.4F * 1760F)) * (1000F / (914.4F * 1760F)) * (1000F / (914.4F * 1760F))
                    ), arrayOf(//inch
                        25.4F * 25.4F * 25.4F,
                        2.54F * 2.54F * 2.54F,
                        0.0254F * 0.0254F * 0.0254F,
                        1F,
                        1F / (12F * 12F * 12F),
                        (1F / (12 * 3F)) * (1F / (12 * 3F)) * (1F / (12 * 3F)),
                        (0.0254F / 1000F) * (0.0254F / 1000F) * (0.0254F / 1000F),
                        (1F / (36F * 1760F)) * (1F / (36F * 1760F)) * (1F / (36F * 1760F))
                    ), arrayOf(//ft
                        304.8F * 304.8F * 304.8F,
                        30.48F * 30.48F * 30.48F,
                        0.3048F * 0.3048F * 0.3048F,
                        12F * 12F * 12F,
                        1F,
                        (1F / 27F),
                        (0.3048F / 1000F) * (0.3048F / 1000F) * (0.3048F / 1000F),
                        (1F / (3F * 1760F)) * (1F / (3F * 1760F)) * (1F / (3F * 1760F))
                    ), arrayOf(//yard
                        914.4F * 914.4F * 914.4F,
                        91.44F * 91.44F * 91.44F,
                        0.9144F * 0.9144F * 0.9144F,
                        36F * 36F * 36F,
                        27F,
                        1F,
                        (0.9144F / 1000F) * (0.9144F / 1000F) * (0.9144F / 1000F),
                        (1F / 1760F) * (1F / 1760F) * (1F / 1760F)
                    ), arrayOf(//km
                        1E18F,
                        1E15F,
                        1000F * 1000F * 1000F,
                        (1000000F / 25.4F) * (1000000F / 25.4F) * (1000000F / 25.4F),
                        (1000000F / 304.8F) * (1000000F / 304.8F) * (1000000F / 304.8F),
                        (1000000F / 914.4F) * (1000000F / 914.4F) * (1000000F / 914.4F),
                        1F,
                        (1000000F / (914.4F * 1760F)) * (1000000F / (914.4F * 1760F)) * (1000000F / (914.4F * 1760F))
                    ), arrayOf(//miles
                        1609344F * 1609344F * 1609344F,
                        160934.4F * 160934.4F * 160934.4F,
                        1609.344F * 1609.344F * 1609.344F,
                        (1760F * 36F) * (1760F * 36F) * (1760F * 36F),
                        (1760F * 3F) * (1760F * 3F) * (1760F * 3F),
                        1760F * 1760F * 1760F,
                        (1609.344F / 1000F) * (1609.344F / 1000F) * (1609.344F / 1000F),
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(4)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Volume)
            }

            FLOW_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.flow)
                conversionFactor = arrayOf(
                    arrayOf( //m3/s
                        1F,
                        3600F,
                        1000F,
                        60000F,
                        ((1000F / (25.4F * 12F)).pow(3F)) * 60F,
                        15850.32314149F
                    ), arrayOf(//m3/hr
                        1F / 3600F,
                        1F,
                        1F / 3.6F,
                        100F / 6F,
                        ((1000F / (25.4F * 12F)).pow(3F)) / 60F,
                        4.402868F
                    ), arrayOf(//ltrs/sec
                        0.001F,
                        0.001F * 3600F,
                        1F,
                        1F / 60F,
                        ((1F / (25.4F * 12F)).pow(3F)) * 60F,
                        15.850323074494F
                    ), arrayOf(//ltr/min
                        1F / 60000F,
                        6F / 100F,
                        60F,
                        1F,
                        1F / (12F * 12F * 12F),
                        (1F / (25.4F * 12F)).pow(3F) * 60F * 60F,
                        0.264172051241567F
                    ), arrayOf(//cfm
                        1 / (60F * ((1000F / (25.4F * 12F)).pow(3F))),
                        60F / ((1000F / (25.4F * 12F)).pow(3F)),
                        1F / ((1F / (25.4F * 12F)).pow(3F) * 60F),
                        1F / ((1F / (25.4F * 12F)).pow(3F) * 60F * 60F),
                        1F,
                        7.48051948F
                    ), arrayOf(//US GPM
                        1F / 15850.32314149F,
                        1F / 4.402868F,
                        1F / 15.850323074494F,
                        1F / 0.264172051F,
                        7.48051948F,
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(4)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Flow)
            }

            SPEED_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.speed)
                conversionFactor = arrayOf(
                    arrayOf( //m/s
                        1F,
                        60F,
                        3.6F,
                        60000F / 304.8F,
                        1000F / 304.8F,
                        3600F / 536.448F
                    ), arrayOf( //m/min
                        1F / 60F,
                        1F,
                        0.06F,
                        1000F / 304.8F,
                        1000F / (304.8F * 60F),
                        60F / 536.448F
                    ), arrayOf(//km/hr
                        1F / 3.6F,
                        100F / 6F,
                        1F,
                        1000F / (60F * 0.3048F),
                        1F / (3.6F * 0.3048F),
                        (1000F / 536.448F) * 3600F
                    ), arrayOf(//ft/min
                        304.8F / 60000F,
                        304.8F / 1000F,
                        (6F * 0.3048F) / 100F,
                        1F,
                        1F / 60F,
                        6F / 176F
                    ), arrayOf(//ft/s
                        304.8F / 1000F,
                        304.8F * 60F / 1000F,
                        0.3048F * 3.6F,
                        60F,
                        1F,
                        3600F / 1760F
                    ), arrayOf(//mph
                        536.448F / 3600F,
                        536.448F / 60F,
                        536.448F / (1000F * 3600F),
                        176F / 6F,
                        176F / 360F,
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(1)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Speed)
            }

            FRICTION_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.friction)
                conversionFactor = arrayOf(
                    arrayOf( //Pa/m
                        1F,
                        (1000F / (9806.65F * 25.4F) * 30.48F),
                        (1000F / (9806.65F) * 100F)
                    ), arrayOf( //inch/100ft
                        (9806.65F * 25.4F) / (1000F * 30.48F),
                        1F,
                        25.4F / 0.3048F
                    ), arrayOf(//mm/100m
                        9806.65F / (1000F * 100F),
                        0.3048F / 25.4F,
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(1)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Friction)
            }

            PRESSURE_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.pressure)
                conversionFactor = arrayOf(
                    arrayOf( //Pa
                        1F,
                        10F.pow(-5F),
                        1F / 9.80665F,
                        1F / (9.8066F * 25.4F),
                        1F / (9.80665F * 10000F),
                        1F / 6894.75729F
                    ), arrayOf( //bar
                        10F.pow(5F),
                        1F,
                        100000F / 9.80665F,
                        100000F / (9.80665F * 25.4F),
                        10F / 9.80665F,
                        10F.pow(5F) / 6894.75729F
                    ), arrayOf(//mmH2O
                        9.80665F,
                        9.80665F / 10F.pow(5),
                        1F,
                        1F / 25.4F,
                        10F.pow(-4),
                        0.0014223343334285F
                    ), arrayOf(//mmH2O
                        9.80665F,
                        9.80665F / 10F.pow(5),
                        1F,
                        1F / 25.4F,
                        10F.pow(-4),
                        0.0014223343334285F
                    ),
                    arrayOf(//inch H2O
                        9.80665F * 25.4F,
                        9.80665F * 25.4F / 10F.pow(5),
                        25.4F,
                        1F,
                        10F.pow(-4) * 25.4F,
                        0.0361272920690839F
                    ),
                    arrayOf(//kgf/cm^2
                        9.80665F * 10000F,
                        9.80665F * 10F,
                        10F.pow(4),
                        1F,
                        1F,
                        14.2233F
                    ),
                    arrayOf(//psi
                        6894.75729F,
                        6894.75729F / 10F.pow(5),
                        1F / 0.0014223343334285F,
                        1F / 0.0361272920690839F,
                        1F / 14.2233F,
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(3)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Pressure)
            }

            TEMP_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.temp)
                binding.spinnerUnitConversion.setSelection(1)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Temp)
            }
            WEIGHT_UNIT -> {
                spinnerStringArray = activity?.resources?.getStringArray(R.array.weight)
                conversionFactor = arrayOf(
                    arrayOf( //kgf
                        1F,
                        9.80665F,
                        2.2046226294122F
                    ), arrayOf( //N
                        1F/9.80665F,
                        1F,
                        0.22480894387096F
                    ), arrayOf(//lbf
                        1F/2.2046226294122F,
                        1F/0.22480894387096F,
                        1F
                    )
                )
                binding.spinnerUnitConversion.setSelection(1)
                binding.inputUnitValue.hint = activity?.resources?.getString(R.string.Weight)
            }

        }

    }

    private fun initResultValue(): ArrayList<Float> {
        var resultArrayLocal = arrayListOf<Float>()

        if (param_unit == TEMP_UNIT) {
            when (binding.spinnerUnitConversion.selectedItemPosition) {
                0 -> {
                    resultArrayLocal.add(0, inputUnitValueVar)
                    resultArrayLocal.add(1, (inputUnitValueVar * 9F / 5F) + 32F)
                    resultArrayLocal.add(2, inputUnitValueVar + 273.15F)
                }
                1 -> {
                    resultArrayLocal.add(0, (inputUnitValueVar - 32F) * 5F / 9F)
                    resultArrayLocal.add(1, inputUnitValueVar)
                    resultArrayLocal.add(2, ((inputUnitValueVar - 32F) * 5F / 9F) + 273.15F)
                }
                2 -> {
                    resultArrayLocal.add(0, inputUnitValueVar - 273.15F)
                    resultArrayLocal.add(1, ((inputUnitValueVar - 273.15F) * 9F / 5F) + 32F)
                    resultArrayLocal.add(2, inputUnitValueVar)
                }
            }
        } else {
            for (i in 0..conversionFactor[0].size - 1) {
                resultArrayLocal.add(
                    i,
                    (conversionFactor[spinner_position][i] * inputUnitValueVar)
                )


            }
        }
        return resultArrayLocal
    }

    private fun initRecyclerview() {

        var lengthList = generateRecylerViewList()
        //  println("hello ${lengthList.size}")
        binding.recyclerView.adapter = UnitConversionAdapter(lengthList)
        binding.recyclerView.layoutManager = LinearLayoutManager(activity)
        binding.recyclerView.setHasFixedSize(true)
        //val decoration : DividerItemDecoration()
        if (binding.recyclerView.itemDecorationCount == 0) {
            recyclerView.addItemDecoration(
                DividerItemDecoration(
                    activity,
                    LinearLayoutManager.VERTICAL
                )
            )
        }


    }

    private fun generateRecylerViewList(): ArrayList<Unit> {
        val list = ArrayList<Unit>()
//        println("hello")

        for (i in 0..resultArray.size - 1) {
            list.add(Unit(resultArray[i], spinnerStringArray!![i]))

        }

        return list
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment FragmentUnitConversionData.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param_unit: Int) =
            FragmentUnitConversionData().apply {
                arguments = Bundle().apply {
                    //putString(ARG_PARAM1, param1)
                    //putString(ARG_PARAM2, param2)
                    putInt(ARG_PARAM_UNIT, param_unit)
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
