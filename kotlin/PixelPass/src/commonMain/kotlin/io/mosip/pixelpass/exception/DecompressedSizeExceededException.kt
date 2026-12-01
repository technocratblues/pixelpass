package io.mosip.pixelpass.exception

class DecompressedSizeExceededException(maxSize: Int) :
    Exception("Decompressed data exceeds maximum allowed size of $maxSize bytes")
