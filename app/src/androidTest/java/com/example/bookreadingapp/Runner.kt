package com.example.bookreadingapp

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication
import android.app.Instrumentation
//https://stackoverflow.com/questions/73336601/android-custom-runners-newapplication-called-but-hilttestapplication-not-bein
class Runner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader,
        className: String,
        context: Context
    ): Application = Instrumentation.newApplication(HiltTestApplication::class.java, context)
}
