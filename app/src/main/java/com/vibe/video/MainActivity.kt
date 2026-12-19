
package com.vibe.video

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {

    private val videos = mutableListOf<Uri>()
    private lateinit var videoList: LinearLayout

    private val bg = Color.rgb(16, 16, 18)
    private val accent = Color.rgb(167, 139, 250)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 35, 24, 20)
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "VIBE VIDEO"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "YOUR PERSONAL VIDEO PLAYER"
            textSize = 11f
            letterSpacing = 0.15f
            setTextColor(Color.LTGRAY)
        }

        val button = TextView(this).apply {
            text = "+     PILIH VIDEO"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(accent, 18)
            setPadding(20, 18, 20, 18)
            setOnClickListener { pickVideo() }
        }

        val title = TextView(this).apply {
            text = "Video Saya"
            textSize = 21f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }

        videoList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(header)
        root.addView(subtitle)

        root.addView(button, params( 
            ViewGroup.LayoutParams.MATCH_PARENT, 58, 0, 28, 0, 25
        ))

        root.addView(title)
        root.addView(videoList)

        setContentView(root)
        updateList()
    }

    private fun pickVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "video/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            data?.data?.let {
                videos.add(it)
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                updateList()
                playVideo(it)
            }
        }
    }

    private fun updateList() {
        videoList.removeAllViews()

        if (videos.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Belum ada video.\nPilih video untuk mulai menonton."
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.GRAY)
                setPadding(10, 45, 10, 45)
            }
            videoList.addView(empty)
        }

        videos.forEach { uri ->
            val item = TextView(this).apply {
                text = "▶    ${uri.lastPathSegment ?: "Video"}"
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(16, 20, 16, 20)
                background = rounded(Color.rgb(32, 32, 36), 14)
                setOnClickListener { playVideo(uri) }
            }
            videoList.addView(item, params(
                ViewGroup.LayoutParams.MATCH_PARENT, -2, 0, 12, 0, 8
            ))
        }
    }

    private fun playVideo(uri: Uri) {
        val intent = Intent(this, PlayerActivity::class.java)
        intent.data = uri
        startActivity(intent)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun params(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(width, height).apply {
            setMargins(left, top, right, bottom)
        }
    }
}
