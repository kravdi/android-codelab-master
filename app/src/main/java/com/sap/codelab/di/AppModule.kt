package com.sap.codelab.di

import androidx.room.Room
import com.sap.codelab.repository.AndroidLocationProvider
import com.sap.codelab.repository.IMemoRepository
import com.sap.codelab.repository.LocationProvider
import com.sap.codelab.repository.MIGRATION_1_TO_2
import com.sap.codelab.repository.Database
import com.sap.codelab.repository.Repository
import com.sap.codelab.service.StartLocationTrackingUseCase
import com.sap.codelab.view.detail.MemoDetail
import com.sap.codelab.view.detail.MemoDetailViewModel
import com.sap.codelab.view.home.HomeViewModel
import com.sap.codelab.view.map.MapProvider
import com.sap.codelab.view.map.OsmMapProvider
import com.sap.codelab.voice.DefaultVoiceCommandParser
import com.sap.codelab.voice.SpeechInputProvider
import com.sap.codelab.voice.SystemSpeechInputProvider
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private const val DATABASE_NAME = "codelab"

internal val appModule = module {
    single {
        Room.databaseBuilder(androidContext(), Database::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_1_TO_2)
            .build()
    }
    single { get<Database>().getMemoDao() }
    single<IMemoRepository> { Repository(get()) }

    scope<MemoDetail> {
        scoped<MapProvider> { OsmMapProvider() }
    }
    single<LocationProvider> { AndroidLocationProvider(androidContext()) }
    single<SpeechInputProvider> { SystemSpeechInputProvider(androidContext(), DefaultVoiceCommandParser()) }
    factory { StartLocationTrackingUseCase() }

    viewModel { HomeViewModel(get()) }
    viewModel { MemoDetailViewModel(get(), get()) }
}
