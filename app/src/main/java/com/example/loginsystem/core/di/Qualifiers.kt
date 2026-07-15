package com.example.loginsystem.core.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

/** Retrofit/OkHttp used only for token refresh (no auth interceptor/authenticator). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshClient

/** The authenticated OkHttp client used for all normal API calls. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthenticatedClient
