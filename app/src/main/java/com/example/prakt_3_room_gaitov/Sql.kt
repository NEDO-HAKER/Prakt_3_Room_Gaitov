package com.example.prakt_3_room_gaitov

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

private const val REQUEST_CONTACT = 1
private const val REQUEST_PERMISSION_CALL = 2

class Sql : Fragment() {

    private lateinit var viewModel: SqlViewModel
    private lateinit var adapter: StatisticsAdapter

    private lateinit var btnChooseSuspect: Button
    private lateinit var btnSendReport: Button
    private lateinit var btnCallSuspect: Button

    private var currentStatistic: StatisticInfoTuple? = null
    private var currentContactId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.sql, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SqlViewModel::class.java]

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val btnBack = view.findViewById<Button>(R.id.butt_back)

        btnChooseSuspect = view.findViewById(R.id.btn_choose_suspect)
        btnSendReport = view.findViewById(R.id.btn_send_report)
        btnCallSuspect = view.findViewById(R.id.btn_call_suspect)

        adapter = StatisticsAdapter { statistic ->
            currentStatistic = statistic
            updateUI()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewModel.loadStatistics()

        viewModel.statistics.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            if (currentStatistic == null && list.isNotEmpty()) {
                currentStatistic = list.first()
                updateUI()
            }
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onStart() {
        super.onStart()

        btnSendReport.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crime_report_subject))
            }
            val chooserIntent = Intent.createChooser(intent, getString(R.string.send_report))
            startActivity(chooserIntent)
        }

        val pickContactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        val packageManager = requireActivity().packageManager
        val resolvedActivity = packageManager.resolveActivity(
            pickContactIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )

        btnChooseSuspect.apply {
            setOnClickListener {
                startActivityForResult(pickContactIntent, REQUEST_CONTACT)
            }
            isEnabled = resolvedActivity != null
        }

        btnCallSuspect.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
                callSuspect()
            } else {
                requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), REQUEST_PERMISSION_CALL)
            }
        }
    }

    private fun getCrimeReport(): String {
        val stat = currentStatistic ?: return "Нет данных для отчета"

        val solvedString = if (stat.points > stat.mistakes) {
            getString(R.string.crime_report_solved)
        } else {
            getString(R.string.crime_report_unsolved)
        }

        val infoString = "Результат: ${stat.result} (${stat.difficult})"

        val suspect = if (stat.suspect.isBlank()) {
            getString(R.string.crime_report_no_suspect)
        } else {
            getString(R.string.crime_report_suspect, stat.suspect)
        }

        return getString(R.string.crime_report, stat.nick, infoString, solvedString, suspect)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when {
            resultCode != Activity.RESULT_OK -> return
            requestCode == REQUEST_CONTACT && data != null -> {
                val contactUri: Uri? = data.data
                val queryFields = arrayOf(
                    ContactsContract.Contacts.DISPLAY_NAME,
                    ContactsContract.Contacts._ID
                )

                val cursor = requireActivity().contentResolver
                    .query(contactUri!!, queryFields, null, null, null)

                cursor?.use {
                    if (it.count == 0) return
                    it.moveToFirst()

                    val suspectName = it.getString(it.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))
                    currentContactId = it.getString(it.getColumnIndexOrThrow(ContactsContract.Contacts._ID))

                    currentStatistic?.let { stat ->
                        val updatedEntity = StatisticDbEntity(
                            id = stat.id,
                            resultId = stat.resultId,
                            difficultId = stat.difficultId,
                            mistakes = stat.mistakes,
                            points = stat.points,
                            nick = stat.nick,
                            suspect = suspectName
                        )
                        viewModel.updateStatistic(updatedEntity)

                        currentStatistic = stat.copy(suspect = suspectName)
                        updateUI()
                    }
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION_CALL) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                callSuspect()
            } else {
                Toast.makeText(requireContext(), "Разрешение на чтение контактов отклонено", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun callSuspect() {
        val contactId = currentContactId ?: run {
            Toast.makeText(requireContext(), "Сначала выберите контакт из адресной книги", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        val selectionArgs = arrayOf(contactId)

        val cursor = requireActivity().contentResolver.query(uri, projection, selection, selectionArgs, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val phoneNumber = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))

                if (dialIntent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(dialIntent)
                } else {
                    Toast.makeText(requireContext(), "Приложение для звонков не найдено", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Номер телефона не найден для этого контакта", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUI() {
        val stat = currentStatistic
        btnChooseSuspect.text = if (stat?.suspect?.isNotBlank() == true) {
            stat.suspect
        } else {
            getString(R.string.crime_suspect_text)
        }
    }
}

class StatisticsAdapter(
    private val onItemClick: (StatisticInfoTuple) -> Unit
) : RecyclerView.Adapter<StatisticsAdapter.ViewHolder>() {

    private var dataList: List<StatisticInfoTuple> = emptyList()

    fun submitList(list: List<StatisticInfoTuple>) {
        dataList = list
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = dataList[position]
        holder.textView.text = "${item.nick} \n ${item.result} (${item.difficult}) \n Очки - ${item.points} : Ошибки - ${item.mistakes}\n"
        holder.textView.setTextColor(holder.itemView.context.getColor(android.R.color.darker_gray))

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = dataList.size
}