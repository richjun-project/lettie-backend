package com.richjun.dearglobe.global.service

import com.amazonaws.services.s3.AmazonS3Client
import com.amazonaws.services.s3.model.ObjectMetadata
import com.amazonaws.services.s3.model.PutObjectRequest
import com.richjun.dearglobe.global.exception.FileUploadException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Service
class S3Service(
    private val amazonS3Client: AmazonS3Client
) {
    @Value("\${cloud.aws.s3.bucket}")
    private lateinit var bucket: String

    @Value("\${cloud.aws.s3.folder}")
    private lateinit var folder: String

    fun uploadImage(file: MultipartFile): String {
        validateFile(file)

        val fileName = createFileName(file.originalFilename)
        val objectMetadata = ObjectMetadata().apply {
            contentType = file.contentType
            contentLength = file.size
        }

        try {
            amazonS3Client.putObject(
                PutObjectRequest(
                    bucket,
                    "$folder$fileName",
                    file.inputStream,
                    objectMetadata
                )
            )
        } catch (e: Exception) {
            throw FileUploadException("파일 업로드에 실패했습니다: ${e.message}")
        }

        return amazonS3Client.getUrl(bucket, "$folder$fileName").toString()
    }

    private fun validateFile(file: MultipartFile) {
        if (file.isEmpty) {
            throw FileUploadException("빈 파일입니다.")
        }

        val contentType = file.contentType
        if (contentType == null || !contentType.startsWith("image/")) {
            throw FileUploadException("이미지 파일만 업로드할 수 있습니다.")
        }

        if (file.size > 5 * 1024 * 1024) { // 5MB
            throw FileUploadException("파일 크기는 5MB를 초과할 수 없습니다.")
        }
    }

    private fun createFileName(originalFileName: String?): String {
        return "${UUID.randomUUID()}_${originalFileName?.replace(" ", "_")}"
    }
} 