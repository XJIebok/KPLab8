package com.example.kplab8.ui.auth.login


interface LoginContract {
    interface View {
        fun showLoading(show: Boolean)
        fun showError(message: String)
        fun openMain()
        fun openRegister()
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()
        fun onAutoLoginCheck()
        fun onLoginClicked(email: String, password: String)
        fun onGoRegisterClicked()
    }
}