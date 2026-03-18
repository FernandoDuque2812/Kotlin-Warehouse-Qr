package com.example.testzxingapplication

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.example.testzxingapplication.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.integration.android.IntentIntegrator

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        /**REGION LOG IN*/
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        binding.buttonLogIn.setOnClickListener {
            val employeeId = binding.editTextUser.text.toString()
            val password = binding.editTextTextPassword.text.toString()


            db.collection("empleados")
                .whereEqualTo("empleado_id", employeeId)
                .get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        // Usuario no encontrado
                    } else {
                        val document = documents.documents[0]
                        val storedPassword = document.getString("password")
                        if (storedPassword.equals(password)){
                            Toast.makeText(this, "¡Inicio de sesión exitoso!", Toast.LENGTH_SHORT).show()
                            val name = document.getString("nombre")
                            val idEmpleado = document.getString("empleado_id")
                            val intent = Intent(this, MenuActivity::class.java)
                            intent.putExtra("nombre", name)
                            intent.putExtra("idEmpleado", idEmpleado)
                            startActivity(intent)
                        }else{
                            Toast.makeText(this, "!USUARIO O CONTRASEÑA INVALIDO!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
        }
        /**END REGION LOG IN*/
    }
}
