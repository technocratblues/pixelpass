package io.mosip.pixelpass.common

import io.mosip.pixelpass.exception.DecompressedSizeExceededException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

class BoundedReadTest {
    private fun bytes(size: Int) = ByteArray(size) { (it % 251).toByte() }

    @Test
    fun `reads an empty stream`() {
        assertContentEquals(ByteArray(0), ByteArray(0).inputStream().readBounded(maxSize = 10, chunkSize = 4))
    }

    @Test
    fun `reads a stream smaller than the cap`() {
        val data = bytes(7)
        assertContentEquals(data, data.inputStream().readBounded(maxSize = 10, chunkSize = 4))
    }

    @Test
    fun `reads a stream exactly at the cap`() {
        val data = bytes(10)
        assertContentEquals(data, data.inputStream().readBounded(maxSize = 10, chunkSize = 4))
    }

    @Test
    fun `rejects a stream one byte over the cap`() {
        assertFailsWith<DecompressedSizeExceededException> {
            bytes(11).inputStream().readBounded(maxSize = 10, chunkSize = 4)
        }
    }

    @Test
    fun `rejects a stream far over the cap without reading it all`() {
        val stream = bytes(1_000).inputStream()
        assertFailsWith<DecompressedSizeExceededException> { stream.readBounded(maxSize = 10, chunkSize = 4) }
        assert(stream.available() > 900)
    }
}
