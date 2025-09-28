package student.projects.icetask1_snakegame_st10082949

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import androidx.core.view.GestureDetectorCompat
import kotlin.math.abs

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr), GestureDetector.OnGestureListener {

    private var cellSize = 0f
    private var gridWidth = 0
    private var gridHeight = 0
    private var score = 0

    private val snake = mutableListOf<Point>()
    private var food: Point? = null
    private var currentDirection = Direction.RIGHT
    private var nextDirection = Direction.RIGHT
    private var gameRunning = false
    private var gameOver = false

    private val paint = Paint()
    private val foodPaint = Paint()
    private val snakePaint = Paint()
    private val textPaint = Paint()
    private val gameOverPaint = Paint()

    private lateinit var gestureDetector: GestureDetectorCompat

    private var gameListener: GameListener? = null

    interface GameListener {
        fun onGameOver(score: Int)
        fun onScoreUpdate(score: Int)
    }

    enum class Direction {
        UP, DOWN, LEFT, RIGHT
    }

    init {
        setupPaints()
        gestureDetector = GestureDetectorCompat(context, this)
    }

    private fun setupPaints() {
        // Snake paint
        snakePaint.color = Color.GREEN
        snakePaint.style = Paint.Style.FILL

        // Food paint
        foodPaint.color = Color.RED
        foodPaint.style = Paint.Style.FILL

        // Grid paint
        paint.color = Color.GRAY
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f

        // Text paint
        textPaint.color = Color.WHITE
        textPaint.textSize = 50f
        textPaint.textAlign = Paint.Align.LEFT

        // Game over paint
        gameOverPaint.color = Color.BLACK
        gameOverPaint.alpha = 200
        gameOverPaint.style = Paint.Style.FILL
    }

    fun setGameListener(listener: GameListener) {
        this.gameListener = listener
    }

    fun startGame() {
        // Wait until view is measured
        if (width == 0 || height == 0) {
            post { startGame() }
            return
        }

        gridWidth = 20
        gridHeight = 30
        cellSize = width.toFloat() / gridWidth

        snake.clear()
        // Initial snake position (3 segments)
        snake.add(Point(5, 15))
        snake.add(Point(4, 15))
        snake.add(Point(3, 15))

        generateFood()
        score = 0
        currentDirection = Direction.RIGHT
        nextDirection = Direction.RIGHT
        gameRunning = true
        gameOver = false
        gameListener?.onScoreUpdate(score)
        invalidate()
    }

    private fun generateFood() {
        val random = java.util.Random()
        var newFood: Point
        do {
            newFood = Point(random.nextInt(gridWidth), random.nextInt(gridHeight))
        } while (snake.contains(newFood))
        food = newFood
    }

    fun update() {
        if (!gameRunning || gameOver) {
            // Ensure game over screen is shown even if update is called after game over
            if (gameOver) {
                invalidate()
            }
            return
        }

        currentDirection = nextDirection

        val head = snake.first()
        val newHead = Point(head.x, head.y)

        when (currentDirection) {
            Direction.UP -> newHead.y--
            Direction.DOWN -> newHead.y++
            Direction.LEFT -> newHead.x--
            Direction.RIGHT -> newHead.x++
        }

        // Check wall collision
        if (newHead.x < 0 || newHead.x >= gridWidth || newHead.y < 0 || newHead.y >= gridHeight) {
            endGame()
            return
        }

        // Check self collision
        if (snake.contains(newHead)) {
            endGame()
            return
        }

        snake.add(0, newHead)

        // Check food collision
        if (food != null && newHead.x == food!!.x && newHead.y == food!!.y) {
            score += 10
            gameListener?.onScoreUpdate(score)
            generateFood()
        } else {
            snake.removeAt(snake.lastIndex)
        }

        invalidate()
    }

    private fun endGame() {
        gameOver = true
        gameRunning = false
        gameListener?.onGameOver(score)
        // Force immediate redraw to show game over screen
        invalidate()
    }

    fun changeDirection(newDirection: Direction) {
        // Prevent 180-degree turns
        if ((currentDirection == Direction.UP && newDirection != Direction.DOWN) ||
            (currentDirection == Direction.DOWN && newDirection != Direction.UP) ||
            (currentDirection == Direction.LEFT && newDirection != Direction.RIGHT) ||
            (currentDirection == Direction.RIGHT && newDirection != Direction.LEFT)) {
            nextDirection = newDirection
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw background
        canvas.drawColor(Color.BLACK)

        // Draw grid only if game is initialized
        if (gridWidth > 0 && gridHeight > 0) {
            for (i in 0..gridWidth) {
                canvas.drawLine(i * cellSize, 0f, i * cellSize, height.toFloat(), paint)
            }
            for (i in 0..gridHeight) {
                canvas.drawLine(0f, i * cellSize, width.toFloat(), i * cellSize, paint)
            }

            // Draw food
            food?.let {
                canvas.drawRect(
                    it.x * cellSize, it.y * cellSize,
                    (it.x + 1) * cellSize, (it.y + 1) * cellSize,
                    foodPaint
                )
            }

            // Draw snake
            for (segment in snake) {
                canvas.drawRect(
                    segment.x * cellSize, segment.y * cellSize,
                    (segment.x + 1) * cellSize, (segment.y + 1) * cellSize,
                    snakePaint
                )
            }
        }

        // Draw score
        canvas.drawText("Score: $score", 20f, 60f, textPaint)

        // Draw game over screen
        if (gameOver) {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gameOverPaint)

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = Color.WHITE
            textPaint.textSize = 80f

            canvas.drawText("GAME OVER", width / 2f, height / 2f - 100f, textPaint)

            textPaint.textSize = 60f
            canvas.drawText("Score: $score", width / 2f, height / 2f, textPaint)

            textPaint.textSize = 40f
            canvas.drawText("Tap to restart", width / 2f, height / 2f + 100f, textPaint)

            textPaint.textAlign = Paint.Align.LEFT
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return if (gameOver && event.action == MotionEvent.ACTION_UP) {
            startGame()
            true
        } else {
            gestureDetector.onTouchEvent(event) || super.onTouchEvent(event)
        }
    }

    // Fixed gesture detector methods with nullable parameters
    override fun onDown(e: MotionEvent): Boolean = true

    override fun onShowPress(e: MotionEvent) {}

    override fun onSingleTapUp(e: MotionEvent): Boolean = true

    override fun onScroll(
        e1: MotionEvent?,
        e2: MotionEvent,
        distanceX: Float,
        distanceY: Float
    ): Boolean = true

    override fun onLongPress(e: MotionEvent) {}

    override fun onFling(
        e1: MotionEvent?,
        e2: MotionEvent,
        velocityX: Float,
        velocityY: Float
    ): Boolean {
        if (!gameRunning || gameOver || e1 == null) return true

        val dx = e2.x - e1.x
        val dy = e2.y - e1.y

        if (abs(dx) > abs(dy)) {
            // Horizontal swipe
            if (dx > 0) changeDirection(Direction.RIGHT)
            else changeDirection(Direction.LEFT)
        } else {
            // Vertical swipe
            if (dy > 0) changeDirection(Direction.DOWN)
            else changeDirection(Direction.UP)
        }

        return true
    }
}