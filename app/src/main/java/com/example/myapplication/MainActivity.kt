package com.example.myapplication;

import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.random.Random

// 直覺寫法：用 enum 集中管理名稱與勝負判斷
private enum class Mora(val label: String) {
    SCISSORS("剪刀"),
    ROCK("石頭"),
    PAPER("布");

    fun beats(other: Mora): Boolean =
        (this == SCISSORS && other == PAPER) ||
                (this == ROCK     && other == SCISSORS) ||
                (this == PAPER    && other == ROCK)

    companion object {
        fun random(): Mora = entries[Random.nextInt(entries.size)]
    }
}

class MainActivity : AppCompatActivity() {

    private fun idToMora(id: Int): Mora? = when (id) {
        R.id.btnScissor -> Mora.SCISSORS
        R.id.btnStone   -> Mora.ROCK
        R.id.btnPaper   -> Mora.PAPER
        else            -> null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        // 元件
        val edName       = findViewById<EditText>(R.id.edName)
        val tvText       = findViewById<TextView>(R.id.tvText)
        val radioGroup   = findViewById<RadioGroup>(R.id.radioGroup)
        val btnMora      = findViewById<Button>(R.id.btnMora)
        val tvName       = findViewById<TextView>(R.id.tvName)
        val tvWinner     = findViewById<TextView>(R.id.tvWinner)
        val tvMyMora     = findViewById<TextView>(R.id.tvMyMora)
        val tvTargetMora = findViewById<TextView>(R.id.tvTargetMora)

        btnMora.setOnClickListener {
            // 1) 檢查姓名
            val playerName = edName.text?.toString()?.trim().orEmpty()
            if (playerName.isEmpty()) {
                tvText.text = "請輸入玩家姓名"
                return@setOnClickListener
            }
            // 2) 檢查是否有選拳
            val my = idToMora(radioGroup.checkedRadioButtonId)
            if (my == null) {
                tvText.text = "請先選擇要出『剪刀』、『石頭』或『布』"
                return@setOnClickListener
            }

            // 3) 電腦隨機出拳（可讀性高）
            val cpu = Mora.random()

            // 4) 顯示基本資訊
            tvName.text       = "名字\n$playerName"
            tvMyMora.text     = "我方出拳\n${my.label}"
            tvTargetMora.text = "電腦出拳\n${cpu.label}"

            // 5) 勝負判斷（非數學法，條件清楚）
            when {
                my == cpu -> {
                    tvWinner.text = "勝利者\n平手"
                    tvText.text   = "平局，請再試一次！"
                }
                my.beats(cpu) -> {
                    tvWinner.text = "勝利者\n$playerName"
                    tvText.text   = "恭喜你獲勝了！！！"
                }
                else -> {
                    tvWinner.text = "勝利者\n電腦"
                    tvText.text   = "可惜，電腦獲勝了！"
                }
            }
        }
    }
}
