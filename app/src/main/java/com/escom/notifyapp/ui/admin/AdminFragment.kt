package com.escom.notifyapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.escom.notifyapp.databinding.FragmentAdminBinding
import com.escom.notifyapp.model.User
import com.escom.notifyapp.repository.NotificationRepository
import com.escom.notifyapp.ui.home.MainActivity
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!
    private val repo = NotificationRepository()

    private var userList: List<User> = emptyList()
    private val selectedUids = mutableSetOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUsers()

        binding.btnSelectAll.setOnClickListener { selectAll(true) }
        binding.btnSelectNone.setOnClickListener { selectAll(false) }

        binding.btnSend.setOnClickListener { sendNotification() }
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            runCatching { repo.getAllUsers() }.fold(
                onSuccess = { users ->
                    userList = users
                    buildCheckboxes(users)
                },
                onFailure = {
                    binding.root.showSnack("Error al cargar usuarios")
                }
            )
        }
    }

    private fun buildCheckboxes(users: List<User>) {
        binding.checkboxContainer.removeAllViews()
        users.forEach { user ->
            val cb = android.widget.CheckBox(requireContext()).apply {
                text = "${user.name} (${user.email})"
                tag  = user.uid
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedUids.add(user.uid)
                    else selectedUids.remove(user.uid)
                }
            }
            binding.checkboxContainer.addView(cb)
        }
    }

    private fun selectAll(select: Boolean) {
        selectedUids.clear()
        for (i in 0 until binding.checkboxContainer.childCount) {
            val cb = binding.checkboxContainer.getChildAt(i) as? android.widget.CheckBox
            cb?.isChecked = select
            if (select) cb?.tag?.toString()?.let { selectedUids.add(it) }
        }
    }

    private fun sendNotification() {
        val title = binding.etTitle.text.toString().trim()
        val body  = binding.etBody.text.toString().trim()
        val sender = (activity as? MainActivity)?.currentUser

        when {
            title.isEmpty() -> { binding.root.showSnack("Escribe un título"); return }
            body.isEmpty()  -> { binding.root.showSnack("Escribe un mensaje"); return }
            selectedUids.isEmpty() -> { binding.root.showSnack("Selecciona destinatarios"); return }
            sender == null  -> return
        }

        val allSelected = selectedUids.size == userList.size
        val recipients  = if (allSelected) listOf("all") else selectedUids.toList()

        binding.btnSend.isEnabled = false
        lifecycleScope.launch {
            repo.sendNotification(sender!!, title, body, recipients).fold(
                onSuccess = {
                    binding.btnSend.isEnabled = true
                    binding.etTitle.text?.clear()
                    binding.etBody.text?.clear()
                    selectAll(false)
                    binding.root.showSnack("✓ Notificación enviada a ${recipients.size} destinatario(s)")
                },
                onFailure = {
                    binding.btnSend.isEnabled = true
                    binding.root.showSnack(it.message ?: "Error al enviar")
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
