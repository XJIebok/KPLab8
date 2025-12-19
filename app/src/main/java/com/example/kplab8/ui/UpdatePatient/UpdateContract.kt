package com.example.kplab8.ui.UpdatePatient

import android.net.Uri
import com.example.kplab8.data.db.entity.Patient

interface UpdateContract {
    interface View {
        fun showLoading(show: Boolean)
        fun showMessage(message: String)
        fun showPatient(patient: Patient)
        fun showNotFound()
        fun close()

        fun openImagePicker()
        fun setPhotoPreview(uri: Uri?)
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()

        fun onScreenOpened(patientId: Int)
        fun onPickPhotoClicked()
        fun onPhotoPicked(uri: Uri?)
        fun onSaveClicked(nameRaw: String, wardRaw: String)
    }
}