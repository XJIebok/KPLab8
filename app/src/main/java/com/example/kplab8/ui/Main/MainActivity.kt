package com.example.kplab8.ui.Main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kplab8.R
import com.example.kplab8.data.db.AppDatabase
import com.example.kplab8.data.db.entity.Patient
import com.example.kplab8.data.repository.PatientsRepository
import com.example.kplab8.ui.AddPatient.AddPatientActivity
import com.example.kplab8.ui.Constants
import com.example.kplab8.ui.ShowPatient.ShowActivity
import com.example.kplab8.ui.UpdatePatient.UpdateActivity
import com.example.kplab8.ui.auth.account.AccountActivity
import com.example.kplab8.ui.showConfirmationDialog
import com.google.firebase.auth.FirebaseAuth

//import com.google.firebase.auth.FirebaseAuth
//import android.util.Log

class MainActivity : AppCompatActivity(), MainContract.View {

    private lateinit var presenter: MainContract.Presenter

    private lateinit var titleTv: TextView
    private lateinit var btnAdd: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnAccount: Button
    private lateinit var recycler: RecyclerView

    private lateinit var adapter: PatientRecyclerViewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, com.example.kplab8.ui.auth.login.LoginActivity::class.java))
            finish()
            return
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //Log.d("AUTH_TEST", "currentUser = ${FirebaseAuth.getInstance().currentUser}")

        // UI refs
        titleTv = findViewById(R.id.test_txt)
        btnAdd = findViewById(R.id.btn_add)
        btnUpdate = findViewById(R.id.btn_update)
        btnAccount = findViewById(R.id.button_test)
        recycler = findViewById(R.id.recyclerview_patients)

        recycler.layoutManager = LinearLayoutManager(this)

        // Adapter создаём один раз
        adapter = PatientRecyclerViewAdapter { patient ->
            presenter.onPatientLongClicked(patient)
        }
        recycler.adapter = adapter

        // ручная сборка зависимостей (без DI)
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = PatientsRepository(db.patientsDao())
        presenter = MainPresenter(repo)

        presenter.attach(this)
        presenter.onScreenOpened()

        // listeners
        titleTv.setOnClickListener { presenter.onTitleClicked(titleTv.text.toString()) }
        btnAdd.setOnClickListener { presenter.onAddClicked() }
        btnUpdate.setOnClickListener { presenter.onUpdateClicked() }
        btnAccount.setOnClickListener { presenter.onAccountClicked() }
    }

    override fun onDestroy() {
        presenter.detach()
        super.onDestroy()
    }

    // ===== View реализации =====

    override fun showPatients(patients: List<Patient>) {
        adapter.submitList(patients)
    }

    override fun showTitleText(text: String) {
        titleTv.text = text
    }

    override fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun showLoading(show: Boolean) {
//        btnAdd.isEnabled = !show
//        btnUpdate.isEnabled = !show
//        btnTest.isEnabled = !show
//        // если есть progressBar: progressBar.isVisible = show
    }

    override fun openAddPatient() {
        startActivity(Intent(this, AddPatientActivity::class.java))
    }

    override fun openAccount() {
        startActivity(Intent(this, AccountActivity::class.java))
    }

    override fun openJsonTest() {
//        startActivity(Intent(this, JSONActivity2::class.java))
    }

    override fun openViewPatient(patientId: Int) {
        startActivity(Intent(this, ShowActivity::class.java).apply {
            putExtra(Constants.EXTRA_ITEM_ID, patientId)
        })
    }

    override fun openEditPatient(patientId: Int) {
        startActivity(Intent(this, UpdateActivity::class.java).apply {
            putExtra(Constants.EXTRA_ITEM_ID, patientId)
        })
    }

    override fun askDeleteConfirmation(patient: Patient) {
        showConfirmationDialog(
            this,
            "Действительно хотите удалить ${patient.name}"
        ) { isConfirmed ->
            if (isConfirmed) presenter.onDeleteConfirmed(patient)
        }
    }

    override fun copyToClipboard(text: String) {
        val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("Copied Text", text)
        clipboardManager.setPrimaryClip(clipData)
        Toast.makeText(this, "Текст скопирован", Toast.LENGTH_SHORT).show()
    }

    override fun showPatientActions(patient: Patient) {
        val options = arrayOf("Просмотр", "Обновление", "Удаление")
        AlertDialog.Builder(this)
            .setTitle(patient.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> presenter.onViewRequested(patient)
                    1 -> presenter.onEditRequested(patient)
                    2 -> askDeleteConfirmation(patient)
                }
            }
            .show()
    }
}
//class MainActivity : AppCompatActivity(), MainContract.View {
//
//    private lateinit var presenter: MainContract.Presenter
//
//    private lateinit var titleTv: TextView
//    private lateinit var btnAdd: Button
//    private lateinit var btnUpdate: Button
//    private lateinit var btnTest: Button
//    private lateinit var recycler: RecyclerView
//
//    private var adapter: PatientRecyclerViewAdapter? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_main)
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//
//        // findViewById
//        titleTv = findViewById(R.id.test_txt)
//        btnAdd = findViewById(R.id.btn_add)
//        btnUpdate = findViewById(R.id.btn_update)
//        //btnTest = findViewById(R.id.button_test)
//        recycler = findViewById(R.id.recyclerview_patients)
//
//        recycler.layoutManager = LinearLayoutManager(this)
//
//
//        // ручная "DI" сборка зависимостей
//        val db = AppDatabase.getDatabase(applicationContext)
//        val repo = PatientsRepository(db.patientsDao())
//        presenter = MainPresenter(repo)
//
//        presenter.attach(this)
//        presenter.onScreenOpened()
//
//        // listeners
//        titleTv.setOnClickListener { presenter.onTitleClicked(titleTv.text.toString()) }
//        btnAdd.setOnClickListener { presenter.onAddClicked() }
//        btnUpdate.setOnClickListener { presenter.onUpdateClicked() }
//        btnTest.setOnClickListener { presenter.onJsonTestClicked() }
//    }
//
//    override fun onDestroy() {
//        presenter.detach()
//        super.onDestroy()
//    }
//
//    // ========== View реализации ==========
//
//    override fun showPatients(patients: List<Patient>) {
//        if (adapter == null) {
//            adapter = PatientRecyclerViewAdapter(
//                { patient -> showPatientActions(patient) }
//            )
//            recycler.adapter = adapter
//        } else {
//            // если твой адаптер не умеет updateList, проще пересоздать
//            adapter = PatientRecyclerViewAdapter(
//                onLongClick = { patient -> showPatientActions(patient) }
//            )
//            recycler.adapter = adapter
//        }
//    }
//
//    override fun showTitleText(text: String) {
//        titleTv.text = text
//    }
//
//    override fun showMessage(message: String) {
//        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
//    }
//
//    override fun showLoading(show: Boolean) {
//        btnAdd.isEnabled = !show
//        btnUpdate.isEnabled = !show
//        btnTest.isEnabled = !show
//        // сюда можно добавить progressBar.isVisible = show
//    }
//
//    override fun openAddPatient() {
//        startActivity(Intent(this, AddPatientActivity::class.java))
//    }
//
//    override fun openJsonTest() {
//        //startActivity(Intent(this, JSONActivity2::class.java))
//    }
//
//    override fun openViewPatient(patientId: Int) {
////        val intent = Intent(this, ShowActivity2::class.java).apply {
////            putExtra(Constants.EXTRA_ITEM_ID, patientId)
////        }
////        startActivity(intent)
//    }
//
//    override fun openEditPatient(patientId: Int) {
////        val intent = Intent(this, UpdateActivity2::class.java).apply {
////            putExtra(Constants.EXTRA_ITEM_ID, patientId)
////        }
////        startActivity(intent)
//    }
//
//    override fun askDeleteConfirmation(patient: Patient) {
//        showConfirmationDialog(
//            this,
//            "Действительно хотите удалить ${patient.name}",
//        ) { isConfirmed ->
//            if (isConfirmed) presenter.onDeleteConfirmed(patient)
//        }
//    }
//
//    override fun copyToClipboard(text: String) {
//        val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
//        val clipData = ClipData.newPlainText("Copied Text", text)
//        clipboardManager.setPrimaryClip(clipData)
//        Toast.makeText(this, "Текст скопирован", Toast.LENGTH_SHORT).show()
//    }
//
//    // ========== UI-диалог действий (это View-уровень) ==========
//
//    private fun showPatientActions(patient: Patient) {
//        val options = arrayOf("Просмотр", "Обновление", "Удаление")
//
//        AlertDialog.Builder(this)
//            .setTitle(patient.name)
//            .setItems(options) { _, which ->
//                when (which) {
//                    0 -> presenter.onViewRequested(patient)
//                    1 -> presenter.onEditRequested(patient)
//                    2 -> askDeleteConfirmation(patient)
//                }
//            }
//            .show()
//    }
//}