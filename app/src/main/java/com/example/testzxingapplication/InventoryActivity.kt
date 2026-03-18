package com.example.testzxingapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import com.example.testzxingapplication.databinding.ActivityInventoryBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class InventoryActivity : AppCompatActivity() {
    val db = Firebase.firestore
    private lateinit var binding: ActivityInventoryBinding
    private var lista = ArrayList<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        var selectedProduct = ""
        var selectedColor = ""
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val nombre = intent.getStringExtra("nombre")
        val idEmpleado = intent.getStringExtra("idEmpleado")
        binding.textView.text = nombre

        binding.imageView5.setOnClickListener(){
            if (selectedProduct==""){
                selectedProduct = "Camisa"
                setColors()
            }else{
                selectedColor = "Negro"
                setInvisible()
                leerFirebaseListView(selectedProduct,selectedColor)
            }
        }
        binding.imageView6.setOnClickListener(){
            if (selectedProduct==""){
                selectedProduct = "Camiseta"
                setColors()
            }else{
                selectedColor = "Blanco"
                setInvisible()
                leerFirebaseListView(selectedProduct,selectedColor)
            }
        }
        binding.imageView7.setOnClickListener{
            if (selectedProduct==""){
                selectedProduct = "Pantalon"
                setColors()
            }else{
                selectedColor = "Azul"
                setInvisible()
                leerFirebaseListView(selectedProduct,selectedColor)
            }
        }
        binding.imageView8.setOnClickListener{
            if (selectedProduct==""){
                selectedProduct = "Sudadera"
                setColors()
            }else{
                selectedColor = "Rojo"
                setInvisible()
                leerFirebaseListView(selectedProduct,selectedColor)
            }
        }

    }
    /**REGION SET INVISIBLE*/
    private fun setInvisible() {
        binding.imageView5.visibility = View.GONE
        binding.imageView6.visibility = View.GONE
        binding.imageView7.visibility = View.GONE
        binding.imageView8.visibility = View.GONE
        binding.textViewAsk.visibility = View.GONE
    }
    /**END REGION SET INVISIBLE*/

    /**REGION LEER LIST VIEW Y DARLE FORMATO*/
    fun leerFirebaseListView(selectedProduct:String,selectedColor:String) {
        val productos = db.collection("productos")
        productos.get().addOnSuccessListener { querySnapshot ->
            lista.clear() // Clear the list before adding new data
            for (document in querySnapshot) {
                val producto = document.data?.get("Producto") as? String
                val color = document.data?.get("Color") as? String

                // Apply filtering logic based on selectedProduct and selectedColor
                if (producto != null && color != null &&
                    (selectedProduct == null || producto == selectedProduct) &&
                    (selectedColor == null || color == selectedColor)) {
                    lista.add(String.format("Producto: %s Color: %s Stock: %s Talla: %s",
                        producto, color, document.data?.get("Stock") as? String, document.data?.get("Talla") as? String))
                }
            }

            val adapter = ArrayAdapter(this, R.layout.row, lista)
            binding.listViewProductos.adapter = adapter
        }
    }
    /**END REGION LEER LIST VIEW Y DARLE FORMATO*/

    /**REGION SET COLORES*/
    fun setColors(){
        binding.imageView5.setImageResource(R.drawable.negro)
        binding.imageView6.setImageResource(R.drawable.blanco)
        binding.imageView7.setImageResource(R.drawable.azul)
        binding.imageView8.setImageResource(R.drawable.rojo)
        binding.textViewAsk.text = "Seleccione Color Para Filtrar"
    }
    /**END REGION SET COLORES*/
}