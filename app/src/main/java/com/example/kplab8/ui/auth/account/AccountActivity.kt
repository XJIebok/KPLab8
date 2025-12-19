package com.example.kplab8.ui.auth.account

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kplab8.R

//class AccountActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_account)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//}
import android.content.Intent
//import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
//import androidx.appcompat.app.AppCompatActivity
//import com.example.kplab8.R
import com.example.kplab8.data.auth.AuthRepository
import com.example.kplab8.ui.auth.login.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class AccountActivity : AppCompatActivity(), AccountContract.View {

    private lateinit var presenter: AccountContract.Presenter

    private lateinit var tvEmail: TextView
    private lateinit var btnChangePassword: Button
    private lateinit var btnLogout: Button
    private lateinit var btnDelete: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account)

        tvEmail = findViewById(R.id.tvEmail)
        btnChangePassword = findViewById(R.id.btnChangePassword)
        btnLogout = findViewById(R.id.btnLogout)
        btnDelete = findViewById(R.id.btnDeleteAccount)

        presenter = AccountPresenter(AuthRepository(FirebaseAuth.getInstance()))
        presenter.attach(this)

        btnChangePassword.setOnClickListener { presenter.onChangePasswordClicked() }
        btnLogout.setOnClickListener { presenter.onLogoutClicked() }
        btnDelete.setOnClickListener { presenter.onDeleteAccountClicked() }

        presenter.onScreenOpened()
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    override fun showEmail(email: String) {
        tvEmail.text = "Email: $email"
    }

    override fun showLoading(show: Boolean) {
        btnChangePassword.isEnabled = !show
        btnLogout.isEnabled = !show
        btnDelete.isEnabled = !show
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun openLoginAndFinish() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun askPasswordInput() {
        val input = EditText(this).apply {
            hint = "Новый пароль"
        }

        AlertDialog.Builder(this)
            .setTitle("Смена пароля")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->
                presenter.onNewPasswordEntered(input.text.toString())
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun askDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Удалить аккаунт?")
            .setMessage("Это действие необратимо.")
            .setPositiveButton("Удалить") { _, _ ->
                presenter.onDeleteConfirmed()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}