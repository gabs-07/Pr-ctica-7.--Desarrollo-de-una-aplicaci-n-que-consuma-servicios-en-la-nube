package com.escom.notifyapp.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.R
import com.escom.notifyapp.databinding.ActivityMainBinding
import com.escom.notifyapp.model.User
import com.escom.notifyapp.repository.AuthRepository
import com.escom.notifyapp.ui.admin.AdminFragment
import com.escom.notifyapp.ui.login.LoginActivity
import com.escom.notifyapp.ui.profile.ProfileFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val authRepo = AuthRepository()

    var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val firebaseUser = authRepo.currentUser
        if (firebaseUser == null) {
            goToLogin()
            return
        }

        lifecycleScope.launch {
            currentUser = authRepo.getUserProfile(firebaseUser.uid)
            if (currentUser == null) {
                authRepo.logout()
                goToLogin()
                return@launch
            }
            setupNavigation()
        }
    }

    private fun setupNavigation() {
        val isAdmin = currentUser?.isAdmin() == true

        // Ocultar ítems de admin si no corresponde
        binding.bottomNav.menu.findItem(R.id.nav_send)?.isVisible  = isAdmin
        binding.bottomNav.menu.findItem(R.id.nav_users)?.isVisible = isAdmin

        // Fragmento inicial
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, NotificationsFragment())
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home    -> NotificationsFragment()
                R.id.nav_send    -> AdminFragment()
                R.id.nav_users   -> UsersFragment()
                R.id.nav_profile -> ProfileFragment()
                else             -> return@setOnItemSelectedListener false
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
            true
        }
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    fun logout() {
        authRepo.logout()
        goToLogin()
    }
}
