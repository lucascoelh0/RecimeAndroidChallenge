package com.lcoelho.recime.di

import android.content.Context
import com.lcoelho.recime.data.remote.FakeRecipeApi
import com.lcoelho.recime.data.remote.RecipeApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    private const val RECIPES_ASSET = "recipes.json"
    private val SIMULATED_LATENCY = 300.milliseconds

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    /** Singleton so the parsed recipes are cached for the whole app. */
    @Provides
    @Singleton
    fun provideRecipeApi(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): RecipeApi = FakeRecipeApi(
        loadJson = { context.assets.open(RECIPES_ASSET).bufferedReader().use { it.readText() } },
        ioDispatcher = ioDispatcher,
        latency = SIMULATED_LATENCY,
    )
}
