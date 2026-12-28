package com.ringan.launcher

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Satu item RecyclerView = satu halaman penuh (kolom x baris).
 * Halaman dibuat dari daftar item yang di-chunk, jadi halaman kosong tidak mungkin ada.
 */
class PageAdapter(
    private val activity: Activity,
    private val onAppClick: (AppEntry) -> Unit,
    private val onAppLongClick: (AppEntry, View) -> Unit,
    private val onFolderClick: (GridItem.Folder) -> Unit,
    private val onFolderLongClick: (GridItem.Folder, View) -> Unit
) : RecyclerView.Adapter<PageAdapter.PageHolder>() {

    var columns: Int = 4
    var rows: Int = 5

    private var pages: List<List<GridItem>> = emptyList()

    fun setItems(items: List<GridItem>, pageSize: Int) {
        pages = if (pageSize <= 0) emptyList() else items.chunked(pageSize)
        notifyDataSetChanged()
    }

    fun pageCount(): Int = pages.size

    override fun getItemCount(): Int = pages.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageHolder {
        val root = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        return PageHolder(root)
    }

    override fun onBindViewHolder(holder: PageHolder, position: Int) {
        holder.bind(pages[position])
    }

    inner class PageHolder(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        private val inflater = LayoutInflater.from(activity)

        fun bind(items: List<GridItem>) {
            root.removeAllViews()
            var index = 0
            for (r in 0 until rows) {
                val row = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
                }
                for (c in 0 until columns) {
                    if (index < items.size) {
                        val cell = inflater.inflate(R.layout.item_cell, row, false)
                        row.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
                        bindCell(cell, items[index])
                        index++
                    } else {
                        row.addView(Space(activity), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
                    }
                }
                root.addView(row)
            }
        }
    }

    private fun bindCell(cell: View, item: GridItem) {
        val icon = cell.findViewById<ImageView>(R.id.icon)
        val folderPreview = cell.findViewById<LinearLayout>(R.id.folderPreview)
        val label = cell.findViewById<TextView>(R.id.label)

        when (item) {
            is GridItem.App -> {
                icon.visibility = View.VISIBLE
                folderPreview.visibility = View.GONE
                label.text = item.app.label
                IconLoader.load(icon, item.app)
                cell.setOnClickListener { onAppClick(item.app) }
                cell.setOnLongClickListener { v ->
                    onAppLongClick(item.app, v)
                    true
                }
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
                cell.setOnClickListener { onFolderClick(item) }
                cell.setOnLongClickListener { v ->
                    onFolderLongClick(item, v)
                    true
                }
            }
        }
    }
}
