package com.example.prakt_3_room_gaitov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController

class Screen : Fragment() {

    private lateinit var viewModel: SqlViewModel
    private var selectedResultId: Long = 1
    private var selectedDifficultyId: Long = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.screen, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SqlViewModel::class.java]

        val etNick = view.findViewById<EditText>(R.id.nick)
        val spinnerResult = view.findViewById<Spinner>(R.id.spinner22)
        val spinnerDifficulty = view.findViewById<Spinner>(R.id.spinner23)
        val etMistakes = view.findViewById<EditText>(R.id.oshib)
        val etPoints = view.findViewById<EditText>(R.id.ochkov)

        val results = arrayOf("Победа", "Не победа")
        val difficulties = arrayOf("Сложно", "Нормально", "Легко")

        val adapterResult = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, results)
        adapterResult.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerResult.adapter = adapterResult

        val adapterDifficulty = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, difficulties)
        adapterDifficulty.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDifficulty.adapter = adapterDifficulty

        spinnerResult.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedResultId = (position + 1).toLong()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        spinnerDifficulty.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedDifficultyId = (position + 1).toLong()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        val leaveButton = view.findViewById<Button>(R.id.butt_leave)
        val addButton = view.findViewById<Button>(R.id.butt_add)
        val statButton = view.findViewById<Button>(R.id.butt_stat)

        leaveButton.setOnClickListener {
            findNavController().navigate(R.id.to1)
            clearFields(etNick, etMistakes, etPoints)
        }

        addButton.setOnClickListener {
            val nick = etNick.text.toString().trim()
            val mistakesStr = etMistakes.text.toString().trim()
            val pointsStr = etPoints.text.toString().trim()

            if (nick.isEmpty()) {
                Toast.makeText(requireContext(), "Введите имя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mistakes = mistakesStr.toIntOrNull()
            if (mistakes == null || mistakes < 0) {
                Toast.makeText(requireContext(), "Некорректный ввод количества ошибок", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val points = pointsStr.toIntOrNull()
            if (points == null || points < 0) {
                Toast.makeText(requireContext(), "Некорректный ввод количества очков", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newStatistic = Statistic(
                resultId = selectedResultId,
                difficultId = selectedDifficultyId,
                mistakes = mistakes.toLong(),
                points = points.toLong(),
                nick = nick  // Добавляем имя
            )

            viewModel.insertNewStatisticDataInDatabase(newStatistic)

            Toast.makeText(requireContext(), "Статистика добавлена!", Toast.LENGTH_SHORT).show()

            clearFields(etNick, etMistakes, etPoints)
        }

        statButton.setOnClickListener {
            findNavController().navigate(R.id.to3)
            clearFields(etNick, etMistakes, etPoints)
        }
    }

    private fun clearFields(vararg fields: EditText) {
        fields.forEach { it.text.clear() }
    }
}