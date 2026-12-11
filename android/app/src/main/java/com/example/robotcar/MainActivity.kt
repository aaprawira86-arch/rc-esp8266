package com.example.robotcar

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.view.Gravity
import android.widget.*
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.*

class MainActivity : Activity() {
    private val ip = "192.168.4.1"
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private var speed = 190
    private var connected = false
    private lateinit var status: TextView
    private lateinit var speedText: TextView

    private fun request(path: String) {
        executor.execute {
            try {
                val c = (URL("http://$ip$path").openConnection() as HttpURLConnection)
                c.connectTimeout = 350
                c.readTimeout = 350
                c.requestMethod = "GET"
                c.inputStream.close()
                c.disconnect()
                connected = true
                runOnUiThread { status.text = "● Terhubung ke RobotCar-ESP"; status.setTextColor(Color.rgb(30,150,70)) }
            } catch (_: Exception) {
                connected = false
                runOnUiThread { status.text = "● Belum terhubung — sambungkan Wi-Fi robot"; status.setTextColor(Color.RED) }
            }
        }
    }

    private fun drive(left: Int, right: Int) {
        request("/drive?l=${left.coerceIn(-255,255)}&r=${right.coerceIn(-255,255)}")
    }

    private fun stop() { request("/stop") }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 23, 42)
        window.navigationBarColor = Color.rgb(15, 23, 42)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 22, 22, 16)
            setBackgroundColor(Color.rgb(242, 245, 250))
        }

        val title = TextView(this).apply {
            text = "ROBOT CAR CONTROLLER"
            textSize = 21f; setTextColor(Color.rgb(20,30,50)); gravity = Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        page.addView(title, LinearLayout.LayoutParams(-1, 52))

        status = TextView(this).apply {
            text = "● Memeriksa koneksi..."
            textSize = 13f; gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        }
        page.addView(status, LinearLayout.LayoutParams(-1, 36))

        val wifi = TextView(this).apply {
            text = "Wi-Fi: RobotCar-ESP    Alamat robot: $ip"
            textSize = 12f; gravity = Gravity.CENTER; setTextColor(Color.DKGRAY)
        }
        page.addView(wifi)

        val speedLabel = TextView(this).apply {
            text = "KECEPATAN: 75%"
            textSize = 15f; setTextColor(Color.rgb(20,30,50)); gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        }
        speedText = speedLabel
        page.addView(speedLabel, LinearLayout.LayoutParams(-1, 42))

        val seek = SeekBar(this).apply {
            max = 100; progress = 75
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(35,110,220))
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.rgb(35,110,220))
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                speed = (p * 255 / 100).coerceAtLeast(0)
                speedText.text = "KECEPATAN: $p%"
                request("/speed?value=$speed")
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        page.addView(seek, LinearLayout.LayoutParams(-1, 48))

        val joyTitle = TextView(this).apply {
            text = "JOYSTICK"; textSize = 14f; setTypeface(null, 1)
            setTextColor(Color.rgb(50,60,80)); gravity = Gravity.CENTER
            setPadding(0, 10, 0, 4)
        }
        page.addView(joyTitle)
        val joystick = JoystickView(this) { x, y ->
            val throttle = (-y * speed).roundToInt()
            val turn = (x * speed).roundToInt()
            val l = (throttle + turn).coerceIn(-255,255)
            val r = (throttle - turn).coerceIn(-255,255)
            drive(l, r)
        }
        page.addView(joystick, LinearLayout.LayoutParams(270, 220))

        val btnTitle = TextView(this).apply {
            text = "KENDALI TOMBOL"; textSize = 14f; setTypeface(null, 1)
            setTextColor(Color.rgb(50,60,80)); gravity = Gravity.CENTER
            setPadding(0, 12, 0, 8)
        }
        page.addView(btnTitle)

        fun controlButton(label: String, l: Int, r: Int, color: Int): Button {
            return Button(this).apply {
                text = label
                textSize = 14f
                setTextColor(Color.WHITE)
                backgroundTintList = android.content.res.ColorStateList.valueOf(color)
                setOnTouchListener { _, e ->
                    when (e.action) {
                        MotionEvent.ACTION_DOWN -> drive(l * speed / 255, r * speed / 255)
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> stop()
                    }
                    true
                }
            }
        }
        val btnSize = LinearLayout.LayoutParams(86, 58).apply { setMargins(5,4,5,4) }
        val row1 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        row1.addView(Space(this), btnSize)
        row1.addView(controlButton("▲", 255, 255, Color.rgb(35,110,220)), btnSize)
        row1.addView(Space(this), btnSize)
        page.addView(row1)

        val row2 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        row2.addView(controlButton("◀", -180, 180, Color.rgb(35,110,220)), btnSize)
        row2.addView(controlButton("STOP", 0, 0, Color.rgb(210,55,55)).apply {
            setOnClickListener { stop() }
            setOnTouchListener { _, e ->
                if (e.action == MotionEvent.ACTION_DOWN) stop()
                true
            }
        }, btnSize)
        row2.addView(controlButton("▶", 180, -180, Color.rgb(35,110,220)), btnSize)
        page.addView(row2)

        val row3 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        row3.addView(Space(this), btnSize)
        row3.addView(controlButton("▼", -255, -255, Color.rgb(35,110,220)), btnSize)
        row3.addView(Space(this), btnSize)
        page.addView(row3)

        val note = TextView(this).apply {
            text = "Lepaskan tombol untuk berhenti. Failsafe ESP8266 aktif."
            textSize = 11f; gravity = Gravity.CENTER; setTextColor(Color.GRAY)
            setPadding(0, 12, 0, 0)
        }
        page.addView(note)

        setContentView(ScrollView(this).apply { addView(page) })
        request("/")
    }

    override fun onDestroy() {
        stop()
        executor.shutdown()
        super.onDestroy()
    }
}

class JoystickView(context: android.content.Context, val onMove: (Float, Float) -> Unit) : View(context) {
    private val base = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(210,218,230) }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(115,130,155); style = Paint.Style.STROKE; strokeWidth = 5f
    }
    private val knob = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(35,110,220) }
    private var x = 0f
    private var y = 0f
    private var lastSent = 0L

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.39f
        c.drawCircle(cx, cy, radius, base)
        c.drawCircle(cx, cy, radius, ring)
        c.drawLine(cx-radius, cy, cx+radius, cy, ring)
        c.drawLine(cx, cy-radius, cx, cy+radius, ring)
        c.drawCircle(cx + x*radius, cy + y*radius, radius*0.29f, knob)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val cx = width / 2f; val cy = height / 2f
        val radius = min(width, height) * 0.39f
        when (e.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                var nx = (e.x-cx)/radius
                var ny = (e.y-cy)/radius
                val mag = hypot(nx, ny)
                if (mag > 1f) { nx /= mag; ny /= mag }
                x = nx; y = ny; invalidate()
                val now = System.currentTimeMillis()
                if (now-lastSent > 75 || e.action == MotionEvent.ACTION_DOWN) {
                    onMove(x, y); lastSent = now
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                x = 0f; y = 0f; invalidate(); onMove(0f, 0f)
                // Nilai nol pada joystick berarti motor berhenti.
                return true
            }
        }
        return true
    }
}
