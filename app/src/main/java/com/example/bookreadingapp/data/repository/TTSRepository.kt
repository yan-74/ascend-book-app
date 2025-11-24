package com.example.bookreadingapp.data.repository

import android.content.Context
import org.readium.adapter.pdfium.document.PdfiumDocumentFactory
import org.readium.r2.shared.util.asset.AssetRetriever
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.http.DefaultHttpClient
import org.readium.r2.shared.util.toUrl
import org.readium.r2.streamer.PublicationOpener
import org.readium.r2.streamer.parser.DefaultPublicationParser
import java.io.File

sealed class TTSState(){
    object Idle : TTSState()
    object Preparing : TTSState()
    object Playing : TTSState()
    object Paused : TTSState()
    object Stopped : TTSState()
    object Error : TTSState()
}

//code taken from: https://github.com/readium/kotlin-toolkit/blob/develop/test-app/src/main/java/org/readium/r2/testapp/Readium.kt

class TTSRepository(private val context: Context){
    suspend fun setup(){
        //opening a publication
        val httpClient = DefaultHttpClient()
        val assetRetriever = AssetRetriever(
            contentResolver = context.contentResolver,
            httpClient = httpClient
        )

        val publicationOpener = PublicationOpener(
            publicationParser = DefaultPublicationParser(
                context,
                httpClient = httpClient,
                assetRetriever = assetRetriever,
                pdfFactory = PdfiumDocumentFactory(context)
            )
        )

        //retrieve an 'Asset' to access the file content
        val url = File("path").toUrl()
        val asset = assetRetriever.retrieve(url).getOrElse {  }
    }

}