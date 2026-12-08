package com.holianska.recipeapp.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.holianska.recipeapp.data.local.getDatabaseBuilder
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
actual fun rememberPlatformModule(): Module {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        module {
            single { KSafe(context) }
            single { getDatabaseBuilder(context) }
        }
    }
}