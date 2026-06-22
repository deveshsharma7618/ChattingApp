package com.deveshsharma.chattingapp.di

import android.content.Context
import android.content.SharedPreferences
import com.deveshsharma.chattingapp.data.remote.AuthApiService
import com.deveshsharma.chattingapp.data.remote.AuthInterceptor
import com.deveshsharma.chattingapp.data.remote.ChatApiService
import com.deveshsharma.chattingapp.data.remote.SocketManager
import com.deveshsharma.chattingapp.data.repository.AuthRepositoryImpl
import com.deveshsharma.chattingapp.data.repository.ChatRepositoryImpl
import com.deveshsharma.chattingapp.domain.repository.AuthRepository
import com.deveshsharma.chattingapp.domain.repository.ChatRepository
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "http://10.213.23.145:3000/api/"

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideChatApiService(retrofit: Retrofit): ChatApiService {
        return retrofit.create(ChatApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideSocketManager(): SocketManager {
        return SocketManager()
    }

    @Provides
    @Singleton
    fun provideAuthRepository(api: AuthApiService, sharedPreferences: SharedPreferences, gson: Gson): AuthRepository {
        return AuthRepositoryImpl(api, sharedPreferences, gson)
    }

    @Provides
    @Singleton
    fun provideChatRepository(api: ChatApiService, socketManager: SocketManager): ChatRepository {
        return ChatRepositoryImpl(api,socketManager )
    }
}
