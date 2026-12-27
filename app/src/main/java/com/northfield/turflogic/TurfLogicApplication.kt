package com.northfield.turflogic

import android.app.Application
import com.northfield.turflogic.data.billing.PlayBillingRepository
import com.northfield.turflogic.data.local.PreferencesRepository
import com.northfield.turflogic.data.local.TurfDatabase

class TurfLogicApplication : Application() {
    val database: TurfDatabase by lazy { TurfDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val billingRepository: PlayBillingRepository by lazy { PlayBillingRepository(this) }

    override fun onCreate() {
        super.onCreate()
        billingRepository.initialize()
    }
}
