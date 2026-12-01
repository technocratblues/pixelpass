package io.mosip.pixelpass.zlib

import io.mosip.pixelpass.common.readBounded
import io.mosip.pixelpass.compressor.Compressor
import java.util.zip.Deflater
import java.util.zip.DeflaterInputStream
import java.util.zip.InflaterInputStream

internal class ZLibCompressor : Compressor {
    override fun encode(input: ByteArray, qualityLevel: Int): ByteArray {
        // DeflaterInputStream leaves a caller-supplied Deflater open, so release its native memory here.
        val deflater = Deflater(qualityLevel)
        try {
            return DeflaterInputStream(input.inputStream(), deflater).use { it.readBytes() }
        } finally {
            deflater.end()
        }
    }

    override fun decode(input: ByteArray): ByteArray =
        InflaterInputStream(input.inputStream()).use { it.readBounded() }
}