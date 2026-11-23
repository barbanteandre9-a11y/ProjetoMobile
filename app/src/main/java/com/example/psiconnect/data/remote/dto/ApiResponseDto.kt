package com.example.psiconnect.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponseDto<T>(
    @SerializedName("data_response")
    val dataResponse: T? = null,
    val message: String? = null,
    @SerializedName("response_code")
    val responseCode: Int = 200
)
