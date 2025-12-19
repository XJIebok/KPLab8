package com.example.kplab8.ui.UpdatePatient

import android.net.Uri
import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import kotlinx.coroutines.*

class UpdatePresenter(
    private val repo: PatientsRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : UpdateContract.Presenter {

    private var view: UpdateContract.View? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var currentPatient: Patient? = null
    private var newPhotoUri: Uri? = null

    override fun attach(view: UpdateContract.View) {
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
                    currentPatient = patient
                    view?.showPatient(patient)
                    // превью остаётся тем, что в БД
                    view?.setPhotoPreview(patient.photo?.let { Uri.parse(it) })
                }
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка загрузки пациента")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun onPickPhotoClicked() {
        view?.openImagePicker()
    }

    override fun onPhotoPicked(uri: Uri?) {
        newPhotoUri = uri
        view?.setPhotoPreview(uri)
    }

    override fun onSaveClicked(nameRaw: String, wardRaw: String) {
        val old = currentPatient ?: run {
            view?.showNotFound()
            return
        }

        val name = nameRaw.trim()
        if (name.isEmpty()) {
            view?.showMessage("Введите имя пациента")
            return
        }

        val ward = wardRaw.trim()
        val wardInt = ward.toIntOrNull()
        if (ward.isNotEmpty() && wardInt == null) {
            view?.showMessage("Палата должна быть числом")
            return
        }

        // ВАЖНО: если новое фото не выбрали, сохраняем старое
        val finalPhoto = newPhotoUri?.toString() ?: old.photo

        val updated = old.copy(
            name = name,
            hospitalWard = wardInt ?: 0,
            photo = finalPhoto
        )

        view?.showLoading(true)
        scope.launch {
            try {
                withContext(io) { repo.update(updated) }
                view?.showMessage("Пациент ${updated.id} изменён")
                view?.close()
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка сохранения")
            } finally {
                view?.showLoading(false)
            }
        }
    }
}