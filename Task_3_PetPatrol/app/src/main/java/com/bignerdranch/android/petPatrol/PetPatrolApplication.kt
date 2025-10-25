package com.bignerdranch.android.petPatrol

import android.app.Application

class PetPatrolApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PetRepository.initialize(this)
    }
}