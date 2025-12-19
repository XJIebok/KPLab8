package com.example.kplab8.ui.ShowPatient

import android.net.Uri
import android.os.Bundle
import android.widget.*
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kplab8.R
import com.example.kplab8.data.db.AppDatabase
import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import com.example.kplab8.ui.Constants

//class ShowActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_show)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//}
class ShowActivity : AppCompatActivity(), ShowContract.View {

    private var patientId: Int = -1

    private lateinit var tvName: TextView
    private lateinit var tvWard: TextView
    private lateinit var tvID: TextView
    private lateinit var img: ImageView

    private lateinit var presenter: ShowContract.Presenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_show)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvName = findViewById(R.id.tvName)
        tvWard = findViewById(R.id.tvWard)
        tvID = findViewById(R.id.tvId)
        img = findViewById(R.id.photoImageVIew)

        patientId = intent.getIntExtra(Constants.EXTRA_ITEM_ID, -1)

        // ручная "DI"
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = PatientsRepository(db.patientsDao())
        presenter = ShowPresenter(repo)

        presenter.attach(this)
        presenter.onScreenOpened(patientId)
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    // ===== View methods =====

    override fun showLoading(show: Boolean) {
        // если есть progressBar: progressBar.isVisible = show
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun showPatient(patient: Patient) {
        tvName.text = patient.name
        tvWard.text = patient.hospitalWard.toString()
        tvID.text = patient.id.toString()
    }

    override fun showNotFound() {
        showMessage("Пациент не найден")
        finish()
    }

    override fun setPhoto(uri: Uri?) {
        if (uri == null) {
            img.setImageResource(R.drawable.outline_frame_person_24)
            return
        }
        try {
            img.setImageURI(uri)
        } catch (e: SecurityException) {
            img.setImageResource(R.drawable.ic_launcher_foreground)
        }
    }

    override fun close() {
        finish()
    }
}