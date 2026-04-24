package com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer

import kotlinx.coroutines.flow.Flow

interface ConnectivityObserver {
    fun observe(): Flow<Status>

    enum class Status {
        Available, Unavailable, Lost
    }
}