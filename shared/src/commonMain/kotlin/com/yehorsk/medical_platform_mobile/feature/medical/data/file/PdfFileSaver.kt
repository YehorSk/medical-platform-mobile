package com.yehorsk.medical_platform_mobile.feature.medical.data.file

import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class PdfFileSaver {

    suspend fun save(file: PlatformFile, bytes: ByteArray): EmptyResult<DataError.Local> =
        withContext(NonCancellable) {
            try {
                file.write(bytes)
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                discard(file)
                Result.Failure(DataError.Local.UNKNOWN)
            }
        }

    suspend fun discard(file: PlatformFile) {
        try {
            file.delete(mustExist = false)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }
}
