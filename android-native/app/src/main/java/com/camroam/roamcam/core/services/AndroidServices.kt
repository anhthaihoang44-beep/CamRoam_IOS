package com.camroam.roamcam.core.services

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.camroam.roamcam.core.utils.CoordFormatter
import com.camroam.roamcam.core.utils.GeoPoint
import com.camroam.roamcam.data.model.PhotoRecord
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.atan2

enum class WatermarkStyle(val label: String) {
    CLASSIC("Classic"),
    MODERN("Modern"),
    CYBER_HUD("Cyber HUD")
}

object LocationHelper {
    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): GeoPoint? {
        if (!hasLocationPermission(context)) return null

        val fusedPoint = runCatching {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            suspendCancellableCoroutine<GeoPoint?> { cont ->
                cts.let { tokenSource ->
                    cont.invokeOnCancellation { tokenSource.cancel() }
                }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc: Location? ->
                        if (loc != null) {
                            cont.resume(GeoPoint(loc.latitude, loc.longitude))
                        } else {
                            cont.resume(null)
                        }
                    }
                    .addOnFailureListener { cont.resume(null) }
            }
        }.getOrNull()

        if (fusedPoint != null) return fusedPoint

        // Fallback to framework LocationManager (e.g. devices without Play Services)
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = lm.getProviders(true)
            var best: Location? = null
            for (provider in providers) {
                val loc = lm.getLastKnownLocation(provider) ?: continue
                if (best == null || loc.accuracy < best.accuracy) {
                    best = loc
                }
            }
            best?.let { GeoPoint(it.latitude, it.longitude) }
        }.getOrNull()
    }

    suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): String {
        return withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine<String> { cont ->
                        geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                cont.resume(formatAddress(addresses.firstOrNull(), lat, lng))
                            }

                            override fun onError(errorMessage: String?) {
                                cont.resume(CoordFormatter.format(lat, lng))
                            }
                        })
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(lat, lng, 1)
                    formatAddress(list?.firstOrNull(), lat, lng)
                }
            }.getOrElse { CoordFormatter.format(lat, lng) }
        }
    }

    private fun formatAddress(addr: Address?, lat: Double, lng: Double): String {
        if (addr == null) return CoordFormatter.format(lat, lng)
        val parts = listOfNotNull(addr.thoroughfare ?: addr.featureName, addr.locality ?: addr.subAdminArea, addr.countryName)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        return if (parts.isNotEmpty()) parts.joinToString(", ") else CoordFormatter.format(lat, lng)
    }
}

sealed interface CompassReading {
    data object Unavailable : CompassReading
    data class Heading(val degrees: Float) : CompassReading
}

object CompassSensorManager {
    fun headingFlow(context: Context): Flow<CompassReading> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (rotationSensor == null && magnetometer == null) {
            trySend(CompassReading.Unavailable)
            close()
            return@callbackFlow
        }

        val alpha = 0.12f
        var filteredHeading: Float? = null
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val lastGravity = FloatArray(3)
        val lastGeomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnetic = false

        fun emitSmoothed(rawDegrees: Float) {
            val normalized = ((rawDegrees % 360f) + 360f) % 360f
            val prev = filteredHeading
            val next = if (prev == null) {
                normalized
            } else {
                var delta = normalized - prev
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                ((prev + alpha * delta) % 360f + 360f) % 360f
            }
            filteredHeading = next
            trySend(CompassReading.Heading(next))
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        emitSmoothed(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastGravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastGeomagnetic, 0, 3)
                        hasMagnetic = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, lastGravity, lastGeomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            emitSmoothed(Math.toDegrees(orientation[0].toDouble()).toFloat())
                        } else {
                            val raw = Math.toDegrees(atan2(event.values[1].toDouble(), event.values[0].toDouble())).toFloat()
                            emitSmoothed(raw)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (accelerometer != null) {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            }
            if (magnetometer != null) {
                sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}

object GpsPhotoManager {
    suspend fun processAndSaveCapturedPhoto(
        context: Context,
        rawFile: File,
        lines: List<String>,
        style: WatermarkStyle,
        latitude: Double?,
        longitude: Double?,
        address: String,
        coords: String
    ): PhotoRecord = withContext(Dispatchers.IO) {
        val decoded = decodeOrientedBitmap(rawFile)
        val mutable = decoded.copy(Bitmap.Config.ARGB_8888, true)
        if (decoded !== mutable) decoded.recycle()

        if (lines.isNotEmpty()) {
            drawWatermark(mutable, lines, style)
        }

        val timestamp = System.currentTimeMillis()
        val fileName = "roamcam_$timestamp.jpg"
        val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
        val localFile = File(photosDir, fileName)

        FileOutputStream(localFile).use { out ->
            mutable.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        mutable.recycle()

        if (latitude != null && longitude != null) {
            runCatching {
                val exif = ExifInterface(localFile.absolutePath)
                exif.setLatLong(latitude, longitude)
                exif.saveAttributes()
            }
        }

        saveToMediaStore(context, localFile, fileName)
        rawFile.delete()

        PhotoRecord(
            id = timestamp.toString(),
            filePath = localFile.absolutePath,
            address = address,
            coordinates = coords,
            latitude = latitude,
            longitude = longitude,
            capturedAtEpochMs = timestamp,
            overlayStyle = style.label
        )
    }

    suspend fun saveRemoteImageSnapshot(context: Context, imageUrl: String, title: String): Boolean {
        return withContext(Dispatchers.IO) {
            runCatching {
                val bytes = URL(imageUrl).openStream().use { it.readBytes() }
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching false
                val fileName = "roamcam_snap_${System.currentTimeMillis()}.jpg"
                val tmp = File(context.cacheDir, fileName)
                FileOutputStream(tmp).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                bmp.recycle()
                saveToMediaStore(context, tmp, fileName)
                tmp.delete()
                true
            }.getOrDefault(false)
        }
    }

    private fun decodeOrientedBitmap(file: File): Bitmap {
        val raw = BitmapFactory.decodeFile(file.absolutePath)
        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return raw
        }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (rotated !== raw) raw.recycle()
        return rotated
    }

    private fun drawWatermark(bitmap: Bitmap, lines: List<String>, style: WatermarkStyle) {
        val canvas = Canvas(bitmap)
        val scale = (bitmap.width / 1080f).coerceAtLeast(0.8f)
        val textSize = 30f * scale
        val pad = 24f * scale
        val margin = 32f * scale
        val lineHeight = textSize * 1.45f

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = when (style) {
                WatermarkStyle.CYBER_HUD -> Color.rgb(0, 229, 255)
                else -> Color.WHITE
            }
            if (style == WatermarkStyle.MODERN) {
                setShadowLayer(8f * scale, 0f, 2f * scale, Color.BLACK)
            }
        }

        val maxWidth = lines.maxOf { textPaint.measureText(it) }
        val boxWidth = (maxWidth + pad * 2).coerceAtMost(bitmap.width - margin * 2)
        val boxHeight = lines.size * lineHeight + pad * 1.5f
        val rect = RectF(margin, margin, margin + boxWidth, margin + boxHeight)

        if (style != WatermarkStyle.MODERN) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(145, 8, 13, 26)
            }
            val radius = if (style == WatermarkStyle.CYBER_HUD) 14f * scale else 22f * scale
            canvas.drawRoundRect(rect, radius, radius, bgPaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = if (style == WatermarkStyle.CYBER_HUD) 3f * scale else 1.5f * scale
                color = if (style == WatermarkStyle.CYBER_HUD) {
                    Color.rgb(0, 229, 255)
                } else {
                    Color.argb(45, 255, 255, 255)
                }
            }
            canvas.drawRoundRect(rect, radius, radius, borderPaint)
        }

        var y = rect.top + pad + textSize * 0.85f
        for (line in lines) {
            canvas.drawText(line, rect.left + pad, y, textPaint)
            y += lineHeight
        }
    }

    private fun saveToMediaStore(context: Context, sourceFile: File, displayName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/RoamCam")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(uri)?.use { out ->
                sourceFile.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "RoamCam"
            ).apply { mkdirs() }
            val dest = File(dir, displayName)
            sourceFile.copyTo(dest, overwrite = true)
        }
    }

    fun sharePhoto(context: Context, filePath: String, shareTitle: String) {
        val file = File(filePath)
        if (!file.exists()) return
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Captured with RoamCam")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, shareTitle))
    }
}

object ExternalLinks {
    fun openUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openGoogleMaps(context: Context, lat: Double, lng: Double) {
        openUrl(context, "https://maps.google.com/?q=$lat,$lng")
    }

    fun openGoogleTraffic(context: Context) {
        openUrl(context, "https://www.google.com/maps/@?api=1&map_action=map&layer=traffic")
    }

    fun shareText(context: Context, text: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
