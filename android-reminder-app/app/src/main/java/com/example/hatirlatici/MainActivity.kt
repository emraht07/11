package com.example.hatirlatici

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var storage: ReminderStorage
    private lateinit var adapter: ReminderAdapter
    private val reminders = mutableListOf<Reminder>()
    private val selectedDateTime: Calendar = Calendar.getInstance()
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault())

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestNotificationPermissionIfNeeded()

        storage = ReminderStorage(this)
        reminders.addAll(storage.load().sortedByDescending { it.triggerAtMillis })

        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        toolbar.subtitle = "Ders • Ödev • Toplantı • Alarmlar"

        val rvReminders = findViewById<RecyclerView>(R.id.rvReminders)
        rvReminders.layoutManager = LinearLayoutManager(this)

        adapter = ReminderAdapter(reminders) { reminder ->
            cancelAlarm(reminder.id)
            adapter.remove(reminder)
            storage.save(reminders)
        }
        rvReminders.adapter = adapter

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etNote = findViewById<EditText>(R.id.etNote)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val tvSelectedDate = findViewById<TextView>(R.id.tvSelectedDate)
        val btnSelectDate = findViewById<Button>(R.id.btnSelectDate)
        val btnCreateReminder = findViewById<Button>(R.id.btnCreateReminder)

        val categories = listOf("Ders", "Ödev", "Toplantı", "Alarm", "Diğer")
        spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        tvSelectedDate.text = dateFormatter.format(selectedDateTime.time)

        btnSelectDate.setOnClickListener {
            pickDateTime { chosen ->
                selectedDateTime.timeInMillis = chosen
                tvSelectedDate.text = dateFormatter.format(selectedDateTime.time)
            }
        }

        btnCreateReminder.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val note = etNote.text.toString().trim()
            val category = spCategory.selectedItem.toString()
            val triggerAt = selectedDateTime.timeInMillis

            if (title.isEmpty()) {
                Toast.makeText(this, "Lütfen başlık girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (triggerAt <= System.currentTimeMillis()) {
                Toast.makeText(this, "İleri bir tarih/saat seçin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val reminder = Reminder(
                id = Random.nextInt(10000, 999999),
                title = title,
                note = if (note.isBlank()) "Hatırlatma zamanı" else note,
                category = category,
                triggerAtMillis = triggerAt
            )

            scheduleAlarm(reminder)
            adapter.add(reminder)
            storage.save(reminders)

            etTitle.text?.clear()
            etNote.text?.clear()
            Toast.makeText(this, "Hatırlatma oluşturuldu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pickDateTime(onPicked: (Long) -> Unit) {
        val now = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        val selected = Calendar.getInstance().apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onPicked(selected.timeInMillis)
                    },
                    now.get(Calendar.HOUR_OF_DAY),
                    now.get(Calendar.MINUTE),
                    true
                ).show()
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun scheduleAlarm(reminder: Reminder) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("id", reminder.id)
            putExtra("title", reminder.title)
            putExtra("note", "${reminder.category}: ${reminder.note}")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reminder.triggerAtMillis,
            pendingIntent
        )
    }

    private fun cancelAlarm(id: Int) {
        val intent = Intent(this, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
