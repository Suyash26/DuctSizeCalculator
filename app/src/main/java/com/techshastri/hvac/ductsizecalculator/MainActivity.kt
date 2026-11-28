package com.techshastri.hvac.ductsizecalculator

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.techshastri.hvac.ductsizecalculator.databinding.ActivityMainBinding
import com.techshastri.hvac.ductsizecalculator.ductcalculator.FragmentDuctCalculator
import com.techshastri.hvac.ductsizecalculator.varsity.FragmentVarsity

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        auth = FirebaseAuth.getInstance()
        if(auth.currentUser != null){
            Toast.makeText(this,"Successfully login",Toast.LENGTH_SHORT).show()
        }

        //supportFragmentManager.popBackStack()

        if (savedInstanceState == null) {
            val navFragment: Fragment =
                FragmentDuctCalculator()
            supportFragmentManager.beginTransaction().replace(
                binding.fragmentContainerBottomNavigation.id, navFragment,
                navFragment.javaClass.simpleName
            ).commit()
        }

        binding.bottomNavigation.setOnNavigationItemSelectedListener(navListener)
    }


    private val navListener = BottomNavigationView.OnNavigationItemSelectedListener { menuItem ->
        var navFragment: Fragment? = null
        when (menuItem.itemId) {
            R.id.nav_duct_calculator -> {
                navFragment =
                    FragmentDuctCalculator()
                supportFragmentManager.beginTransaction().replace(
                    binding.fragmentContainerBottomNavigation.id, navFragment,
                    navFragment.javaClass.simpleName
                ).commit()
                return@OnNavigationItemSelectedListener true
            }
            R.id.nav_varsity -> {
                navFragment =
                    FragmentVarsity()
                supportFragmentManager.beginTransaction().replace(
                    binding.fragmentContainerBottomNavigation.id, navFragment,
                    navFragment.javaClass.simpleName
                ).commit()
                return@OnNavigationItemSelectedListener true
            }
        }
        false
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }



}
