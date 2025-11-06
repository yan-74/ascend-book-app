package com.example.bookreadingapp.data.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

// Inteface to mock it during test
interface IFileRepository {
    fun createFile(directoryName: String, fileName: String, absolute: Boolean = false): File
    fun listDirectoryContents(directoryName: String): List<String>
    fun downloadFile(url: String, file: File): Boolean
    fun unzipFile(zipFile: File, outputDir: File): Boolean
    fun deleteDirectoryContents(directoryName: String)
    fun findBookCover(directory: File): File?
}

open class FileRepository(private val context: Context) : IFileRepository {

    override fun createFile(directoryName: String, fileName: String, absolute: Boolean): File {
        val downloadFolder = if (!absolute) File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName) else File(directoryName)
        if (!downloadFolder.exists()) downloadFolder.mkdirs()
        Log.d( "FolderTest", "${downloadFolder.exists()}")
        return File(downloadFolder, fileName)
    }

    override fun listDirectoryContents(directoryName: String): List<String> {
        val downloadFolder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        return downloadFolder.listFiles()?.map { it.name } ?: emptyList()
    }

    override fun downloadFile(url: String, file: File): Boolean {
        return try {
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful || response.body == null) return false
            response.body!!.byteStream().use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    copyStream(inputStream, outputStream)
                }
            }
            Log.d( "DownloadTest", file.absolutePath)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    private fun copyStream(input: InputStream, output: FileOutputStream) {
        val buffer = ByteArray(1024)
        var length: Int
        while (input.read(buffer).also { length = it } > 0) {
            output.write(buffer, 0, length)
        }
    }

    //UNZIP UTILS OBJECT TAKEN FROM: https://gist.github.com/NitinPraksash9911/dea21ec4b8ae7df068f8f891187b6d1e
    override fun unzipFile(zipFile: File, outputDir: File): Boolean{
        return try{
            UnzipUtils.unzip(zipFile, outputDir.absolutePath)
            Log.d("UnzipTest", "Successfully unzipped ${zipFile.name} to ${outputDir.absolutePath}")
            true
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e("UnzipTest", "IOException while unzipping ${zipFile.name}: ${e.message}", e)
            false
        } catch (e: Exception) {
            Log.e("UnzipTest", "Error while unzipping ${zipFile.name}: ${e.message}", e)
            false
        }
    }

    override fun deleteDirectoryContents(directoryName: String) {
        val downloadFolder = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), directoryName)
        downloadFolder.listFiles()?.forEach { it.delete() }
    }


    override fun findBookCover(directory: File): File? {
        directory.listFiles()?.forEach { file ->
            // https://developer.android.com/reference/java/io/File
            if (file.isDirectory) {
                val result = findBookCover(file)
                if (result != null) {
                    return result
                }
            // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io/extension.html
            } else if (file.extension in listOf("jpg", "png")) {
                return file
            }
        }
        return null
    }
}