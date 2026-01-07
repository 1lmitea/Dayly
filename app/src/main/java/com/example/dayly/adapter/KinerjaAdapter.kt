package com.example.dayly.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dayly.data.database.Kinerja
import com.example.dayly.databinding.ItemKinerjaBinding

class KinerjaAdapter(
    private val listKinerja: List<Kinerja>,
    private val onEditClick: (Kinerja) -> Unit,   // Callback Edit
    private val onDeleteClick: (Kinerja) -> Unit  // Callback Delete
) : RecyclerView.Adapter<KinerjaAdapter.KinerjaViewHolder>() {

    inner class KinerjaViewHolder(val binding: ItemKinerjaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KinerjaViewHolder {
        val binding = ItemKinerjaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KinerjaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KinerjaViewHolder, position: Int) {
        val item = listKinerja[position]

        holder.binding.tvTanggal.text = item.tanggal
        holder.binding.tvKegiatan.text = item.kegiatan
        holder.binding.tvDokumen.text = if(item.dokumen.isNotEmpty()) item.dokumen else "-"
        holder.binding.tvProgres.text = item.progres

        // Aksi Klik Edit
        holder.binding.btnEdit.setOnClickListener {
            onEditClick(item)
        }

        // Aksi Klik Hapus
        holder.binding.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount() = listKinerja.size
}