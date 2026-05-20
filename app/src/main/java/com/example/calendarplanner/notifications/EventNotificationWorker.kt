package com.example.calendarplanner.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class EventNotificationWorker(appContext: Context, workerParams: WorkerParameters) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val title = inputData.getString(KEY_EVENT_TITLE)
        val message = inputData.getString(KEY_EVENT_MESSAGE)

        if (title.isNullOrBlank() || message.isNullOrBlank()) {
            return Result.failure()
        }

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.createNotificationChannel()
        notificationHelper.showNotification(title, message)

        return Result.success()
    }

    companion object {
        const val KEY_EVENT_TITLE = "event_title"
        const val KEY_EVENT_MESSAGE = "event_message"
    }
}