package com.techshastri.hvac.ductsizecalculator.varsity

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.techshastri.hvac.ductsizecalculator.R

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_STATIC_REGAIN = "com.techshastri.hvac.ductsizecalculator.varsity.ARG_STATIC_REGAIN"


class StaticRegainVarsityFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var paramStaticRegain: Int? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            paramStaticRegain = it.getInt(ARG_STATIC_REGAIN)

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_static_regain_varsity, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment StaticRegainVarsityFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: Int) =
            StaticRegainVarsityFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_STATIC_REGAIN, param1)
                }
            }
    }
}
