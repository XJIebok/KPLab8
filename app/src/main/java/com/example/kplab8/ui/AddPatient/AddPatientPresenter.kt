package com.example.kplab8.ui.AddPatient

import android.net.Uri
import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import kotlinx.coroutines.*

class AddPatientPresenter(
    private val repo: PatientsRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : AddPatientContract.Presenter {

    private var view: AddPatientContract.View? = null
    private val presenterScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attach(view: AddPatientContract.View) {
        this.view = view
    }

    override fun detach() {
        view = null
        presenterScope.coroutineContext.cancelChildren() // отменяем активные задачи
    }

    override fun onSaveClicked(nameRaw: String, wardRaw: String, photoUri: Uri?) {
        val name = nameRaw.trim()
        val ward = wardRaw.trim()

        if (name.isEmpty()) {
            view?.showNameError("Введите имя пациента")
            return
        }

        val wardInt = ward.toIntOrNull()
        if (ward.isNotEmpty() && wardInt == null) {
            view?.showWardError("Палата должна быть числом")
            return
        }

        val patient = Patient(
            name = name,
            hospitalWard = wardInt ?: 0,
            photo = photoUri?.toString()
        )

        view?.showLoading(true)
        presenterScope.launch {
            try {
                withContext(dispatcher) { repo.insertPatient(patient) }
                view?.showMessage("Пациент добавлен")
                view?.close()
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка сохранения")
            } finally {
                view?.showLoading(false)
            }
        }
    }
}