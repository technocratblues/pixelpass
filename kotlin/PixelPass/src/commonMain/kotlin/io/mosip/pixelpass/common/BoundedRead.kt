package io.mosip.pixelpass.common

import io.mosip.pixelpass.exception.DecompressedSizeExceededException
import io.mosip.pixelpass.shared.DECOMPRESSION_CHUNK_SIZE
import io.mosip.pixelpass.shared.MAX_DECOMPRESSED_SIZE
import java.io.ByteArrayOutputStream
import java.io.InputStream

// Each read asks for at most one byte past the cap, so a hostile stream is
// rejected before the decoder can produce or the buffer can hold more.
internal fun InputStream.readBounded(
    maxSize: Int = MAX_DECOMPRESSED_SIZE,
    chunkSize: Int = DECOMPRESSION_CHUNK_SIZE
): ByteArray {
    val output = ByteArrayOutputStream()
    val chunk = ByteArray(chunkSize)
    var total = 0
    while (true) {
        val request = minOf(chunk.size.toLong(), maxSize.toLong() - total + 1).toInt()
        val read = read(chunk, 0, request)
        if (read < 0) return output.toByteArray()
        total += read
        if (total > maxSize) throw DecompressedSizeExceededException(maxSize)
        output.write(chunk, 0, read)
    }
}
