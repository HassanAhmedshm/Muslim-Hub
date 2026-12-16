package com.muslimhub.app.core

import android.content.Context
import com.muslimhub.app.data.preferences.UserPreferencesRepository
import com.muslimhub.app.data.repository.AzkarRepository
import com.muslimhub.app.data.repository.HadithRepository
import com.muslimhub.app.data.repository.IslamHouseRepository
import com.muslimhub.app.data.repository.TasbihRepository

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val preferences = UserPreferencesRepository(appContext)
    val azkarRepository = AzkarRepository(appContext)
    val hadithRepository = HadithRepository(appContext)
    val islamHouseRepository = IslamHouseRepository(appContext)
    val tasbihRepository = TasbihRepository(appContext)
}
