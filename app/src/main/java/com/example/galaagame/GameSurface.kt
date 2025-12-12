package com.example.galaagame

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
class GameSurface(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {
    private var gameThread: Thread? = null
    private var isRunning = false
    private val gameLogic = GameLogic()
    private var screenWidth = 0
    private var screenHeight = 0
    private val paint = Paint().apply {
        isAntiAlias = true
        color = Color.WHITE
        textSize = 40f
    }
    init {
        holder.addCallback(this)
        isFocusable = true
    }
    override fun surfaceCreated(holder: SurfaceHolder) {
        Log.d("Лог", "площадка создана")
        isRunning = true
        gameThread = Thread(this)
        gameThread?.start()
    }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Log.d("Лог", "площадка обновлена: $width x $height")
        screenWidth = width
        screenHeight = height
        gameLogic.setScreenSize(width, height)
    }
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        Log.d("Лог", "площадка удалена")
        isRunning = false
        try {
            gameThread?.join()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }
    override fun run() {
        while (isRunning) {
            try {
                gameLogic.update()
                if (holder.surface.isValid) {
                    val canvas = holder.lockCanvas()
                    if (canvas != null) {
                        try {
                            drawGame(canvas)
                        } finally {
                            holder.unlockCanvasAndPost(canvas)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("Лог", "Ошибка", e)
                e.printStackTrace()
                isRunning = false
            }
        }
    }
    private fun drawGame(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)
        paint.color = Color.RED
        for (enemy in gameLogic.enemies) {
            canvas.drawRect(enemy.x, enemy.y, enemy.x + enemy.width, enemy.y + enemy.height, paint)
        }
        paint.color = Color.YELLOW
        for (bullet in gameLogic.bullets) {
            canvas.drawRect(bullet.x, bullet.y, bullet.x + 10f, bullet.y + 30f, paint)
        }
        drawGalagaShip(canvas)
        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Жизни: ${gameLogic.lives}", 50f, 100f, paint)
        canvas.drawText("Очки: ${gameLogic.score}", screenWidth - 300f, 100f, paint)
        if (gameLogic.isGameOver) {
            paint.color = Color.RED
            paint.textSize = 100f
            val text = "GAME OVER"
            val textWidth = paint.measureText(text)
            canvas.drawText(text, (screenWidth - textWidth) / 2f, screenHeight / 2f, paint)
        }
    }
    private fun drawGalagaShip(canvas: Canvas) {
        val player = gameLogic.player
        val centerX = player.x + player.width / 2
        val centerY = player.y + player.height / 2
        val points = floatArrayOf(
            centerX,                  centerY - 30f,
            centerX - 20f,            centerY + 20f,
            centerX + 20f,            centerY + 20f
        )
        paint.color = Color.GREEN
        paint.style = Paint.Style.FILL
        canvas.drawPath(createTrianglePath(points), paint)
        paint.color = Color.YELLOW
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawPath(createTrianglePath(points), paint)
        paint.color = Color.rgb(0, 200, 0)
        paint.style = Paint.Style.FILL
        canvas.drawRect(centerX - 22f, centerY, centerX - 18f, centerY + 15f, paint)
        canvas.drawRect(centerX + 18f, centerY, centerX + 22f, centerY + 15f, paint)
        if (gameLogic.playerMovingLeft || gameLogic.playerMovingRight) {
            paint.color = Color.rgb(255, 165, 0)
            val flameHeight = (Math.random() * 10).toFloat() + 5
            canvas.drawRect(centerX - 5f, centerY + 20f, centerX + 5f, centerY + 20f + flameHeight, paint)
        }
    }
    private fun createTrianglePath(points: FloatArray): android.graphics.Path {
        val path = android.graphics.Path()
        path.moveTo(points[0], points[1])
        path.lineTo(points[2], points[3])
        path.lineTo(points[4], points[5])
        path.close()
        return path
    }
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                if (gameLogic.isGameOver) {
                    gameLogic.restart()
                } else {
                    val touchX = event.x

                    if (touchX < screenWidth / 3) {
                        gameLogic.startMovingLeft()
                        gameLogic.stopMovingRight()
                    }
                    else if (touchX > (screenWidth * 2) / 3) {
                        gameLogic.startMovingRight()
                        gameLogic.stopMovingLeft()
                    }
                    else {
                        gameLogic.shoot()
                    }
                }
            }

            MotionEvent.ACTION_UP -> {
                gameLogic.stopMovingLeft()
                gameLogic.stopMovingRight()
            }
        }
        return true
    }

}
