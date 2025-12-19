package com.example.kplab8.ui.Main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.example.kplab8.R
import com.example.kplab8.data.db.entity.Patient


//class PatientRecyclerViewAdapter(
//    private val onLongClick: (Patient) -> Unit
//) : RecyclerView.Adapter<PatientRecyclerViewAdapter.PatientRecyclerViewHolder>() {
//
//    private val patients = mutableListOf<Patient>()
//
//    class PatientRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val textview_Name: TextView = itemView.findViewById(R.id.textview_Name)
//        val textview_Ward: TextView = itemView.findViewById(R.id.textview_Ward)
//        val imagebutton_photo: ImageView = itemView.findViewById(R.id.imagebutton_photo)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientRecyclerViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.recyclerview_patient, parent, false)
//        return PatientRecyclerViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: PatientRecyclerViewHolder, position: Int) {
//        val currentItem = patients[position]
//        holder.textview_Name.text = currentItem.name
//        holder.textview_Ward.text = currentItem.hospitalWard.toString()
//
//        val photoString = currentItem.photo
//        if (!photoString.isNullOrEmpty()) {
//            try {
//                holder.imagebutton_photo.setImageURI(photoString.toUri())
//            } catch (e: SecurityException) {
//                holder.imagebutton_photo.setImageResource(R.drawable.ic_launcher_foreground)
//            }
//        } else {
//            holder.imagebutton_photo.setImageResource(R.drawable.outline_frame_person_24)
//        }
//
//        holder.itemView.setOnLongClickListener {
//            onLongClick(currentItem)
//            true
//        }
//    }
//
//    override fun getItemCount(): Int = patients.size
//
//    fun submitList(newList: List<Patient>) {
//        patients.clear()
//        patients.addAll(newList)
//        notifyDataSetChanged()
//    }
//}
class PatientRecyclerViewAdapter(
    private val onLongClick: (Patient) -> Unit
) : RecyclerView.Adapter<PatientRecyclerViewAdapter.PatientRecyclerViewHolder>() {

    private val patients = mutableListOf<Patient>()

    class PatientRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textview_Name: TextView = itemView.findViewById(R.id.textview_Name)
        val textview_Ward: TextView = itemView.findViewById(R.id.textview_Ward)
        val imagebutton_photo: ImageView = itemView.findViewById(R.id.imagebutton_photo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientRecyclerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.recyclerview_patient, parent, false)
        return PatientRecyclerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientRecyclerViewHolder, position: Int) {
        val currentItem = patients[position]

        holder.textview_Name.text = currentItem.name
        holder.textview_Ward.text = currentItem.hospitalWard.toString()

        val photoString = currentItem.photo
        if (!photoString.isNullOrEmpty()) {
            try {
                holder.imagebutton_photo.setImageURI(photoString.toUri())
            } catch (e: SecurityException) {
                holder.imagebutton_photo.setImageResource(R.drawable.outline_frame_person_24)
            }
        } else {
            holder.imagebutton_photo.setImageResource(R.drawable.outline_frame_person_24)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(currentItem)
            true
        }
    }

    override fun getItemCount(): Int = patients.size

    fun submitList(newList: List<Patient>) {
        patients.clear()
        patients.addAll(newList)
        notifyDataSetChanged()
    }
}