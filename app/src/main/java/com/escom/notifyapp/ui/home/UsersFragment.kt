package com.escom.notifyapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.escom.notifyapp.databinding.FragmentUsersBinding
import com.escom.notifyapp.repository.NotificationRepository
import com.escom.notifyapp.utils.showSnack
import kotlinx.coroutines.launch

class UsersFragment : Fragment() {

    private var _binding: FragmentUsersBinding? = null
    private val binding get() = _binding!!
    private val repo = NotificationRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUsersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = UserListAdapter()
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUsers.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadUsers(adapter) }
        loadUsers(adapter)
    }

    private fun loadUsers(adapter: UserListAdapter) {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            runCatching { repo.getAllUsers() }.fold(
                onSuccess = {
                    binding.swipeRefresh.isRefreshing = false
                    binding.tvEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
                    adapter.submitList(it)
                    binding.tvCount.text = "${it.size} usuarios registrados"
                },
                onFailure = {
                    binding.swipeRefresh.isRefreshing = false
                    binding.root.showSnack("Error al cargar usuarios")
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
