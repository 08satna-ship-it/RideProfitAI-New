package com.rideprofit.ai
import android.app.*
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class RideCaptureService:Service() {
    private var projection:MediaProjection?=null
    private var reader:ImageReader?=null
    private var display:VirtualDisplay?=null
    private var lastRead=0L
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        createChannel()
        startForeground(7,NotificationCompat.Builder(this,"ride_reader").setContentTitle("Ride Profit AI active").setContentText("Screen analysis running; you control the final decision.").setSmallIcon(android.R.drawable.ic_menu_search).setOngoing(true).build())
        val code=intent?.getIntExtra("resultCode",Activity.RESULT_CANCELED) ?: return START_NOT_STICKY
        @Suppress("DEPRECATION")
        val data=if(Build.VERSION.SDK_INT>=33) intent.getParcelableExtra("data",Intent::class.java) else intent.getParcelableExtra("data")
        if(data==null){stopSelf();return START_NOT_STICKY}
        val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection=mgr.getMediaProjection(code,data)
        val metrics=DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        reader=ImageReader.newInstance(metrics.widthPixels,metrics.heightPixels,PixelFormat.RGBA_8888,2)
        display=projection?.createVirtualDisplay("RideProfitCapture",metrics.widthPixels,metrics.heightPixels,metrics.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,null)
        reader?.setOnImageAvailableListener({ r ->
            if(System.currentTimeMillis()-lastRead<2000){r.acquireLatestImage()?.close();return@setOnImageAvailableListener}
            lastRead=System.currentTimeMillis()
            val img=r.acquireLatestImage() ?: return@setOnImageAvailableListener
            process(img)
        },null)
        return START_STICKY
    }
    private fun process(image:Image) {
        try {
            val p=image.planes[0]; val buffer=p.buffer
            val bmp=Bitmap.createBitmap(image.width,image.height,Bitmap.Config.ARGB_8888)
            val padded=Bitmap.createBitmap(image.width+(p.rowStride-p.pixelStride*image.width)/p.pixelStride,image.height,Bitmap.Config.ARGB_8888)
            padded.copyPixelsFromBuffer(buffer)
            val crop=Bitmap.createBitmap(padded,0,0,image.width,image.height); image.close()
            recognizer.process(InputImage.fromBitmap(crop,0)).addOnSuccessListener { result ->
                val a=RideMath.analyze(result.text)
                if(a!=null) notifyAdvice(a)
            }.addOnCompleteListener { crop.recycle();padded.recycle();bmp.recycle() }
        } catch(_:Exception){ image.close() }
    }
    private fun notifyAdvice(a:RideMath.Analysis) {
        val decision=if(a.netPerKm>=10.0) "CHECK / ACCEPT" else "REJECT"
        val detail="Fare ₹${a.fare.toInt()} | Distance ${"%.1f".format(a.km)} km | Net ₹${"%.1f".format(a.netPerKm)}/km"
        val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(8,NotificationCompat.Builder(this,"ride_reader").setContentTitle("Ride advice: $decision").setContentText(detail).setStyle(NotificationCompat.BigTextStyle().bigText("$detail\nFuel estimate ₹${"%.1f".format(a.fuel)}. Verify values before deciding.")).setSmallIcon(android.R.drawable.ic_menu_info_details).setAutoCancel(true).build())
    }
    private fun createChannel(){ if(Build.VERSION.SDK_INT>=26){ val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager; nm.createNotificationChannel(NotificationChannel("ride_reader","Ride reader",NotificationManager.IMPORTANCE_DEFAULT)) } }
    override fun onDestroy(){ reader?.setOnImageAvailableListener(null,null);display?.release();reader?.close();projection?.stop();recognizer.close();super.onDestroy() }
}
