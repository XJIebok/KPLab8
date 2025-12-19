package com.example.kplab8.ui.ShowPatient


import android.net.Uri
import com.example.kplab8.data.repository.PatientsRepository
import kotlinx.coroutines.*

class ShowPresenter(
    private val repo: PatientsRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ShowContract.Presenter {

    private var view: ShowContract.View? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attach(view: ShowContract.View) {
        this.view = view
    }

    override fun detach() {
        view = null
        scope.coroutineContext.cancelChildren()
    }

    override fun onScreenOpened(patientId: Int) {
        if (patientId <= 0) {
            view?.showNotFound()
            return
        }

        view?.showLoading(true)
        scope.launch {
            try {
                val patient = withContext(io) { repo.getPatientById(patientId) }
                if (patient == null) {
                    view?.showNotFound()
                } else {
                    view?.showPatient(patient)
                    view?.setPhoto(patient.photo?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
                }
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка загрузки пациента")
            } finally {
                view?.showLoading(false)
            }
        }
    }
}