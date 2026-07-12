package com.example.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WaterDatabase
import com.example.data.WaterIntake
import com.example.data.WaterRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WaterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = WaterDatabase.getDatabase(application)
    private val repository = WaterRepository(database.waterIntakeDao())

    val history: StateFlow<List<WaterIntake>> = repository.allIntakes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentTotalMl: StateFlow<Int> = history.map { list ->
        list.sumOf { it.amountMl }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val goalMl = 2000 // 2L

    // For addition animations / splash events in UI
    private val _additionEvent = MutableSharedFlow<Int>()
    val additionEvent: SharedFlow<Int> = _additionEvent.asSharedFlow()

    private var previousTotal = 0

    init {
        createNotificationChannel()
        // Collect history updates to detect when the goal is reached
        viewModelScope.launch {
            currentTotalMl.collect { total ->
                // Only trigger if we transition from below goal to above/equal to goal
                if (total >= goalMl && previousTotal < goalMl && previousTotal > 0) {
                    sendGoalNotification()
                }
                previousTotal = total
            }
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.insert(amountMl)
            _additionEvent.emit(amountMl)
        }
    }

    fun deleteIntake(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun resetIntake() {
        viewModelScope.launch {
            repository.clearAll()
            previousTotal = 0
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "HydroTracker"
            val descriptionText = "Notifications d'atteinte de l'objectif d'eau"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("hydration_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendGoalNotification() {
        val context = getApplication<Application>()
        val builder = NotificationCompat.Builder(context, "hydration_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Objectif Atteint ! 🏆💦")
            .setContentText("Félicitations ! Vous avez atteint votre objectif de 2L d'eau aujourd'hui. Continuez ainsi !")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            try {
                notify(1001, builder.build())
            } catch (e: SecurityException) {
                // Ignore security exceptions if permission is not granted
            }
        }
    }
}
