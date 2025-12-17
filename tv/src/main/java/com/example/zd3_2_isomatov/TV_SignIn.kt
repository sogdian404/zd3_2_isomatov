package com.example.zd3_2_isomatov

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.core.content.edit
import com.google.android.material.snackbar.Snackbar
const val PREFS = "LoginPrefs"
const val KEY_EMAIL = "Email"
const val KEY_PASSWORD = "Password"
class TV_SignIn : Activity() {
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var email:EditText
    private lateinit var password:EditText
    private lateinit var login:Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tv_sign_in)
        sharedPreferences = getSharedPreferences(PREFS, MODE_PRIVATE)

        email=findViewById(R.id.email)
        password=findViewById(R.id.password)
        login=findViewById(R.id.login)

        val savedEmail = sharedPreferences.getString(KEY_EMAIL, "")
        val savedPassword = sharedPreferences.getString(KEY_PASSWORD, "")

        email.setText(savedEmail)
        password.setText(savedPassword)

        login.setOnClickListener{
            if (email.text.toString().isNotEmpty() && password.text.toString().isNotEmpty())
            {
                sharedPreferences.edit {
                    putString(KEY_EMAIL, email.text.toString())
                    putString(KEY_PASSWORD, password.text.toString())
                    apply()
                }
                val intent=Intent(this,TV_5::class.java)
                startActivity(intent)
                finish()
            }
            else
            {
                Snackbar.make(login, "Есть пустые поля", Snackbar.LENGTH_SHORT).show()
            }
        }


    }




}