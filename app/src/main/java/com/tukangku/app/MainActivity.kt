package com.tukangku.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.tukangku.app.data.Role
import com.tukangku.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    lateinit var nav: NavController

    private val app get() = application as App

    private val topLevel = setOf(
        R.id.homeFragment, R.id.orderListFragment, R.id.chatListFragment,
        R.id.customerProfileFragment, R.id.incomingFragment, R.id.workerProfileFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        nav = (supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment).navController

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (nav.currentDestination?.id != item.itemId) {
                nav.navigate(item.itemId, null, navOptions {
                    launchSingleTop = true
                    popUpTo(rootId()) { inclusive = false }
                })
            }
            true
        }

        nav.addOnDestinationChangedListener { _, d, _ ->
            val top = d.id in topLevel
            binding.bottomNav.visibility = if (top) View.VISIBLE else View.GONE
            if (top) binding.bottomNav.menu.findItem(d.id)?.isChecked = true
        }

        if (app.session.isLoggedIn) {
            applyRole()
            if (savedInstanceState == null) {
                nav.navigate(rootId(), null, navOptions { popUpTo(R.id.loginFragment) { inclusive = true } })
            }
        }
    }

    private fun rootId() = if (app.session.role == Role.WORKER) R.id.incomingFragment else R.id.homeFragment

    private fun applyRole() {
        binding.bottomNav.menu.clear()
        binding.bottomNav.inflateMenu(if (app.session.role == Role.WORKER) R.menu.menu_worker else R.menu.menu_customer)
    }

    fun onLoggedIn() {
        applyRole()
        nav.navigate(rootId(), null, navOptions { popUpTo(R.id.loginFragment) { inclusive = true } })
    }

    fun logout() {
        val root = rootId()
        app.session.clear()
        nav.navigate(R.id.loginFragment, null, navOptions { popUpTo(root) { inclusive = true } })
    }
}
