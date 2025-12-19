package com.example.kplab8.ui.UpdatePatient

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.SyncStateContract
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kplab8.R
import com.example.kplab8.data.db.AppDatabase
import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import com.example.kplab8.ui.Constants

//class UpdateActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_update)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//}
class UpdateActivity : AppCompatActivity(), UpdateContract.View {

    private var patientId: Int = -1
    private var uriPhoto: Uri? = null

    private lateinit var imgbtn: ImageButton
    private lateinit var etName: EditText
    private lateinit var etWard: EditText
    private lateinit var btnSave: Button

    private lateinit var presenter: UpdateContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_update)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etName = findViewById(R.id.etNamUpdate)
        etWard = findViewById(R.id.etWardUpdate)
        btnSave = findViewById(R.id.btnUpdatePatient)
        imgbtn = findViewById(R.id.photoImageButtonUpdate)

        patientId = intent.getIntExtra(Constants.EXTRA_ITEM_ID, -1)

        // DI вручную
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = PatientsRepository(db.patientsDao())
        presenter = UpdatePresenter(repo)
        presenter.attach(this)

        presenter.onScreenOpened(patientId)

        imgbtn.setOnClickListener { presenter.onPickPhotoClicked() }

        btnSave.setOnClickListener {
            presenter.onSaveClicked(
                nameRaw = etName.text.toString(),
                wardRaw = etWard.text.toString()
            )
        }
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    // ===== View methods =====

    override fun showLoading(show: Boolean) {
        btnSave.isEnabled = !show
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun showPatient(patient: Patient) {
        etName.setText(patient.name)
        etWard.setText(patient.hospitalWard.toString())
    }

    override fun showNotFound() {
        showMessage("Пациент не найден")
        finish()
    }

    override fun close() {
        finish()
    }

    override fun openImagePicker() {
        pickImage.launch(arrayOf("image/*"))
    }

    override fun setPhotoPreview(uri: Uri?) {
        if (uri == null) {
            imgbtn.setImageResource(R.drawable.outline_frame_person_24)
            return
        }
        try {
            imgbtn.setImageURI(uri)
        } catch (e: SecurityException) {
            imgbtn.setImageResource(R.drawable.ic_launcher_foreground)
        }
    }

    // ===== picker =====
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

            presenter.onPhotoPicked(uri)
        }
    }
}