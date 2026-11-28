package com.techshastri.hvac.ductsizecalculator.varsity

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.techshastri.hvac.ductsizecalculator.R

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_FRICTION_VARSITY = "com.techshastri.hvac.ductsizecalculator.varsity.ARG_FRICTION_VARSITY"



class EqualFrictionVarsityFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var frictionVarsity: Int? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            frictionVarsity = it.getInt(ARG_FRICTION_VARSITY)

        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_equal_friction_varsity, container, false)
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: Int) =
            EqualFrictionVarsityFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_FRICTION_VARSITY, param1)

                }
            }
    }
}
