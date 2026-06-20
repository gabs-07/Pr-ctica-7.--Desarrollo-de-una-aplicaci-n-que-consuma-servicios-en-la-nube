package com.escom.notifyapp.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.escom.notifyapp.R
import com.escom.notifyapp.databinding.ItemUserBinding
import com.escom.notifyapp.model.User

class UserListAdapter : ListAdapter<User, UserListAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.tvName.text  = user.name
            binding.tvEmail.text = user.email
            binding.tvInitials.text = user.name.take(2).uppercase()

            val (bg, fg) = if (user.isAdmin())
                Pair(R.color.avatar_admin_bg, R.color.avatar_admin_fg)
            else
                Pair(R.color.avatar_user_bg, R.color.avatar_user_fg)

            binding.tvInitials.setBackgroundResource(bg)
            binding.tvInitials.setTextColor(binding.root.context.getColor(fg))

            binding.chipRole.text = if (user.isAdmin()) "Admin" else "Usuario"
            binding.chipRole.setChipBackgroundColorResource(
                if (user.isAdmin()) R.color.chip_admin_bg else R.color.chip_user_bg
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(a: User, b: User) = a.uid == b.uid
            override fun areContentsTheSame(a: User, b: User) = a == b
        }
    }
}
