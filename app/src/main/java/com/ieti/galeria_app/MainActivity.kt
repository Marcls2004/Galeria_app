package com.ieti.galeria_app

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var fotoUri: Uri

    // 1. Lanzador para abrir la galería
    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            imageView.setImageURI(uri)
        }
    }

    // 2. Lanzador para foto miniatura (thumbnail)
    private val takePicturePreview = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap)
        }
    }

    // 3. Lanzador para foto a tamaño completo (full-size)
    private val takeFullPic = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success) {
            // Limpiamos la imagen anterior para forzar que recargue la nueva desde el archivo
            imageView.setImageDrawable(null)
            imageView.setImageURI(fotoUri)
        } else {
            Toast.makeText(this, "Error al guardar la foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        imageView = findViewById(R.id.imageView)
        val selectButton = findViewById<Button>(R.id.selectButton)
        val cameraThumbButton = findViewById<Button>(R.id.cameraThumbButton)
        val cameraFullButton = findViewById<Button>(R.id.cameraFullButton)

        selectButton.setOnClickListener {
            getContent.launch("image/*")
        }

        cameraThumbButton.setOnClickListener {
            takePicturePreview.launch(null)
        }

        cameraFullButton.setOnClickListener {
            // Creamos la carpeta "fotos" en el espacio privado si no existe
            val carpeta = File(filesDir, "fotos")
            carpeta.mkdirs()

            // Creamos el archivo temporal donde la cámara guardará la foto
            val file = File(carpeta, "tmpimage.jpg")

            // Generamos la Uri segura mediante nuestro FileProvider
            fotoUri = FileProvider.getUriForFile(
                this,
                "com.ieti.galeria_app.fileprovider",
                file
            )

            // Lanzamos la cámara pasándole la Uri de destino
            takeFullPic.launch(fotoUri)
        }
    }
}
