package com.example.testzxingapplication

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.addCallback
import androidx.core.view.isGone
import com.example.testzxingapplication.databinding.ActivityLeerQrBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.integration.android.IntentIntegrator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LeerQrActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLeerQrBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeerQrBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        /**REGION INICIALIZAR LA PANTALLA*/
        val nombre = intent.getStringExtra("nombre")
        val idEmpleado = intent.getStringExtra("idEmpleado")
        binding.textView.text = nombre
        binding.imageView.setImageResource(R.drawable.errorlectura)
        binding.textViewHint.text = "ERROR DE LECTURA"
        binding.editTextColor.text = "SIN COLOR"
        binding.editTextSize.text = "SIN TALLA"
        binding.editTextStock.text = "SIN STOCK"
        binding.buttonDevolucion.visibility = View.INVISIBLE
        binding.buttonVenta.visibility = View.INVISIBLE
        initScanner()
        /**END REGION INICIALIZAR*/

        /**REGION BUTTON VENTA
         *
         * */
        binding.buttonVenta.setOnClickListener {
            val stock = binding.editTextStock.text.toString()
            if (stock == "0"){
                Toast.makeText(this,"NO HAY STOCK DISPONIBLE PARA LA VENTA",Toast.LENGTH_SHORT).show()
            }else {
                handleOperation(
                    "Venta",
                    idEmpleado,
                    binding.editTextStock.text.toString()
                )
            }
        }
        /**END REGION BUTTON VENTA
         *
         * * */

        /**REGION BUTTON DEVOLUCION
         *
         * */
        binding.buttonDevolucion.setOnClickListener {
            handleOperation(
                "Devolucion",
                idEmpleado,
                binding.editTextStock.text.toString()
            )
        }
    }
    /**END REGION BUTTON DEVOLUCION
     *
     * */

    /**REGION INICIAR SCANNER
     *
     *
     * */
    private fun initScanner() {
        val integrator = IntentIntegrator(this)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
        integrator.setPrompt("Por Favor acerque el QR al lector")
        integrator.setBeepEnabled(true)
        integrator.initiateScan()
    }

    /**END REGION SCANNER
     *
     * */

    /**REGION ON ACTIVITYRESULT SCANNER*/
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            if (result.contents == null) {
                Toast.makeText(this, "Cancelado", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "El valor escaneado es: ${result.contents} ",
                    Toast.LENGTH_SHORT
                ).show()

                val qrData = result.contents

                Log.d("CONTENTS*****************", qrData)


                val parts = qrData.split(".")

                val producto = parts.getOrNull(1) ?: "Sin producto"
                val color = parts.getOrNull(3) ?: "Sin color"
                val talla = parts.getOrNull(5) ?: "Sin talla"
                val qr = parts.getOrNull(7) ?: "Sin Stock"

                Log.d("PRODUCTO************", "Producto: $producto")
                Log.d("COLOR************", "Color: $color")
                Log.d("SIZE**************", "Talla: $talla")

                pickStockFromDatabase(qr, producto, color, talla) { stock ->
                    changeView(producto, color, talla, stock, qr)
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }
    /**END REGION ON ACTIVITYRESULT SCANNER*/

    /**REGION SET VIEW DE PRODUCTO*/
    fun changeView(producto: String, color: String, size: String, stock: String, qr: String) {
        if (color != null || color == "" && size != null || size == "" && stock == "" && size != null) {

            binding.textViewHint.text = qr
            binding.textViewHint.isGone
            changeImageViewOnProducts(producto)
            binding.editTextColor.text = color
            binding.editTextSize.text = size
            binding.editTextStock.text = stock

        } else {
            Log.e("changeView", "Invalid input: color=$color, size=$size, stock=$stock")
        }
    }
    /**END REGION SET VIEW DE PRODUCTO*/


    /**REGION CAMBIAR IMAGEN DE PRODUCTO*/
    fun changeImageViewOnProducts(producto: String) {
        if (producto == "camiseta" || producto == "Camiseta") {
            binding.imageView.setImageResource(R.drawable.camiseta)
            binding.buttonDevolucion.visibility = View.VISIBLE
            binding.buttonVenta.visibility = View.VISIBLE
        } else if (producto == "camisa" || producto == "Camisa") {
            binding.imageView.setImageResource(R.drawable.camisa)
            binding.buttonDevolucion.visibility = View.VISIBLE
            binding.buttonVenta.visibility = View.VISIBLE
        } else if (producto == "pantalon" || producto == "Pantalon") {
            binding.imageView.setImageResource(R.drawable.pantalon)
            binding.buttonDevolucion.visibility = View.VISIBLE
            binding.buttonVenta.visibility = View.VISIBLE
        } else if (producto == "sudadera" || producto == "Sudadera") {
            binding.imageView.setImageResource(R.drawable.hoodie)
            binding.buttonDevolucion.visibility = View.VISIBLE
            binding.buttonVenta.visibility = View.VISIBLE
        } else {
            binding.imageView.setImageResource(R.drawable.errorlectura)
        }
    }
    /**END REGION CAMBIAR IMAGEN DE PRODUCTO*/

    /**REGION SELECCIONAR STOCK DE LA BASE DE DATOS*/
    fun pickStockFromDatabase(
        qr: String,
        producto: String,
        color: String,
        talla: String,
        callback: (String) -> Unit
    ) {
        // INICIALIZAR CON VALOR POR DEFECTO
        var stock = "SIN STOCK"

        //VALIDACION DE SI ESTA VACIO O NULO
        if (qr.isEmpty() || qr == null) {
            callback(stock) // LLAMAR AL CALLBACK CON EL VALOR NULO
        } else {
            // USAR FIRESTORE OnCompleteListener
            db.collection("productos")
                .whereEqualTo("Qr", qr)
                .get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val documents = task.result
                        if (documents.isEmpty) {
                            Log.d("QrValue**************", "QR NO ENCONTRADO")
                        } else {
                            val document = documents.documents[0]
                            stock = document.getString("Stock").toString()
                            Log.d("QrValueAux**************", "$stock")
                        }
                    } else {
                        Log.w("QrValue", "Error getting documents:", task.exception)
                    }
                    callback(stock)
                }
        }
    }
    /**END REGION SELECCIONAR STOCK DE LA BASE DE DATOS*/

    /**REGION MANEJAR OPERACION*/
    private fun handleOperation(tipoOperacion: String, idEmpleado: String?, stock: String) {
        val qrReference = binding.textViewHint.text.toString()
        val empleadoId = idEmpleado ?: ""
        Log.d("HANDLE STOCK","$tipoOperacion y $idEmpleado y $stock")
        adjustStock(tipoOperacion, stock)

        val operation = hashMapOf(
            "id" to "",
            "empleado_id" to empleadoId,
            "tipo_operacion" to tipoOperacion,
            "qr" to qrReference
        )

        db.collection("operaciones")
            .add(operation)
            .addOnSuccessListener { documentReference ->
                db.collection("operaciones").document(documentReference.id)
                    .update("id", documentReference.id)
                    .addOnSuccessListener {
                        Log.d("Firestore", "Document updated with ID: ${documentReference.id}")
                        Toast.makeText(
                            this,
                            "$tipoOperacion registrada exitosamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { e ->
                        Log.w("Firestore", "Error updating document", e)
                        Toast.makeText(this, "Error al actualizar la operación", Toast.LENGTH_SHORT)
                            .show()
                    }
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error adding document", e)
                Toast.makeText(this, "Error al registrar la operación", Toast.LENGTH_SHORT).show()
            }
    }
    /**END REGION MANEJAR OPERACION*/

    /**REGION AJUSTAR STOCK*/
    fun adjustStock(tipoOperacion: String, stockString: String ) {
        val stock = stockString.toInt()
        val qrReference = binding.textViewHint.text.toString()
        Log.d("USANDO STOCK","NUEVO STOCK $stock y $qrReference")
        if (tipoOperacion == "Venta") {
            val newStock = stock - 1
            updateStockFirestore(newStock, qrReference)
        } else if (tipoOperacion == "Devolucion") {
            val newStock = stock + 1
            updateStockFirestore(newStock, qrReference)
        }

    }
    /**END REGION AJUSTAR STOCK*/
    /**REGION ACTUALIZAR STOCK*/
    private fun updateStockFirestore(newStock: Int, qrReference: String) {
        db.collection("productos")
            .whereEqualTo("Qr", qrReference)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_SHORT).show()
                } else {
                    val document = documents.documents[0]
                    val productId = document.id
                    Log.d("AJUSTAR STOCK","STOCK EL USO FWEJIFEKJDKLFEMLFEJFEOK")
                    db.collection("productos")
                        .document(productId)
                        .update("Stock", "$newStock")
                        .addOnSuccessListener {
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Error al ajustar el stock", Toast.LENGTH_SHORT)
                                .show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Fallo en la conexión con Firestore", Toast.LENGTH_SHORT)
                    .show()
            }
    }
    /**END REGION ACTUALIZAR STOCK*/
}