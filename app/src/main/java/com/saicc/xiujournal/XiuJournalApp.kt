package com.saicc.xiujournal

import android.app.Application
import com.saicc.xiujournal.data.repository.JournalRepository

class XiuJournalApp : Application() {

    lateinit var journalRepository: JournalRepository
        private set

    override fun onCreate() {
        super.onCreate()
        journalRepository = JournalRepository(this)
    }
}
