package com.example.prakt_3_room_gaitov

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class Log : Fragment(){

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.log, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emailInput = view.findViewById<EditText>(R.id.email)
        val passwordInput = view.findViewById<EditText>(R.id.password)
        val rememberMe = view.findViewById<CheckBox>(R.id.checkbox2)
        val loginButton = view.findViewById<Button>(R.id.butt_log)

        val prefs = requireActivity().getSharedPreferences("SP", Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("email", "")

        if (!savedEmail.isNullOrEmpty()) {
            emailInput.setText(savedEmail)
            rememberMe.isChecked = true
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Ошибка")
                    .setMessage("Заполните пустые поля")
                    .setPositiveButton("ОК") { dialog, _ -> dialog.dismiss() }
                    .show()
            } else {
                if (rememberMe.isChecked) {
                    val prefs = requireActivity().getSharedPreferences("SP", Context.MODE_PRIVATE)
                    prefs.edit().putString("email", email).apply()
                }
                findNavController().navigate(R.id.to2)
            }
        }
    }
}