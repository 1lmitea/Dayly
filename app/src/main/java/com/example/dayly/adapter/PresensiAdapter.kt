package com.example.dayly.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dayly.R
import com.example.dayly.data.database.Presensi
import com.example.dayly.databinding.ItemPresensiBinding

class PresensiAdapter(private val listPresensi: List<Presensi>) :
    RecyclerView.Adapter<PresensiAdapter.PresensiViewHolder>() {

    inner class PresensiViewHolder(val binding: ItemPresensiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresensiViewHolder {
        val binding = ItemPresensiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PresensiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PresensiViewHolder, position: Int) {
        val item = listPresensi[position]
        holder.binding.tvStatus.text = item.status
        holder.binding.tvTanggal.text = item.tanggal

        // Logika Warna & Ikon berdasarkan Status
        if (item.status.contains("Hadir", true)) {
            // Warna Hijau (Presensi Sukses)
            holder.binding.layoutStatus.setBackgroundColor(Color.parseColor("#C8E6C9")) // Hijau Muda
            holder.binding.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            holder.binding.ivIconStatus.setImageResource(R.drawable.ic_input_presensi) // Ikon Centang
        } else {
            // Warna Kuning/Krem (Sakit/Izin)
            holder.binding.layoutStatus.setBackgroundColor(Color.parseColor("#FFF9C4")) // Kuning Muda
            holder.binding.tvStatus.setTextColor(Color.parseColor("#F57F17"))
            holder.binding.ivIconStatus.setImageResource(R.drawable.ic_menu_history_doc) // Ikon Dokumen/Surat
        }
    }

    override fun getItemCount() = listPresensi.size
}