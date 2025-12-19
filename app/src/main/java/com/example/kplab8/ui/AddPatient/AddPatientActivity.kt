package com.example.kplab8.ui.AddPatient

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kplab8.R
import com.example.kplab8.data.db.AppDatabase
import com.example.kplab8.data.repository.PatientsRepository

class AddPatientActivity : AppCompatActivity(), AddPatientContract.View {
    private var uriPhoto: Uri? = null
    private lateinit var imgbtn: ImageButton

    private lateinit var presenter: AddPatientContract.Presenter

    private lateinit var etName: EditText
    private lateinit var etWard: EditText
    private lateinit var btnSave: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_patient)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // UI refs
        etName = findViewById(R.id.add_Name)
        etWard = findViewById(R.id.add_Ward)
        btnSave = findViewById(R.id.add_btn_Patient)
        imgbtn = findViewById(R.id.add_photoImageButton)

        // DI вручную (минимально)
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = PatientsRepository(db.patientsDao())
        presenter = AddPatientPresenter(repo)

        presenter.attach(this)

        imgbtn.setOnClickListener { pickImageFromGallery() }

        btnSave.setOnClickListener {
            presenter.onSaveClicked(
                nameRaw = etName.text.toString(),
                wardRaw = etWard.text.toString(),
                photoUri = uriPhoto
            )
        }
    }
    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    // View methods
    override fun showNameError(message: String) {
        etName.error = message
    }

    override fun showWardError(message: String) {
        etWard.error = message
    }

    override fun showLoading(show: Boolean) {
        btnSave.isEnabled = !show
        // если есть progressBar: progressBar.isVisible = show
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun close() {
        finish()
    }

    // Image picker как у тебя (оставляем в UI)
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            uriPhoto = uri
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
            imgbtn.setImageURI(uri)
        }
    }

    private fun pickImageFromGallery() {
        pickImage.launch(arrayOf("image/*"))
    }
}