package com.example.galaagame

import kotlin.random.Random
data class GameObject(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    var velocityY: Float = 0f,
    var velocityX: Float = 0f
)
class GameLogic {
    val player = GameObject(250f, 1200f, 80f, 80f)
    val enemies = mutableListOf<GameObject>()
    val bullets = mutableListOf<GameObject>()
    var lives = 3
    var score = 0
    var isGameOver = false
    private var screenWidth = 0
    private var screenHeight = 0
    private var spawnCounter = 0
    private var lastShotTime = 0L
    private val shootCooldown = 300L
    var playerMovingLeft = false
    var playerMovingRight = false
    private val playerSpeed = 8f
    fun setScreenSize(width: Int, height: Int) {
        screenWidth = width
        screenHeight = height
        player.y = (height - 100).toFloat()
    }
    fun update() {
        if (screenWidth <= 0 || screenHeight <= 0) return
        if (isGameOver) return
        if (playerMovingLeft) {
            movePlayerLeft()
        }
        if (playerMovingRight) {
            movePlayerRight()
        }
        spawnCounter++
        if (spawnCounter > 50) {
            spawnCounter = 10
            spawnEnemy()
        }
        for (enemy in enemies) {
            enemy.y += enemy.velocityY
        }
        enemies.removeAll { it.y > screenHeight }
        for (bullet in bullets) {
            bullet.y -= 15f
        }
        bullets.removeAll { it.y < 0 }
        checkBulletCollisions()
        checkPlayerEnemyCollisions()
    }
    private fun checkBulletCollisions() {
        val bulletsToRemove = mutableListOf<GameObject>()
        val enemiesToRemove = mutableListOf<GameObject>()
        for (bullet in bullets) {
            for (enemy in enemies) {
                if (isColliding(bullet, enemy)) {
                    bulletsToRemove.add(bullet)
                    enemiesToRemove.add(enemy)
                    score += 10
                    break
                }
            }
        }
        bullets.removeAll(bulletsToRemove)
        enemies.removeAll(enemiesToRemove)
    }
    private fun checkPlayerEnemyCollisions() {
        val enemiesToRemove = mutableListOf<GameObject>()

        for (enemy in enemies) {
            if (isColliding(player, enemy)) {
                enemiesToRemove.add(enemy)
                lives--
                if (lives <= 0) {
                    isGameOver = true
                }
                break
            }
        }
        enemies.removeAll(enemiesToRemove)
    }
    private fun isColliding(a: GameObject, b: GameObject): Boolean {
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y
    }
    private fun spawnEnemy() {
        if (screenWidth <= 0) return
        val enemyX = Random.nextFloat() * (screenWidth - 60f)
        val enemyY = -60f
        val enemySpeed = Random.nextFloat() * 3f + 2f
        enemies.add(GameObject(enemyX, enemyY, 60f, 60f, enemySpeed))
    }
    fun movePlayerLeft() {
        if (player.x > 0) {
            player.x -= playerSpeed
        }
    }
    fun movePlayerRight() {
        if (player.x < screenWidth - player.width) {
            player.x += playerSpeed
        }
    }
    fun startMovingLeft() {
        playerMovingLeft = true
    }
    fun stopMovingLeft() {
        playerMovingLeft = false
    }
    fun startMovingRight() {
        playerMovingRight = true
    }
    fun stopMovingRight() {
        playerMovingRight = false
    }
    fun shoot() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastShotTime > shootCooldown) {
            lastShotTime = currentTime
            val bulletX = player.x + player.width / 2 - 5f
            val bulletY = player.y - 30f
            bullets.add(GameObject(bulletX, bulletY, 10f, 30f))
        }
    }

    fun restart() {
        enemies.clear()
        bullets.clear()
        player.x = (screenWidth / 2f) - 40f
        player.y = (screenHeight - 100).toFloat()
        lives = 3
        score = 0
        isGameOver = false
        spawnCounter = 0
        lastShotTime = 0L
        playerMovingLeft = false
        playerMovingRight = false
    }
}
