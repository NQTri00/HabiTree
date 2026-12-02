package com.mamxanh.app.feature.home.data.di

import com.mamxanh.app.feature.home.data.repository.AndroidHomeTreeSelectionRepository
import com.mamxanh.app.feature.home.domain.usecase.HomeTreeSelectionRepository
import org.koin.dsl.module

val homeTreeSelectionDataModule =
    module {
        single<HomeTreeSelectionRepository> { AndroidHomeTreeSelectionRepository(get()) }
    }
