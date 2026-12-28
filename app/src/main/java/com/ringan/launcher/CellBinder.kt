package com.ringan.launcher

import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Mengisi satu sel (ikon + label, atau pratinjau folder) dari sebuah [GridItem]. */
object CellBinder {

    fun bind(cell: View, item: GridItem, onClick: (GridItem) -> Unit, onLongClick: (GridItem) -> Unit) {
        val icon = cell.findViewById<ImageView>(R.id.icon)
        val folderPreview = cell.findViewById<LinearLayout>(R.id.folderPreview)
        val label = cell.findViewById<TextView>(R.id.label)
        icon.alpha = 1f

        when (item) {
            is GridItem.App -> {
                icon.visibility = View.VISIBLE
                folderPreview.visibility = View.GONE
                label.text = item.app.label
                IconLoader.load(icon, item.app)
            }
            is GridItem.Folder -> {
                label.text = item.name
                if (item.apps.isEmpty()) {
                    icon.visibility = View.VISIBLE
                    folderPreview.visibility = View.GONE
                    icon.tag = null
                    icon.setImageResource(R.drawable.ic_folder)
                } else {
                    icon.visibility = View.GONE
                    folderPreview.visibility = View.VISIBLE
                    val minis = listOf(
                        folderPreview.findViewById<ImageView>(R.id.mini0),
                        folderPreview.findViewById<ImageView>(R.id.mini1),
                        folderPreview.findViewById<ImageView>(R.id.mini2),
                        folderPreview.findViewById<ImageView>(R.id.mini3)
                    )
                    for (i in minis.indices) {
                        val m = minis[i]
                        if (i < item.apps.size && i < 4) {
                            m.visibility = View.VISIBLE
                            IconLoader.load(m, item.apps[i])
                        } else {
                            m.visibility = View.INVISIBLE
                            m.tag = null
                            m.setImageDrawable(null)
                        }
                    }
                }
            }
        }
        cell.setOnClickListener { onClick(item) }
        cell.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }
}
