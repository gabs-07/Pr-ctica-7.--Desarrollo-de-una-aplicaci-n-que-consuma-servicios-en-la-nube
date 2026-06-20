package com.escom.notifyapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.notifyapp.databinding.FragmentNotificationsBinding
import com.escom.notifyapp.repository.NotificationRepository
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    private val notifRepo = NotificationRepository()
    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = NotificationAdapter { notif ->
            lifecycleScope.launch { notifRepo.markAsRead(notif.id) }
        }

        binding.rvNotifications.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotifications.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadNotifications() }

        loadNotifications()
    }

    private fun loadNotifications() {
        val uid = (activity as? MainActivity)?.currentUser?.uid ?: return
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            runCatching {
                notifRepo.getNotificationsForUser(uid)
            }.fold(
                onSuccess = { list ->
                    binding.swipeRefresh.isRefreshing = false
                    binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    adapter.submitList(list)
                },
                onFailure = {
                    binding.swipeRefresh.isRefreshing = false
                    binding.root.showSnack("Error al cargar notificaciones")
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
