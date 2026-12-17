package com.example.livi.controller

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class CloudinaryHelp(private val context: Context? = null) {

    private companion object {
        const val TAG = "CloudinaryHelp"

        // TODO: thay bằng thông tin của bạn
        const val CLOUD_NAME = "duilx2pyk"
        const val UPLOAD_PRESET = "livi_products"

        const val UPLOAD_URL = "https://api.cloudinary.com/v1_1/duilx2pyk/image/upload"
    }

    suspend fun uploadImage(imagePath: String): String {
        if (imagePath.isBlank()) throw IllegalArgumentException("Đường dẫn ảnh trống")
        if (imagePath.startsWith("http")) return imagePath

        return withContext(Dispatchers.IO) {
            var tempFile: File? = null
            var connection: HttpURLConnection? = null
            try {
                // Copy ảnh ra file tạm để biết chính xác dung lượng và tránh mất quyền đọc content://
                tempFile = File.createTempFile("upload_", ".jpg", context?.cacheDir)
                openStream(imagePath).use { input ->
                    tempFile.outputStream().use { out -> input.copyTo(out) }
                }

                val boundary = "----LiviBoundary${System.currentTimeMillis()}"
                val crlf = "\r\n"
                val head = (
                        "--$boundary$crlf" +
                                "Content-Disposition: form-data; name=\"upload_preset\"$crlf$crlf" +
                                "$UPLOAD_PRESET$crlf" +
                                "--$boundary$crlf" +
                                "Content-Disposition: form-data; name=\"file\"; filename=\"image.jpg\"$crlf" +
                                "Content-Type: image/jpeg$crlf$crlf"
                        ).toByteArray()
                val tail = "$crlf--$boundary--$crlf".toByteArray()
                val totalLength = head.size + tempFile.length() + tail.size

                connection = (URL(UPLOAD_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 15_000
                    readTimeout = 60_000
                    setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                    setFixedLengthStreamingMode(totalLength)
                }

                connection.outputStream.use { out ->
                    out.write(head)
                    tempFile.inputStream().use { it.copyTo(out) }
                    out.write(tail)
                    out.flush()
                }

                val code = connection.responseCode
                val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }
                    .orEmpty()

                if (code !in 200..299) {
                    val msg = runCatching {
                        JSONObject(body).getJSONObject("error").getString("message")
                    }.getOrDefault(body)
                    throw Exception("HTTP $code: $msg")
                }

                JSONObject(body).getString("secure_url")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Error uploading image to Cloudinary", e)
                throw Exception("Không thể tải ảnh lên Cloudinary: ${e.message}")
            } finally {
                connection?.disconnect()
                tempFile?.delete()
            }
        }
    }

    suspend fun uploadImages(imagePaths: List<String>): List<String> = coroutineScope {
        imagePaths.map { path -> async(Dispatchers.IO) { uploadImage(path) } }.awaitAll()
    }

    private fun openStream(imagePath: String): InputStream {
        val uri = Uri.parse(imagePath)
        return when (uri.scheme) {
            "content" -> context?.contentResolver?.openInputStream(uri)
                ?: throw IllegalStateException("Không mở được ảnh: $imagePath")
            "file" -> File(requireNotNull(uri.path)).inputStream()
            null -> File(imagePath).inputStream()
            else -> throw IllegalArgumentException("Đường dẫn ảnh không hợp lệ: $imagePath")
        }
    }
}