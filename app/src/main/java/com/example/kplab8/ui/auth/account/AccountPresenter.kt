package com.example.kplab8.ui.auth.account

import com.example.kplab8.data.auth.AuthRepository
import kotlinx.coroutines.*

class AccountPresenter(
    private val repo: AuthRepository
) : AccountContract.Presenter {

    private var view: AccountContract.View? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attach(view: AccountContract.View) {
        this.view = view
    }

    override fun detach() {
        view = null
        scope.coroutineContext.cancelChildren()
    }

    override fun onScreenOpened() {
        val user = repo.currentUser()
        if (user == null) {
            view?.openLoginAndFinish()
            return
        }
        view?.showEmail(user.email ?: "(email не указан)")
    }

    override fun onLogoutClicked() {
        repo.signOut()
        view?.openLoginAndFinish()
    }

    override fun onChangePasswordClicked() {
        view?.askPasswordInput()
    }

    override fun onNewPasswordEntered(newPassword: String) {
        val p = newPassword.trim()
        if (p.length < 6) {
            view?.showMessage("Пароль должен быть минимум 6 символов")
            return
        }

        view?.showLoading(true)
        scope.launch {
            val result = repo.updatePassword(p)
            view?.showLoading(false)

            result.onSuccess {
                view?.showMessage("Пароль обновлён")
            }.onFailure { e ->
                // Частый кейс: Firebase требует “recent login”
                val msg = e.message ?: "Ошибка смены пароля"
                view?.showMessage(msg)
            }
        }
    }

    override fun onDeleteAccountClicked() {
        view?.askDeleteConfirmation()
    }

    override fun onDeleteConfirmed() {
        view?.showLoading(true)
        scope.launch {
            val result = repo.deleteAccount()
            view?.showLoading(false)

            result.onSuccess {
                view?.showMessage("Аккаунт удалён")
                view?.openLoginAndFinish()
            }.onFailure { e ->
                val msg = e.message ?: "Ошибка удаления аккаунта"
                view?.showMessage(msg)
            }
        }
    }
}