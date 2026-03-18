package com.example.testzxingapplication

import android.R
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.testzxingapplication.databinding.ActivityGenerarQrBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

class GenerarQrActivity : AppCompatActivity() {
    val db = Firebase.firestore

    private lateinit var binding: ActivityGenerarQrBinding

    val listaProductos= listOf("Camiseta","Sudadera","Camisa","Pantalon")
    val listaSize= listOf("S","M","L","XL")
    val listaColor= listOf("Negro","Blanco","Rojo","Azul")

    /**REGION ON CREATE*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGenerarQrBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nombre = intent.getStringExtra("nombre")

        /**NO SE UTILIZA LA VARIABLE idEmpleado
         * PERO HAY UNA POSIBLE APLICACION A FUTURO DE LA APLICACION
         * VER QUE EMPLEADO A CREADO QUE PRODUCTOS*/
        val idEmpleado = intent.getStringExtra("idEmpleado")

        binding.textView.text = nombre


        var opcionesProductos = binding.spinnerArticulo
        val adaptadorProductos = ArrayAdapter(this, R.layout.simple_spinner_item,listaProductos)
        opcionesProductos.adapter=adaptadorProductos

        var opcionesSize = binding.spinnerSize
        val adaptadorSize = ArrayAdapter(this,android.R.layout.simple_spinner_item,listaSize)
        opcionesSize.adapter=adaptadorSize

        var opcionesColor = binding.spinnerColor
        val adaptadorColor = ArrayAdapter(this,android.R.layout.simple_spinner_item,listaColor)
        opcionesColor.adapter=adaptadorColor

        binding.buttonGenerar.setOnClickListener {
            val stockString = binding.editTextStock.text.toString()
            if (stockString.isNotEmpty() && stockString.toIntOrNull() != null) {
                val stock = stockString.toInt()

                if (stock >= 0) {
                    val pickArticle = binding.spinnerArticulo.selectedItemPosition
                    val valorSeleccionadoArticle = listaProductos[pickArticle]

                    val pickColor = binding.spinnerColor.selectedItemPosition
                    val valorSeleccionadoColor = listaColor[pickColor]

                    val pickSize = binding.spinnerSize.selectedItemPosition
                    val valorSeleccionadoSize = listaSize[pickSize]

                    binding.buttonGenerar.visibility = View.INVISIBLE
                    binding.spinnerColor.visibility = View.INVISIBLE
                    binding.spinnerArticulo.visibility = View.INVISIBLE
                    binding.spinnerSize.visibility = View.INVISIBLE
                    binding.editTextStock.visibility = View.INVISIBLE
                    binding.textViewColor.visibility = View.INVISIBLE
                    binding.textViewArticulo.visibility = View.INVISIBLE
                    binding.textViewSize.visibility = View.INVISIBLE

                    val qr = crearStringQr(
                        valorSeleccionadoArticle,
                        valorSeleccionadoColor,
                        valorSeleccionadoSize
                    )

                    accessProductAvailability(qr) { isAvailable ->
                        if (isAvailable) {
                            val qrCodeBitmap = generateQRCode(
                                valorSeleccionadoArticle,
                                valorSeleccionadoColor,
                                valorSeleccionadoSize,
                                qr
                            )
                            binding.imageViewQR.setImageBitmap(qrCodeBitmap)
                            binding.imageViewQR.visibility = View.VISIBLE
                            binding.textViewStock.text = "NUEVO ARTICULO AÑADIDO A LA BASE DE DATOS"
                        } else {
                            // Handle the case when the product already exists
                            binding.textViewStock.text = "EL ARTICULO YA EXISTE"
                            binding.imageViewQR.setImageResource(com.example.testzxingapplication.R.drawable.errorgenerar)
                            binding.imageViewQR.visibility = View.VISIBLE
                            Toast.makeText(this, "Product already exists", Toast.LENGTH_SHORT).show()
                        }
                    }
                }else{
                    Toast.makeText(this, "EL STOCK TIENE QUE SER UN NUMERO MAYOR IGUAL A 0", Toast.LENGTH_SHORT).show()
                }
            }else{
                Toast.makeText(this, "EL STOCK TIENE QUE SER UN NUMERO MAYOR IGUAL A 0", Toast.LENGTH_SHORT).show()
            }
        }
    }
    /**END REGION ON CREATE*/

    /**REGION GENERAR CODIGO QR*/
    @Throws(WriterException::class)
    private fun generateQRCode(producto: String,color: String,talla: String,qr: String): Bitmap {
        val stock = binding.editTextStock.text
        val content = "Producto:.$producto" +
                ".Color:.$color" +
                ".Talla:.$talla" +
                ".Qr:.$qr"

        val writer = QRCodeWriter()
        val matrix = writer.encode(
            content,
            BarcodeFormat.QR_CODE,
            500,
            500
        ) // Adjust width and height as needed
        val width = matrix.width
        val height = matrix.height
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        addProductFirebase(producto,color,talla,qr,stock.toString())
        return bmp
    }
    /**END REGION GENERAR CODIGO QR*/

    /**REGION AÑADIR PRODUCTO A BASE DE DATOS*/
    fun addProductFirebase(nombre:String,password:String,activo:String,qr:String,stock:String){
        // Crear un Nuevo Usuario
        val product = hashMapOf(
            "Producto" to nombre,
            "Color" to password,
            "Talla" to activo,
            "Stock" to stock,
            "Qr" to qr
        )
        // Añadir el nuevo registro de Productos
        db.collection("productos")
            .add(product)
            .addOnSuccessListener { documentReference ->
                Log.d(ContentValues.TAG, "DocumentSnapshot added with ID: ${documentReference.id}")
            }
            .addOnFailureListener { e ->
                Log.w(ContentValues.TAG, "Error adding document", e)
            }
    }
    /**END REGION AÑADIR PRODUCTO A LA BASE DE DATOS*/

    /**REGION CREAR REFERENCIA QR*/
    fun crearStringQr(producto:String,color:String,talla:String):String{
        var qrProducto:String
        var qrColor:String
        var qrSize:String

        if (producto=="camiseta"||producto=="Camiseta"){
            qrProducto = "01"
        }else if (producto=="camisa"||producto=="Camisa"){
            qrProducto = "02"
        }else if (producto=="pantalon"||producto=="Pantalon"){
            qrProducto = "03"
        }else if (producto=="sudadera"||producto=="Sudadera"){
            qrProducto = "04"
        }else{
            qrProducto = "00"
        }
        if (talla=="s"||talla=="S"){
            qrSize = "00"
        }else if (talla=="m"||talla=="M"){
            qrSize = "01"
        }else if (talla=="l"||talla=="L"){
            qrSize = "10"
        }else if (talla=="xl"||talla=="XL"){
            qrSize = "11"
        }else{
            qrSize = "22"
        }
        if (color=="blanco"||color=="Blanco"){
            qrColor = "255255255"
        }else if (color=="negro"||color=="Negro"){
            qrColor = "000000000"
        }else if (color=="rojo"||color=="Rojo"){
            qrColor = "255000000"
        }else if (color=="azul"||color=="Azul"){
            qrColor = "000000128"
        }else{
            qrColor = "951951951"
        }
        val qrVal = "$qrProducto$qrColor$qrSize"
        return qrVal
    }
    /**END REGION CREAR REFERENCIA QR*/

    /**REGION COMPROBACION DISPONIBILIDAD DEL PRODUCTO*/
    fun accessProductAvailability(qr: String, callback: (Boolean) -> Unit) {
        db.collection("productos")
            .whereEqualTo("Qr", qr)
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val documents = task.result
                    if (documents.isEmpty) {
                        // Product not found, it's available for registration
                        callback(true)
                    } else {
                        val document = documents.documents[0]
                        val existingQr = document.getString("Qr")
                        if (existingQr.equals(qr)) {
                            callback(false) // Product already exists
                        } else {
                            // Handle unexpected scenario, throw custom exception
                            throw RuntimeException("Unexpected QR code mismatch in Firestore")
                        }
                    }
                } else {
                    // Handle general Firestore errors
                    Log.e("Firestore", "Error fetching product availability: ${task.exception}")
                    callback(false) // Or handle the error differently
                }
            }
    }
    /**END REGION COMPROBACION DISPONIBILIDAD DEL PRODUCTO*/
}
