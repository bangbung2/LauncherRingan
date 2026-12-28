package com.ringan.launcher

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Grid aplikasi sederhana (dipakai di dalam halaman koleksi). */
class AppGridAdapter(
    private val activity: Activity,
    private val onClick: (AppEntry) -> Unit,
    private val onLongClick: (AppEntry) -> Unit
) : RecyclerView.Adapter<AppGridAdapter.H>() {

    private var items: List<AppEntry> = emptyList()

    fun submit(list: List<AppEntry>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): H =
        H(LayoutInflater.from(activity).inflate(R.layout.item_grid_cell, parent, false))

    override fun onBindViewHolder(h: H, position: Int) {
        val app = items[position]
        h.label.text = app.label
        IconLoader.load(h.icon, app)
        h.itemView.setOnClickListener { onClick(app) }
        h.itemView.setOnLongClickListener {
            onLongClick(app)
            true
        }
    }

    class H(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.icon)
        val label: TextView = v.findViewById(R.id.label)
    }
}
