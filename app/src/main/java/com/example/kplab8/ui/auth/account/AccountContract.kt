package com.example.kplab8.ui.auth.account

interface AccountContract {

    interface View {
        fun showEmail(email: String)
        fun showLoading(show: Boolean)
        fun showMessage(message: String)

        fun openLoginAndFinish()
        fun askPasswordInput()
        fun askDeleteConfirmation()
    }

    interface Presenter {
        fun attach(view: View)
        fun detach()

        fun onScreenOpened()
        fun onLogoutClicked()
        fun onChangePasswordClicked()
        fun onNewPasswordEntered(newPassword: String)
        fun onDeleteAccountClicked()
        fun onDeleteConfirmed()
    }
}