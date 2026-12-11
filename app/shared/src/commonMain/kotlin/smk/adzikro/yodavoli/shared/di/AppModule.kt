package smk.adzikro.yodavoli.shared.di

import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import smk.adzikro.yodavoli.core.athlete.AthleteRepository
import smk.adzikro.yodavoli.core.athlete.AthleteUseCases
import smk.adzikro.yodavoli.core.auth.AuthRepository
import smk.adzikro.yodavoli.core.auth.LoginUseCase
import smk.adzikro.yodavoli.core.auth.RegisterUseCase
import smk.adzikro.yodavoli.core.data.InMemoryResultRepository
import smk.adzikro.yodavoli.core.data.remote.AnalysisApi
import smk.adzikro.yodavoli.core.data.remote.ApiClient
import smk.adzikro.yodavoli.core.data.remote.AthleteApi
import smk.adzikro.yodavoli.core.data.remote.AuthApi
import smk.adzikro.yodavoli.core.data.remote.MeasurementApi
import smk.adzikro.yodavoli.core.data.remote.createHttpClientEngine
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.SaveMeasurementSessionUseCase
import smk.adzikro.yodavoli.core.usecase.CompareAthletesUseCase
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import smk.adzikro.yodavoli.core.usecase.ResultRepository
import smk.adzikro.yodavoli.shared.viewmodel.AddAthleteViewModel
import smk.adzikro.yodavoli.shared.viewmodel.AthleteListViewModel
import smk.adzikro.yodavoli.shared.viewmodel.IdentifyTalentViewModel
import smk.adzikro.yodavoli.shared.viewmodel.InputPengukuranViewModel
import smk.adzikro.yodavoli.shared.viewmodel.LoginViewModel
import smk.adzikro.yodavoli.shared.viewmodel.RegisterViewModel

val appModule = module {
    // Ktor HttpClient & Engine
    single { createHttpClientEngine() }
    single<HttpClient> { ApiClient.create(engine = get()) }

    // Real Remote Repositories
    single<AuthRepository> { AuthApi(client = get()) }
    single<AthleteRepository> { AthleteApi(client = get()) }
    single<MeasurementRepository> { MeasurementApi(client = get()) }
    single { AnalysisApi(client = get()) }
    single<ResultRepository> { InMemoryResultRepository() }

    // Use Cases
    factory { AthleteUseCases(repository = get()) }
    factory { LoginUseCase(authRepository = get()) }
    factory { RegisterUseCase(authRepository = get()) }
    factory { SaveMeasurementSessionUseCase(repository = get()) }
    factory { IdentifyTalentUseCase(measurementRepository = get(), resultRepository = get()) }
    factory { CompareAthletesUseCase(identifyTalentUseCase = get(), resultRepository = get()) }

    // ViewModels
    viewModel { LoginViewModel(loginUseCase = get()) }
    viewModel { RegisterViewModel(registerUseCase = get()) }
    viewModel { AddAthleteViewModel(athleteUseCases = get()) }
    viewModel { AthleteListViewModel(athleteUseCases = get(), analysisApi = get()) }
    viewModel { IdentifyTalentViewModel(identifyTalentUseCase = get()) }
    viewModel { InputPengukuranViewModel(measurementRepository = get(), saveMeasurementSessionUseCase = get(), analysisApi = get(), identifyTalentUseCase = get()) }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(appModule)
    }
}
