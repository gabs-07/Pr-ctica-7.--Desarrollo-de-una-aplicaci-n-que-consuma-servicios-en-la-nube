package com.escom.notifyapp.ui.home

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.escom.notifyapp.databinding.ItemNotificationBinding
import com.escom.notifyapp.model.AppNotification
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(
    private val onRead: (AppNotification) -> Unit
) : ListAdapter<AppNotification, NotificationAdapter.VH>(DIFF) {

    private val dateFormat = SimpleDateFormat("dd MMM · HH:mm", Locale("es", "MX"))

    inner class VH(val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AppNotification) {
            binding.tvTitle.text  = item.title
            binding.tvBody.text   = item.body
            binding.tvSender.text = "De: ${item.senderName}"
            binding.tvDate.text   = dateFormat.format(Date(item.sentAt))

            // Resaltar si no leída
            val typeface = if (!item.isRead) Typeface.BOLD else Typeface.NORMAL
            binding.tvTitle.setTypeface(null, typeface)
            binding.indicator.visibility =
                if (!item.isRead) android.view.View.VISIBLE else android.view.View.INVISIBLE

            binding.root.setOnClickListener { onRead(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<AppNotification>() {
            override fun areItemsTheSame(a: AppNotification, b: AppNotification) = a.id == b.id
            override fun areContentsTheSame(a: AppNotification, b: AppNotification) = a == b
        }
    }
}
