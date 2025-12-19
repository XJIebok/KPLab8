package com.example.kplab8.ui.auth.login

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kplab8.R

//class LoginActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_login2)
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
//import androidx.appcompat.app.AppCompatActivity
//import com.example.kplab8.R
import com.example.kplab8.data.auth.AuthRepository
import com.example.kplab8.ui.Main.MainActivity
import com.example.kplab8.ui.auth.register.RegisterActivity
//import com.example.kplab8.ui.auth.register.RegisterActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity(), LoginContract.View {

    private lateinit var presenter: LoginContract.Presenter

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnGoRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login2)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnGoRegister = findViewById(R.id.btnGoRegister)

        presenter = LoginPresenter(AuthRepository(FirebaseAuth.getInstance()))
        presenter.attach(this)

        btnLogin.setOnClickListener {
            presenter.onLoginClicked(etEmail.text.toString(), etPassword.text.toString())
        }
        btnGoRegister.setOnClickListener {
            presenter.onGoRegisterClicked()
        }

        presenter.onAutoLoginCheck()
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    override fun showLoading(show: Boolean) {
        btnLogin.isEnabled = !show
        btnGoRegister.isEnabled = !show
    }

    override fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun openRegister() {
        startActivity(Intent(this, RegisterActivity::class.java))
    }
}