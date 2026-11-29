package com.example.prakt_3_room_gaitov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Sql : Fragment() {

    private lateinit var viewModel: SqlViewModel
    private lateinit var adapter: StatisticsAdapter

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

        adapter = StatisticsAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        viewModel.loadStatistics()

        viewModel.statistics.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}

class StatisticsAdapter : RecyclerView.Adapter<StatisticsAdapter.ViewHolder>() {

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
    }
    override fun getItemCount(): Int = dataList.size
}