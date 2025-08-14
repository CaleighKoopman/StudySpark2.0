package vcmsa.projects.studyspark20

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MotivationActivity : AppCompatActivity() {

    // Declare UI elements
    private lateinit var quoteText: TextView
    private lateinit var quoteLabel: TextView
    private lateinit var gifImage: ImageView
    private lateinit var imageLabel: TextView
    private lateinit var playMusicBtn: Button
    private lateinit var moreBtn: Button


    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_motivation)

        // Initialize views
        quoteLabel = findViewById(R.id.inspirationLabel)
        quoteText = findViewById(R.id.quoteText)
        imageLabel = findViewById(R.id.smileLabel)
        gifImage = findViewById(R.id.gifImage)
        playMusicBtn = findViewById(R.id.playMusicBtn)
        moreBtn = findViewById(R.id.moreBtn)

        // Set initial content
        fetchQuote()
        fetchDogImage()

        // Open Spotify playlist when music button is clicked
        playMusicBtn.setOnClickListener {
            val spotifyUrl = "https://open.spotify.com/playlist/37i9dQZF1DX3PFzdbtx1Us"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(spotifyUrl))
            startActivity(intent)
        }

        // Fetch new content when "I need more" is clicked
        moreBtn.setOnClickListener {
            fetchQuote()
            fetchDogImage()
        }
    }

    // Fetch motivational quote from ZenQuotes API
    private fun fetchQuote() {
        executor.execute {
            val url = URL("https://zenquotes.io/api/random")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000

            val responseCode = conn.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val response = StringBuilder()
                var line: String?

                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }

                reader.close()
                conn.disconnect()

                // Parse JSON array to get quote and author
                val jsonArray = JSONArray(response.toString())
                val obj = jsonArray.getJSONObject(0)
                val quote = "${obj.getString("q")}\n\n– ${obj.getString("a")}"

                runOnUiThread {
                    quoteText.text = quote
                }
            } else {
                runOnUiThread {
                    quoteText.text = "Error fetching quote (HTTP $responseCode)"
                }
            }
        }
    }

    // Fetch a random dog image from random.dog API
    private fun fetchDogImage() {
        executor.execute {
            val url = URL("https://random.dog/woof.json")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000

            val responseCode = conn.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                val response = StringBuilder()
                var line: String?

                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }

                reader.close()
                conn.disconnect()

                // Extract image URL from response
                val json = JSONObject(response.toString())
                val imageUrl = json.getString("url")

                runOnUiThread {
                    // Load the image using Glide
                    Glide.with(this)
                        .load(imageUrl)
                        .into(gifImage)
                }
            } else {
                runOnUiThread {
                    // fail message
                    quoteText.text = "Couldn't load image"
                }
            }
        }
    }
}
