package com.edunova

import android.app.Application
import com.edunova.data.EduNovaDatabase
import com.edunova.data.EduNovaRepository
import com.edunova.data.SecureKeyStore
import com.edunova.data.SeedData
import com.edunova.data.TutorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency container — deliberately no DI framework to keep the build simple. */
class EduNovaApplication : Application() {

    lateinit var repository: EduNovaRepository
        private set
    lateinit var keyStore: SecureKeyStore
        private set
    lateinit var tutorService: TutorService
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val db = EduNovaDatabase.get(this)
        repository = EduNovaRepository(db)
        keyStore = SecureKeyStore(this)
        tutorService = TutorService(keyStore)
        appScope.launch { SeedData.seedIfEmpty(db) }
    }
}
