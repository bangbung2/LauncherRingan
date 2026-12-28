package com.ringan.launcher

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Grid ikon kecil untuk menandai banyak aplikasi sebelum dimasukkan ke koleksi. */
class PickerAdapter(
    private val activity: Activity,
    private val selected: MutableSet<String>,
    private val onChange: () -> Unit
) : RecyclerView.Adapter<PickerAdapter.H>() {

    var items: List<AppEntry> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): H =
        H(LayoutInflater.from(activity).inflate(R.layout.item_picker, parent, false))

    override fun onBindViewHolder(h: H, position: Int) {
        val app = items[position]
        h.label.text = app.label
        IconLoader.load(h.icon, app)
        val isSel = selected.contains(app.pkg)
        h.check.setImageResource(if (isSel) R.drawable.bg_check_on else R.drawable.bg_check_off)
        h.itemView.setBackgroundResource(if (isSel) R.drawable.bg_cell_selected else android.R.color.transparent)
        h.itemView.setOnClickListener {
            if (selected.contains(app.pkg)) selected.remove(app.pkg) else selected.add(app.pkg)
            notifyItemChanged(position)
            onChange()
        }
    }

    class H(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.pIcon)
        val label: TextView = v.findViewById(R.id.pLabel)
        val check: ImageView = v.findViewById(R.id.pCheck)
    }
}
