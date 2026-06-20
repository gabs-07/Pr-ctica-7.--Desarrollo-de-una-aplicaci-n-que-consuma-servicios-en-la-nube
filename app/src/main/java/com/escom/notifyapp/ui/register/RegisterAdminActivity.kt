package com.escom.notifyapp.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.databinding.ActivityRegisterAdminBinding
import com.escom.notifyapp.repository.AuthRepository
import com.escom.notifyapp.ui.home.MainActivity
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class RegisterAdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterAdminBinding
    private val repo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            title = "Registro de Administrador"
            setDisplayHomeAsUpEnabled(true)
        }

        binding.btnRegisterAdmin.setOnClickListener { doRegisterAdmin() }
    }

    private fun doRegisterAdmin() {
        val name   = binding.etName.text.toString().trim()
        val email  = binding.etEmail.text.toString().trim()
        val pass   = binding.etPassword.text.toString()
        val master = binding.etMasterPassword.text.toString()

        when {
            name.isEmpty() || email.isEmpty() || pass.isEmpty() || master.isEmpty() ->
                binding.root.showSnack("Completa todos los campos")
            pass.length < 6 ->
                binding.root.showSnack("La contraseña debe tener al menos 6 caracteres")
            else -> {
                setLoading(true)
                lifecycleScope.launch {
                    val result = repo.registerAdmin(name, email, pass, master)
                    setLoading(false)
                    result.fold(
                        onSuccess = {
                            startActivity(Intent(this@RegisterAdminActivity, MainActivity::class.java))
                            finish()
                        },
                        onFailure = {
                            binding.root.showSnack(it.message ?: "Error al registrar administrador")
                        }
                    )
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegisterAdmin.isEnabled = !loading
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
