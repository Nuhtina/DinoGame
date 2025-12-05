package com.yourname.dinogame

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dino: ImageView
    private lateinit var cactus1: ImageView
    private lateinit var cactus2: ImageView
    private lateinit var gameOverText: TextView
    private lateinit var scoreText: TextView
    private lateinit var jumpButton: Button
    private lateinit var restartButton: Button

    private var isJumping = false
    private var isGameOver = false
    private var score = 0
    private var gameSpeed = 15
    private val handler = Handler(Looper.getMainLooper())
    private val gameLoop = object : Runnable {
        override fun run() {
            updateGame()
            handler.postDelayed(this, 20)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Используем XML layout

        initViews()
        setupClickListeners()
        startGame()
    }

    private fun initViews() {
        dino = findViewById(R.id.dino)
        cactus1 = findViewById(R.id.cactus1)
        cactus2 = findViewById(R.id.cactus2)
        gameOverText = findViewById(R.id.gameOverText)
        scoreText = findViewById(R.id.scoreText)
        jumpButton = findViewById(R.id.jumpButton)
        restartButton = findViewById(R.id.restartButton)

        // Начальная позиция динозавра
        dino.y = 800f // Изменил с dpToPx(800) на просто 800f для простоты
    }

    private fun setupClickListeners() {
        jumpButton.setOnClickListener { jump() }
        restartButton.setOnClickListener { restartGame() }

        // Прыжок по нажатию на экран
        findViewById<View>(R.id.gameLayout).setOnClickListener { jump() }
    }

    private fun startGame() {
        isGameOver = false
        score = 0
        gameSpeed = 15
        gameOverText.visibility = View.GONE
        restartButton.visibility = View.GONE

        // Начальные позиции кактусов
        cactus1.x = 1500f
        cactus2.x = 2500f

        // Сброс позиции динозавра
        dino.y = 800f

        handler.post(gameLoop)
    }

    private fun updateGame() {
        if (isGameOver) return

        // Движение кактусов
        moveCactus(cactus1)
        moveCactus(cactus2)

        // Гравитация для динозавра
        if (isJumping) {
            dino.y -= 40f // Увеличил скорость прыжка
            if (dino.y <= 300f) { // Максимальная высота прыжка
                isJumping = false
            }
        } else {
            if (dino.y < 800f) {
                dino.y += 40f // Увеличил скорость падения
            }
        }

        // Проверка столкновений (упрощенная версия)
        if (checkCollision()) {
            gameOver()
            return
        }

        // Увеличение счета
        score++
        scoreText.text = "Score: $score"

        // Увеличение скорости каждые 100 очков
        if (score % 100 == 0) {
            gameSpeed += 2
        }
    }

    private fun moveCactus(cactus: ImageView) {
        cactus.x -= gameSpeed
        if (cactus.x < -200f) {
            cactus.x = 1500f + (0..500).random()
        }
    }

    private fun checkCollision(): Boolean {
        // Упрощенная проверка столкновений
        val dinoRight = dino.x + dino.width
        val dinoBottom = dino.y + dino.height

        val cactus1Left = cactus1.x
        val cactus1Right = cactus1.x + cactus1.width
        val cactus1Top = cactus1.y

        val cactus2Left = cactus2.x
        val cactus2Right = cactus2.x + cactus2.width
        val cactus2Top = cactus2.y

        // Проверяем столкновение с первым кактусом
        val collision1 = dinoRight > cactus1Left &&
                dino.x < cactus1Right &&
                dinoBottom > cactus1Top

        // Проверяем столкновение со вторым кактусом
        val collision2 = dinoRight > cactus2Left &&
                dino.x < cactus2Right &&
                dinoBottom > cactus2Top

        return collision1 || collision2
    }

    private fun jump() {
        if (!isJumping && !isGameOver && dino.y >= 750f) {
            isJumping = true
        }
    }

    private fun gameOver() {
        isGameOver = true
        gameOverText.visibility = View.VISIBLE
        restartButton.visibility = View.VISIBLE
        handler.removeCallbacks(gameLoop)
    }

    private fun restartGame() {
        startGame()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(gameLoop)
    }

    override fun onResume() {
        super.onResume()
        if (!isGameOver) {
            handler.post(gameLoop)
        }
    }
}