package com.example.myapplication

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresApi
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database
import org.w3c.dom.Text
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


class SignedInPage : ComponentActivity() {
    private lateinit var database: DatabaseReference
    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(ExperimentalTime::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        database = Firebase.database.reference
        val user = Firebase.auth.currentUser
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signedin_layout)
        val textView7 = findViewById<TextView>(R.id.textView7)
        val logout = findViewById<Button>(R.id.logout)

        Firebase.database.reference
            .child("users")
            .child(user!!.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val email = snapshot.child("email").value.toString()
                    val realname = snapshot.child("realname").value.toString()
                    val birthdateUnix = snapshot.child("birthdate").value as Long
                    val currentTime = java.time.Instant.now().epochSecond
                    val age = (currentTime - birthdateUnix)/31536000
                    textView7.text = "According to our data, your name is $realname, your e-mail is $email, and you are $age years old! Fascinating!"
                }
            }
            .addOnFailureListener {
                textView7.text = "EPIC FAIL. data not lodade"
            }

        logout.setOnClickListener {
            Firebase.auth.signOut()
            val startup = Intent(this, MainActivity::class.java)
            startActivity(startup)
        }

    }
}
