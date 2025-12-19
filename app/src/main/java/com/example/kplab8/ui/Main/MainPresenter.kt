package com.example.kplab8.ui.Main

import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import kotlinx.coroutines.*

class MainPresenter(
    private val repo: PatientsRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : MainContract.Presenter {

    private var view: MainContract.View? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attach(view: MainContract.View) {
        this.view = view
    }

    override fun detach() {
        view = null
        scope.coroutineContext.cancelChildren()
    }

    override fun onScreenOpened() {
        // можно авто-загрузку сделать
        loadPatients()
    }

    override fun onAddClicked() {
        view?.openAddPatient()
    }

    override fun onJsonTestClicked() {
        view?.openJsonTest()
        // если хочешь как у тебя: после перехода обновить title текстом из БД
        loadPatients { patients ->
            view?.showTitleText(patients.toString())
        }
    }

    override fun onUpdateClicked() {
        loadPatients()
    }

    override fun onTitleClicked(currentText: String) {
        view?.copyToClipboard(currentText)
    }

    private fun loadPatients(onLoaded: ((List<Patient>) -> Unit)? = null) {
        view?.showLoading(true)
        scope.launch {
            try {
                val patients = withContext(io) { repo.getAll() }
                view?.showPatients(patients)
                onLoaded?.invoke(patients)
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка загрузки пациентов")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun onPatientActionsRequested(patient: Patient) {
        // Решение какое действие выбрать делается в View (диалог)
        // Presenter тут только “разрешает” и отдаёт управление View
        // Можно оставить пустым, либо использовать как “хук”.
    }

    override fun onDeleteConfirmed(patient: Patient) {
        view?.showLoading(true)
        scope.launch {
            try {
                withContext(io) { repo.delete(patient) }
                view?.showMessage("Удалено: ${patient.name}")
                loadPatients()
            } catch (e: Exception) {
                view?.showMessage(e.message ?: "Ошибка удаления")
            } finally {
                view?.showLoading(false)
            }
        }
    }

    override fun onViewRequested(patient: Patient) {
        view?.openViewPatient(patient.id)
    }

    override fun onEditRequested(patient: Patient) {
        view?.openEditPatient(patient.id)
    }

    override fun onPatientLongClicked(patient: Patient) {
        view?.showPatientActions(patient)
    }
}