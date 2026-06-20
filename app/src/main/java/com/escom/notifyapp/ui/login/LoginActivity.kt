package com.escom.notifyapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.databinding.ActivityLoginBinding
import com.escom.notifyapp.repository.AuthRepository
import com.escom.notifyapp.ui.home.MainActivity
import com.escom.notifyapp.ui.register.RegisterActivity
import com.escom.notifyapp.ui.register.RegisterAdminActivity
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val repo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { doLogin() }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvAdminAccess.setOnClickListener {
            startActivity(Intent(this, RegisterAdminActivity::class.java))
        }
    }

    private fun doLogin() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            binding.root.showSnack("Completa todos los campos")
            return
        }

        setLoading(true)
        lifecycleScope.launch {
            val result = repo.login(email, password)
            setLoading(false)
            result.fold(
                onSuccess = {
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                },
                onFailure = {
                    binding.root.showSnack(it.message ?: "Error al iniciar sesión")
                }
            )
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
    }
}
