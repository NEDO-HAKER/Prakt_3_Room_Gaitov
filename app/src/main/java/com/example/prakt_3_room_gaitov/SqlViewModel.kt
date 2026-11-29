package com.example.prakt_3_room_gaitov

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SqlViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StatisticRepository = StatisticRepository(
        AppDatabase.getDatabase(application).getStatisticDao()
    )

    private val _statistics = MutableLiveData<List<StatisticInfoTuple>>()
    val statistics: LiveData<List<StatisticInfoTuple>> = _statistics

    fun loadStatistics() {
        viewModelScope.launch {
            _statistics.value = repository.getAllStatisticData()
        }
    }

    fun insertNewStatisticDataInDatabase(statistic: Statistic) {
        viewModelScope.launch {
            repository.insertNewStatisticData(statistic.toStatisticDbEntity())
        }
    }

    fun updateStatistic(statistic: StatisticDbEntity) {
        viewModelScope.launch {
            repository.updateStatistic(statistic)
        }
    }
}