package com.escom.notifyapp.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.databinding.ActivityRegisterBinding
import com.escom.notifyapp.repository.AuthRepository
import com.escom.notifyapp.ui.home.MainActivity
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val repo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            title = "Crear cuenta"
            setDisplayHomeAsUpEnabled(true)
        }

        binding.btnRegister.setOnClickListener { doRegister() }
    }

    private fun doRegister() {
        val name    = binding.etName.text.toString().trim()
        val email   = binding.etEmail.text.toString().trim()
        val pass    = binding.etPassword.text.toString()
        val pass2   = binding.etPasswordConfirm.text.toString()

        when {
            name.isEmpty() || email.isEmpty() || pass.isEmpty() || pass2.isEmpty() ->
                binding.root.showSnack("Completa todos los campos")
            pass.length < 6 ->
                binding.root.showSnack("La contraseña debe tener al menos 6 caracteres")
            pass != pass2 ->
                binding.root.showSnack("Las contraseñas no coinciden")
            else -> {
                setLoading(true)
                lifecycleScope.launch {
                    val result = repo.registerUser(name, email, pass)
                    setLoading(false)
                    result.fold(
                        onSuccess = {
                            startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                            finish()
                        },
                        onFailure = {
                            binding.root.showSnack(it.message ?: "Error al registrarse")
                        }
                    )
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
