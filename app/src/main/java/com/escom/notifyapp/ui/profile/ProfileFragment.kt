package com.escom.notifyapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.databinding.FragmentProfileBinding
import com.escom.notifyapp.model.User
import com.escom.notifyapp.repository.AuthRepository
import com.escom.notifyapp.ui.home.MainActivity
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val authRepo = AuthRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = (activity as? MainActivity)?.currentUser
        if (user != null) populateUI(user)

        binding.btnSave.setOnClickListener { saveProfile(user) }
        binding.btnLogout.setOnClickListener { (activity as? MainActivity)?.logout() }
    }

    private fun populateUI(user: User) {
        binding.tvInitials.text  = user.name.take(2).uppercase()
        binding.tvName.text      = user.name
        binding.tvEmail.text     = user.email
        binding.tvUid.text       = user.uid
        binding.tvRole.text      = if (user.isAdmin()) "Administrador" else "Usuario normal"
        binding.chipRole.text    = if (user.isAdmin()) "Administrador" else "Usuario"
        binding.etName.setText(user.name)
        binding.etPhone.setText(user.phone)
    }

    private fun saveProfile(user: User?) {
        user ?: return
        val name  = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        if (name.isEmpty()) { binding.root.showSnack("El nombre no puede estar vacío"); return }

        binding.btnSave.isEnabled = false
        lifecycleScope.launch {
            authRepo.updateProfile(user.uid, name, phone).fold(
                onSuccess = {
                    binding.btnSave.isEnabled = true
                    // Actualizar el objeto en MainActivity
                    (activity as? MainActivity)?.currentUser =
                        user.copy(name = name, phone = phone)
                    binding.tvName.text     = name
                    binding.tvInitials.text = name.take(2).uppercase()
                    binding.root.showSnack("Perfil actualizado")
                },
                onFailure = {
                    binding.btnSave.isEnabled = true
                    binding.root.showSnack(it.message ?: "Error al guardar")
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
