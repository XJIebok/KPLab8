package com.example.kplab8.ui.AddPatient

import android.net.Uri

interface AddPatientContract {

    interface View {
        fun showNameError(message: String)
        fun showWardError(message: String)
        fun showLoading(show: Boolean)
        fun showMessage(message: String)
        fun close()
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()
        fun onSaveClicked(nameRaw: String, wardRaw: String, photoUri: Uri?)
    }
}