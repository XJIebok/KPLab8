package com.example.kplab8.ui.auth.login

import com.example.kplab8.data.auth.AuthRepository
import kotlinx.coroutines.*

class LoginPresenter(
    private val repo: AuthRepository
) : LoginContract.Presenter {

    private var view: LoginContract.View? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun attach(view: LoginContract.View) { this.view = view }

    override fun detach() {
        view = null
        scope.coroutineContext.cancelChildren()
    }

    override fun onAutoLoginCheck() {
        if (repo.currentUser() != null) view?.openMain()
    }

    override fun onGoRegisterClicked() {
        view?.openRegister()
    }

    override fun onLoginClicked(email: String, password: String) {
        val e = email.trim()
        val p = password.trim()

        if (e.isEmpty() || p.isEmpty()) {
            view?.showError("Введите email и пароль")
            return
        }

        view?.showLoading(true)
        scope.launch {
            val result = repo.signIn(e, p)
            view?.showLoading(false)

            result.onSuccess { view?.openMain() }
                .onFailure { view?.showError(it.message ?: "Ошибка входа") }
        }
    }
}