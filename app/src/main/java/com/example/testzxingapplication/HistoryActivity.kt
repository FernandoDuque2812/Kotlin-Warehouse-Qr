package com.example.testzxingapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import com.example.testzxingapplication.databinding.ActivityHistoryBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class HistoryActivity : AppCompatActivity() {
    val db = Firebase.firestore
    private lateinit var binding: ActivityHistoryBinding
    private var lista = ArrayList<String>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val nombre = intent.getStringExtra("nombre")
        val idEmpleado = intent.getStringExtra("idEmpleado")
        binding.textView.text = nombre
        leerFirebaseListView()
    }
    /**REGION LEER LISTA Y DARLE FORMATO*/
    fun leerFirebaseListView(){
            val productos = db.collection("operaciones")
            productos.get().addOnSuccessListener { querySnapshot ->
                for (document in querySnapshot) {
                    val usuario = document.data
                    val empleado=usuario["empleado_id"] as String
                    val idOperacion=usuario["id"] as String
                    val qr=usuario["qr"] as String
                    val tipeOperacion=usuario["tipo_operacion"] as String
                    lista.add(String.format("Empleado: $empleado Referencia: $qr Tipo de Operacion: $tipeOperacion Referencia de Venta: $idOperacion"))

                }
                val adapter = ArrayAdapter(this, R.layout.row,lista)
                binding.listViewOperaciones.adapter = adapter
            }
            Log.d("fer",productos.toString())
        }
    /**END REGION LEER LISTA Y DARLE FORMATO*/
}