package com.gaika.pro.ui.alarm

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.gaika.pro.databinding.ActivityMathChallengeBinding
import com.gaika.pro.receiver.AlarmReceiver
import com.gaika.pro.service.AlarmService
import kotlin.random.Random

class MathChallengeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMathChallengeBinding
    private var correctAnswer = 0
    private var alarmType = AlarmReceiver.TYPE_ALARM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMathChallengeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Нельзя закрыть без решения примера
            }
        })

        val label = intent.getStringExtra(AlarmReceiver.EXTRA_LABEL) ?: ""
        alarmType = intent.getIntExtra(AlarmReceiver.EXTRA_TYPE, AlarmReceiver.TYPE_ALARM)

        binding.tvLabel.text = label.ifEmpty {
            when (alarmType) {
                AlarmReceiver.TYPE_PROCRASTINATION ->
                    "Ты откладываешь дела! Реши пример и займись задачами."
                AlarmReceiver.TYPE_TASK -> "Напоминание о задаче"
                AlarmReceiver.TYPE_HABIT -> "Время для твоей цели!"
                else -> "Пора вставать!"
            }
        }

        generateQuestion(alarmType)

        binding.btnConfirm.setOnClickListener {
            val input = binding.etAnswer.text.toString().trim()
            if (input.isEmpty()) return@setOnClickListener
            if (input.toIntOrNull() == correctAnswer) {
                dismissAlarm()
            } else {
                binding.etAnswer.text?.clear()
                Toast.makeText(this, "Неверно! Попробуй ещё раз", Toast.LENGTH_SHORT).show()
                generateQuestion(alarmType)
            }
        }
    }

    private fun generateQuestion(type: Int) {
        val difficulty = when (type) {
            AlarmReceiver.TYPE_PROCRASTINATION -> 3
            AlarmReceiver.TYPE_ALARM -> 2
            else -> 1
        }

        val (question, answer) = when (difficulty) {
            3 -> {
                val a = Random.nextInt(10, 99)
                val b = Random.nextInt(10, 99)
                val op = Random.nextInt(0, 2)
                if (op == 0) "$a × $b = ?" to a * b
                else {
                    val c = Random.nextInt(2, 12)
                    val d = c * Random.nextInt(2, 20)
                    "$d ÷ $c = ?" to d / c
                }
            }
            2 -> {
                val a = Random.nextInt(10, 50)
                val b = Random.nextInt(10, 50)
                "$a + $b = ?" to a + b
            }
            else -> {
                val a = Random.nextInt(1, 20)
                val b = Random.nextInt(1, 20)
                "$a + $b = ?" to a + b
            }
        }

        correctAnswer = answer
        binding.tvQuestion.text = question
    }

    private fun dismissAlarm() {
        AlarmService.stopAlarmSound()
        stopService(Intent(this, AlarmService::class.java))
        finish()
    }
}
