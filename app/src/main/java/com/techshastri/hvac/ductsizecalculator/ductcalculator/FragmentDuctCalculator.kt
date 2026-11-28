package com.techshastri.hvac.ductsizecalculator.ductcalculator

import android.content.Intent
import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import com.google.firebase.auth.FirebaseAuth
import com.techshastri.hvac.ductsizecalculator.PopUpDialog
//import com.techshastri.hvac.ductsizecalculator.BuildConfig
import com.techshastri.hvac.ductsizecalculator.R
import com.techshastri.hvac.ductsizecalculator.databinding.FragmentDuctCalculatorBinding
import com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.FragmentSingleDuctCalculator
import com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.ViewPagerAdapter
import com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.unitfragments.FragmentUnitConversion
import com.techshastri.hvac.ductsizecalculator.free.LoginPage

//import com.techshastri.hvac.ductsizecalculator.paid.LoginPage

//import com.techshastri.hvac.ductsizecalculator.paid.LoginPage

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

private lateinit var auth: FirebaseAuth

class FragmentDuctCalculator : Fragment() {
    private var _binding: FragmentDuctCalculatorBinding? = null
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding
        get() = _binding!!

    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentDuctCalculatorBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
        // return inflater.inflate(R.layout.fragment_duct_calculator, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        setUpViewPager()
        setUpTitleBar()
    }

    private fun setUpViewPager() {
        val viewPagerAdapter =
            ViewPagerAdapter(
                childFragmentManager,
                FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
            )
        viewPagerAdapter.addFragment(FragmentSingleDuctCalculator(), "Duct Sizing")
        viewPagerAdapter.addFragment(FragmentUnitConversion(), "Unit Conversion")
        binding.myViewPager.adapter = viewPagerAdapter
        binding.tabLayout.setupWithViewPager(binding.myViewPager)
    }

    private fun setUpTitleBar() {
        if (activity is AppCompatActivity) {
            (activity as AppCompatActivity).setSupportActionBar(binding.toolbarFragDuctCalculator)
        }
        (activity as AppCompatActivity).supportActionBar?.title = "HVAC Duct Calculator"
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment FragmentDuctCalculator.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            FragmentDuctCalculator().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        super.onCreateOptionsMenu(menu, inflater)
        inflater.inflate(R.menu.menu, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_share -> {
                val sharingIntent = Intent(Intent.ACTION_SEND)
                val appPackageName: String = activity!!.applicationContext!!.packageName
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
                sharingIntent.putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody)
                startActivity(Intent.createChooser(sharingIntent, "share using"))

                return true
            }
            R.id.menu_signing -> {
                if (auth.currentUser != null) {
                    auth.signOut()
                    startActivity(Intent(activity, LoginPage::class.java))
                } else {
                    startActivity(Intent(activity, LoginPage::class.java))
                }
                return true
            }


            R.id.menu_premium -> {
                val popupDialog: PopUpDialog = PopUpDialog()
                popupDialog.show(activity!!.supportFragmentManager, "Popup Dialog")
                return true
            }

        }
        return false
    }

    override fun onPrepareOptionsMenu(menu: Menu) {
        var item: MenuItem = menu.findItem(R.id.menu_signing)
        if (auth.currentUser != null) {
            item.setTitle("Logout")
        } else {
            item.setTitle("Login")
        }

        super.onPrepareOptionsMenu(menu)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
