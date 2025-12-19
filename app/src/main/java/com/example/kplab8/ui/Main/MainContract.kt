package com.example.kplab8.ui.Main

import com.example.kplab8.data.db.entity.Patient


interface MainContract {

    interface View {
        fun showPatients(patients: List<Patient>)
        fun showTitleText(text: String)
        fun showMessage(message: String)
        fun showLoading(show: Boolean)

        // UI-действия (навигация/диалоги) остаются во View:
        fun openAddPatient()
        fun openAccount()
        fun openJsonTest()
        fun openViewPatient(patientId: Int)
        fun openEditPatient(patientId: Int)
        fun askDeleteConfirmation(patient: Patient)
        fun copyToClipboard(text: String)
        fun showPatientActions(patient: Patient)
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()

        fun onScreenOpened()
        fun onAddClicked()
        fun onAccountClicked()
        fun onUpdateClicked()
        fun onTitleClicked(currentText: String)

        fun onPatientActionsRequested(patient: Patient)
        fun onDeleteConfirmed(patient: Patient)
        fun onViewRequested(patient: Patient)
        fun onEditRequested(patient: Patient)
        fun onPatientLongClicked(patient: Patient)
    }
}