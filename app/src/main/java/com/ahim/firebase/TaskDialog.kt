package com.ahim.firebase

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ahim.firebase.databinding.UploadDialogBinding
import com.google.firebase.database.DatabaseReference
import java.util.Calendar

class TaskDialog(
    private val context: Context,
    private val ref: DatabaseReference,
    private val task: Task?
) {

    fun show() {

        val bind = UploadDialogBinding.inflate(LayoutInflater.from(context))

        val title = if (task == null) "Tambah Tugas Baru" else "Edit Tugas"

        bind.editTextTitleBook.setText(task?.title ?: "")
        bind.editTextDesc.setText(task?.description ?: "")
        bind.editTextRelease.setText(task?.deadline ?: "")

        // Date Picker
        bind.editTextRelease.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(context, { _, y, m, d ->
                bind.editTextRelease.setText("$d/${m + 1}/$y")
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // -- BUAT DIALOG DULU TANPA AUTO DISMISS --
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setView(bind.root)
            .setPositiveButton("Simpan", null)   // <-- null agar tidak auto-close
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        dialog.show()

        // --- HANDLE BUTTON POSITIF SECARA MANUAL ---
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

            val newTitle = bind.editTextTitleBook.text.toString()
            val desc = bind.editTextDesc.text.toString()
            val date = bind.editTextRelease.text.toString()

            if (newTitle.isEmpty() || date.isEmpty()) {
                Toast.makeText(context, "Lengkapi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener   // dialog tidak tertutup
            }

            if (task == null)
                saveNewTask(newTitle, desc, date)
            else
                updateExistingTask(task.id!!, newTitle, desc, date)

            dialog.dismiss() // baru ditutup setelah valid
        }
    }

    private fun saveNewTask(title: String, desc: String, date: String) {
        val id = ref.push().key!!

        val data = Task(
            id = id,
            title = title,
            description = desc,
            deadline = date,
            done = false       // HANYA gunakan "done"
        )

        ref.child(id).setValue(data)
        Toast.makeText(context, "Tugas ditambah", Toast.LENGTH_SHORT).show()
    }

    private fun updateExistingTask(id: String, title: String, desc: String, date: String) {
        val update = mapOf(
            "title" to title,
            "description" to desc,
            "deadline" to date
        )

        ref.child(id).updateChildren(update)
        Toast.makeText(context, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
    }
}
