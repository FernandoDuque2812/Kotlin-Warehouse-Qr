package com.example.testzxingapplication

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.testzxingapplication.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val nombre = intent.getStringExtra("nombre")
        val idEmpleado = intent.getStringExtra("idEmpleado")

        binding.textView.text = nombre

        /**REGION BUTTON LEER QR*/
        binding.button1.setOnClickListener{
            val intent = Intent(this, LeerQrActivity::class.java)
            intent.putExtra("nombre", nombre)
            intent.putExtra("idEmpleado", idEmpleado)
            startActivity(intent)
        }
        /**END REGION BUTTON LEER QR*/

        /**REGION BUTTON GENERAR QR*/
        binding.button3.setOnClickListener{
            val intent = Intent(this,GenerarQrActivity::class.java)
            intent.putExtra("nombre", nombre)
            intent.putExtra("idEmpleado", idEmpleado)
            startActivity(intent)
        }
        /**END REGION BUTTON GENERAR QR*/


        /**REGION BUTTON INVENTARIO DE PRODUCTOS*/
        binding.button2.setOnClickListener{
            val intent = Intent(this,InventoryActivity::class.java)
            intent.putExtra("nombre", nombre)
            intent.putExtra("idEmpleado", idEmpleado)
            startActivity(intent)
        }
        /**END REGION BUTTON INVENTARIO DE PRODUCTOS*/

        /**REGION BUTTON HISTORIAL DE OPERACIONES*/
        binding.button4.setOnClickListener{
            val intent = Intent(this,HistoryActivity::class.java)
            intent.putExtra("nombre", nombre)
            intent.putExtra("idEmpleado", idEmpleado)
            startActivity(intent)
        }
        /**END REGION BUTTON HISTORIAL DE OPERACIONES*/

    }
}