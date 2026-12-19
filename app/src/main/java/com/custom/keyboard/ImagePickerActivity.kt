package com.custom.keyboard

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import java.io.File

class ImagePickerActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.getBooleanExtra("pick_bg", false)) {
            val pickIntent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
            startActivityForResult(Intent.createChooser(pickIntent, "Выбери фон"), 100)
        } else {
            Toast.makeText(this, "Включи Moon Keyboard в списке!", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data?.data != null) {
            val uri: Uri = data.data!!
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val file = File(filesDir, "bg.jpg")
                file.outputStream().use { output -> inputStream?.copyTo(output) }
                Toast.makeText(this, "Фон обновлён!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка загрузки фото", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }
}
