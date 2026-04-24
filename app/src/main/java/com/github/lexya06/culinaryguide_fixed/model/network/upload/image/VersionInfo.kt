package com.github.lexya06.culinaryguide_fixed.model.network.upload.image

import com.google.gson.annotations.SerializedName

data class VersionInfo(
    // ID версии
    @SerializedName("id") val id: String,

    // Название версии (например, "Version 1")
    @SerializedName("name") val name: String
)