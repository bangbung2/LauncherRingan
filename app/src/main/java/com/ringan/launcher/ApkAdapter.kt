package com.ringan.launcher

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ApkAdapter(
    private val activity: Activity,
    private val onClick: (ApkFinderActivity.ApkFile) -> Unit
) : RecyclerView.Adapter<ApkAdapter.H>() {

    private var items: List<ApkFinderActivity.ApkFile> = emptyList()

    fun submit(list: List<ApkFinderActivity.ApkFile>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): H =
        H(LayoutInflater.from(activity).inflate(R.layout.item_apk, parent, false))

    override fun onBindViewHolder(h: H, position: Int) {
        val f = items[position]
        h.name.text = f.name
        h.detail.text = formatSize(f.size)
        h.itemView.setOnClickListener { onClick(f) }
    }

    class H(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.apkName)
        val detail: TextView = v.findViewById(R.id.apkDetail)
    }

    companion object {
        fun formatSize(bytes: Long): String {
            if (bytes <= 0) return "ukuran tidak diketahui"
            val kb = bytes / 1024.0
            if (kb < 1024) return String.format("%.0f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024) return String.format("%.1f MB", mb)
            return String.format("%.2f GB", mb / 1024.0)
        }
    }
}
