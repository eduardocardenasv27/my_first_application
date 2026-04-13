package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class LoginPage : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        auth = Firebase.auth
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_layout)
        val loginbutton = findViewById<Button>(R.id.LOGINREAL)
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        loginbutton.setOnClickListener { view ->
            val emailVALUE = email.text.toString().trim()
            val passwordVALUE = password.text.toString().trim()
            if (emailVALUE.isEmpty() || passwordVALUE.isEmpty())
                Toast.makeText(
                    baseContext,
                    "No empty forms, please!.",
                    Toast.LENGTH_SHORT,
                ).show()
            auth.signInWithEmailAndPassword(emailVALUE, passwordVALUE)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            baseContext,
                            "Authentication successful!.",
                            Toast.LENGTH_SHORT,
                        ).show()
                        val user = auth.currentUser
                        val profile = Intent(this, SignedInPage::class.java)
                        startActivity(profile)
                    } else {
                        val error = task.exception?.message
                        Toast.makeText(baseContext, "Failed: $error", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}