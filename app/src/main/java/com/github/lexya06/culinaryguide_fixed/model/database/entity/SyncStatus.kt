package com.github.lexya06.culinaryguide_fixed.model.database.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SyncStatus {
    @SerialName("SYNCED")
    SYNCED,

    @SerialName("PENDING_CREATE")
    PENDING_CREATE,

    @SerialName("PENDING_UPDATE")
    PENDING_UPDATE,

    @SerialName("PENDING_DELETE")
    PENDING_DELETE
}