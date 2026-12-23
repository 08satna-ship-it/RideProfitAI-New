package com.rideprofit.ai
import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val requestCapture = 41
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,36,24,24) }
        layout.addView(TextView(this).apply { text="Ride Profit AI"; textSize=28f; setTextColor(0xFF146C43.toInt()) })
        layout.addView(TextView(this).apply { text="Mileage: 60 km/L    Petrol: ₹103/L\nMinimum net profit target: ₹10/km"; textSize=16f; setPadding(0,20,0,20) })
        val start=Button(this).apply { text="START RIDE READER" }; layout.addView(start)
        val stop=Button(this).apply { text="STOP READER" }; layout.addView(stop)
        layout.addView(TextView(this).apply { text="\n1. Start reader and approve screen capture.\n2. Open Rapido and wait for an offer.\n3. Read the advice notification.\n4. You press Accept or Reject yourself."; textSize=15f })
        setContentView(layout)
        start.setOnClickListener { val m=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager; startActivityForResult(m.createScreenCaptureIntent(),requestCapture) }
        stop.setOnClickListener { stopService(Intent(this,RideCaptureService::class.java)); Toast.makeText(this,"Reader stopped",Toast.LENGTH_SHORT).show() }
    }
    @Deprecated("Deprecated")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==requestCapture && resultCode==Activity.RESULT_OK && data!=null) {
            val i=Intent(this,RideCaptureService::class.java).apply { putExtra("resultCode",resultCode); putExtra("data",data) }
            startForegroundService(i)
            Toast.makeText(this,"Reader started. Open Rapido.",Toast.LENGTH_LONG).show()
        }
    }
}
