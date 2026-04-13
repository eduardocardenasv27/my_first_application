package com.example.myapplication

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.annotation.RequiresApi
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


class SignupPage : ComponentActivity() {
    private lateinit var auth: FirebaseAuth
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        auth = Firebase.auth
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signup_layout)
        val signupbutton = findViewById<Button>(R.id.SIGNUPREAL)
        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val myname = findViewById<EditText>(R.id.name)
        val birthdateDAY = findViewById<EditText>(R.id.birthdateDAY)
        val birthdateMONTH = findViewById<EditText>(R.id.birthdateMONTH)
        val birthdateYEAR = findViewById<EditText>(R.id.birthdateYEAR)


        signupbutton.setOnClickListener { view ->
            val emailVALUE = email.text.toString().trim()
            val passwordVALUE = password.text.toString().trim()
            val nameVALUE = myname.text.toString().trim()
            val day = birthdateDAY.text.toString()
            val month = birthdateMONTH.text.toString()
            val year = birthdateYEAR.text.toString()
            val dateString = "$day/$month/$year"

            val birthdate = convertToUnix(dateString)

            val startup = Intent(this, MainActivity::class.java)
            if (emailVALUE.isEmpty() || passwordVALUE.isEmpty()) {
                Toast.makeText(
                    baseContext,
                    "No empty forms, please!.",
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                auth.createUserWithEmailAndPassword(emailVALUE, passwordVALUE)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            startActivity(startup)
                            Toast.makeText(
                                baseContext,
                                "Sign up successful!.",
                                Toast.LENGTH_SHORT,
                            ).show()
                            val user = auth.currentUser
                            saveUserProfile(user!!.uid, nameVALUE, emailVALUE, birthdate)
                        } else {
                            val error = task.exception?.message
                            Toast.makeText(baseContext, "Failed: $error", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }
    }
}

private fun saveUserProfile(uid: String, name: String, email: String, birthdate: Long) {
    val userMap = hashMapOf(
        "realname" to name,
        "email" to email,
        "birthdate" to birthdate
    )

    Firebase.database.reference
        .child("users")
        .child(uid)
        .setValue(userMap)
}

@RequiresApi(Build.VERSION_CODES.O)
fun convertToUnix(dateString: String): Long {
    val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
    val date = LocalDate.parse(dateString, formatter)
    return date.atStartOfDay(ZoneId.of("UTC")).toEpochSecond()
}