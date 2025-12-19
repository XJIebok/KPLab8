package com.example.kplab8.ui.ShowPatient

import android.net.Uri
import com.example.kplab8.data.db.entity.Patient


interface ShowContract {

    interface View {
        fun showLoading(show: Boolean)
        fun showMessage(message: String)
        fun showPatient(patient: Patient)
        fun showNotFound()
        fun setPhoto(uri: Uri?)
        fun close()
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()
        fun onScreenOpened(patientId: Int)
    }
}