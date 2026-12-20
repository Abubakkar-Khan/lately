package com.lately.app

import android.app.Application
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.repository.LatelyRepository

class LatelyApplication : Application() {

    lateinit var database: LatelyDatabase
        private set

    lateinit var repository: LatelyRepository
        private set

    lateinit var prefs: com.lately.app.data.AppPrefs
        private set

    override fun onCreate() {
        super.onCreate()
        // Memories were removed; delete any photos they left behind.
        java.io.File(filesDir, "memories").deleteRecursively()
        prefs = com.lately.app.data.AppPrefs(this)
        database = LatelyDatabase.getInstance(this)
        repository = LatelyRepository(database)
    }
}
