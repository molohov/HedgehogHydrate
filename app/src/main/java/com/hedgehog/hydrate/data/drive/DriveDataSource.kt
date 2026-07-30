package com.hedgehog.hydrate.data.drive

import android.accounts.Account
import android.content.Context
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.ByteArrayContent
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import com.hedgehog.hydrate.data.auth.GoogleAuthManager
import com.hedgehog.hydrate.data.model.WaterData
import com.squareup.moshi.Moshi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DriveDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authManager: GoogleAuthManager,
    private val moshi: Moshi,
) {
    private val adapter = moshi.adapter(WaterData::class.java)

    companion object {
        private const val APP_FOLDER_NAME = "HedgehogHydrate"
        private const val DATA_FILE_NAME = "data.json"
        private const val MIME_JSON = "application/json"
        private const val MIME_FOLDER = "application/vnd.google-apps.folder"
    }

    suspend fun readData(): Result<WaterData?> = withContext(Dispatchers.IO) {
        runCatching {
            val drive = buildDriveService() ?: return@runCatching null
            val fileId = findDataFileId(drive) ?: return@runCatching null
            val output = ByteArrayOutputStream()
            drive.files().get(fileId).executeMediaAndDownloadTo(output)
            adapter.fromJson(output.toString(Charsets.UTF_8.name()))
        }
    }

    suspend fun writeData(data: WaterData): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val drive = buildDriveService() ?: error("Not signed in to Google")
            val folderId = findOrCreateFolder(drive)
            val jsonBytes = adapter.toJson(data).toByteArray(Charsets.UTF_8)
            val existingId = findDataFileId(drive, folderId)

            val content = ByteArrayContent(MIME_JSON, jsonBytes)
            if (existingId != null) {
                drive.files().update(existingId, null, content).execute()
            } else {
                val metadata = File().apply {
                    name = DATA_FILE_NAME
                    parents = listOf(folderId)
                    mimeType = MIME_JSON
                }
                drive.files().create(metadata, content).execute()
            }
            Unit
        }
    }

    private fun buildDriveService(): Drive? {
        val account: Account = authManager.getSignedInAccount() ?: return null
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_FILE),
        ).apply {
            selectedAccount = account
        }
        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential,
        )
            .setApplicationName("Hedgehog Hydrate")
            .build()
    }

    private fun findOrCreateFolder(drive: Drive): String {
        val query = "mimeType='$MIME_FOLDER' and name='$APP_FOLDER_NAME' and trashed=false"
        val existing = drive.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id)")
            .execute()
            .files
            ?.firstOrNull()

        if (existing?.id != null) return existing.id

        val folder = File().apply {
            name = APP_FOLDER_NAME
            mimeType = MIME_FOLDER
        }
        return drive.files().create(folder)
            .setFields("id")
            .execute()
            .id
    }

    private fun findDataFileId(drive: Drive, folderId: String? = null): String? {
        val resolvedFolderId = folderId ?: run {
            val query = "mimeType='$MIME_FOLDER' and name='$APP_FOLDER_NAME' and trashed=false"
            drive.files().list()
                .setQ(query)
                .setSpaces("drive")
                .setFields("files(id)")
                .execute()
                .files
                ?.firstOrNull()
                ?.id
        } ?: return null

        val query = "name='$DATA_FILE_NAME' and '$resolvedFolderId' in parents and trashed=false"
        return drive.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id)")
            .execute()
            .files
            ?.firstOrNull()
            ?.id
    }
}
