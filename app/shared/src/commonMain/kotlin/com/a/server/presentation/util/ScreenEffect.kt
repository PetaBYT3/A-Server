package com.a.server.presentation.util

import com.a.server.navigation.NavigationEffect
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.core.annotation.Single

@Single
class ScreenEffect {
    private val _effect = Channel<NavigationEffect>(Channel.UNLIMITED)
    val effect = _effect.receiveAsFlow()

    suspend fun sendEffect(navigationEffect: NavigationEffect) {
        _effect.send(navigationEffect)
    }
}