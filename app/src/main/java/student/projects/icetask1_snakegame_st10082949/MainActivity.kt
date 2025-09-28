package student.projects.icetask1_snakegame_st10082949

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity(), GameView.GameListener {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var gameHandler: Handler

    // UI elements
    private lateinit var authGroup: LinearLayout
    private lateinit var gameGroup: LinearLayout
    private lateinit var leaderboardGroup: LinearLayout
    private lateinit var gameView: GameView
    private lateinit var tvScore: TextView
    private lateinit var tvLeaderboard: TextView
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var btnLogout: Button
    private lateinit var btnLeaderboard: Button
    private lateinit var btnStartGame: Button
    private lateinit var btnBack: Button
    private lateinit var btnUp: Button
    private lateinit var btnDown: Button
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button

    private val gameRunnable = object : Runnable {
        override fun run() {
            gameView.update()
            gameHandler.postDelayed(this, 150)
        }
    }

    private var currentUser: String? = null
    private var isGameRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        gameHandler = Handler(Looper.getMainLooper())

        // Initialize UI elements
        initializeViews()
        setupGameView()
        setupClickListeners()
        checkAuthState()
    }

    private fun initializeViews() {
        // Find all views by ID
        authGroup = findViewById(R.id.authGroup)
        gameGroup = findViewById(R.id.gameGroup)
        leaderboardGroup = findViewById(R.id.leaderboardGroup)
        gameView = findViewById(R.id.gameView)
        tvScore = findViewById(R.id.tvScore)
        tvLeaderboard = findViewById(R.id.tvLeaderboard)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)
        btnLogout = findViewById(R.id.btnLogout)
        btnLeaderboard = findViewById(R.id.btnLeaderboard)
        btnStartGame = findViewById(R.id.btnStartGame)
        btnBack = findViewById(R.id.btnBack)
        btnUp = findViewById(R.id.btnUp)
        btnDown = findViewById(R.id.btnDown)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)
    }

    private fun setupGameView() {
        gameView.setGameListener(this)

        // Direction buttons
        btnUp.setOnClickListener { gameView.changeDirection(GameView.Direction.UP) }
        btnDown.setOnClickListener { gameView.changeDirection(GameView.Direction.DOWN) }
        btnLeft.setOnClickListener { gameView.changeDirection(GameView.Direction.LEFT) }
        btnRight.setOnClickListener { gameView.changeDirection(GameView.Direction.RIGHT) }
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener { showLoginDialog() }
        btnRegister.setOnClickListener { showRegisterDialog() }
        btnLogout.setOnClickListener { logout() }
        btnLeaderboard.setOnClickListener { showLeaderboard() }
        btnStartGame.setOnClickListener { startGame() }
        btnBack.setOnClickListener { showGameUI() }
    }

    private fun checkAuthState() {
        val user = auth.currentUser
        if (user != null) {
            currentUser = user.email
            showGameUI()
        } else {
            showAuthUI()
        }
    }

    private fun showAuthUI() {
        authGroup.visibility = android.view.View.VISIBLE
        gameGroup.visibility = android.view.View.GONE
        leaderboardGroup.visibility = android.view.View.GONE
        stopGame()
    }

    private fun showGameUI() {
        authGroup.visibility = android.view.View.GONE
        gameGroup.visibility = android.view.View.VISIBLE
        leaderboardGroup.visibility = android.view.View.GONE
    }

    private fun showLeaderboardUI() {
        authGroup.visibility = android.view.View.GONE
        gameGroup.visibility = android.view.View.GONE
        leaderboardGroup.visibility = android.view.View.VISIBLE
        loadLeaderboard()
    }

    private fun showLoginDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_auth, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Login")
            .setView(dialogView)
            .setPositiveButton("Login") { dialogInterface, _ ->
                val email = dialogView.findViewById<EditText>(R.id.etEmail).text.toString()
                val password = dialogView.findViewById<EditText>(R.id.etPassword).text.toString()
                loginUser(email, password)
                dialogInterface.dismiss()
            }
            .setNegativeButton("Cancel") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialogView.findViewById<TextView>(R.id.tvTitle).text = "Login"
        dialog.show()
    }

    private fun showRegisterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_auth, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Register")
            .setView(dialogView)
            .setPositiveButton("Register") { dialogInterface, _ ->
                val email = dialogView.findViewById<EditText>(R.id.etEmail).text.toString()
                val password = dialogView.findViewById<EditText>(R.id.etPassword).text.toString()
                registerUser(email, password)
                dialogInterface.dismiss()
            }
            .setNegativeButton("Cancel") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialogView.findViewById<TextView>(R.id.tvTitle).text = "Register"
        dialog.show()
    }

    private fun loginUser(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    currentUser = email
                    showGameUI()
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun registerUser(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    currentUser = email
                    showGameUI()
                    Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun logout() {
        auth.signOut()
        currentUser = null
        showAuthUI()
        stopGame()
    }

    private fun startGame() {
        gameView.startGame()
        isGameRunning = true
        gameHandler.postDelayed(gameRunnable, 150)
    }

    private fun stopGame() {
        isGameRunning = false
        gameHandler.removeCallbacks(gameRunnable)
    }

    private fun showLeaderboard() {
        showLeaderboardUI()
    }

    private fun loadLeaderboard() {
        db.collection("scores")
            .orderBy("score", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                val scores = documents.map { doc ->
                    "${doc.getString("username") ?: "Unknown"}: ${doc.getLong("score") ?: 0}"
                }
                tvLeaderboard.text = if (scores.isNotEmpty()) {
                    scores.joinToString("\n")
                } else {
                    "No scores yet!"
                }
            }
            .addOnFailureListener {
                tvLeaderboard.text = "Failed to load leaderboard"
            }
    }

    override fun onGameOver(score: Int) {
        stopGame()
        saveScore(score)
    }

    override fun onScoreUpdate(score: Int) {
        tvScore.text = "Score: $score"
    }

    private fun saveScore(score: Int) {
        val user = auth.currentUser
        if (user != null && score > 0) {
            val scoreData = hashMapOf(
                "username" to user.email?.substringBefore("@"),
                "score" to score,
                "timestamp" to Timestamp.now()
            )

            db.collection("scores")
                .add(scoreData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Score saved!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to save score", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onPause() {
        super.onPause()
        stopGame()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopGame()
    }
}