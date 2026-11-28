package com.techshastri.hvac.ductsizecalculator.varsity

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.constantsdata.VELOCITY_METHOD
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentVelocityVarsityBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_METHOD = "com.techshastri.hvac.ductsizecalculator.varsity.ARG_METHOD"


class VelocityVarsityFragment : Fragment() {
    private var _binding: FragmentVelocityVarsityBinding? = null
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    // TODO: Rename and change types of parameters
    private var varsityMethod: Int? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            varsityMethod = it.getInt(ARG_METHOD)

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentVelocityVarsityBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if(varsityMethod == VELOCITY_METHOD){

        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: Int) =
            VelocityVarsityFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_METHOD, param1)
                }
            }
    }
}
