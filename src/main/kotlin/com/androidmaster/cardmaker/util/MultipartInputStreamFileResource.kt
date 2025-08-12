package com.androidmaster.cardmaker.util

import org.springframework.core.io.InputStreamResource
import java.io.InputStream

class MultipartInputStreamFileResource(
    inputStream: InputStream,
    private val filename: String
) : InputStreamResource(inputStream) {
    override fun getFilename(): String = filename
    override fun contentLength(): Long = -1
}
