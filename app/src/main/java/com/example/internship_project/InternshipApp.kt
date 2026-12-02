package com.example.internship_project

import android.app.Application
import com.example.internship_project.recyclerViewActivity.API.AppDatabase
import com.example.internship_project.recyclerViewActivity.API.PostRepository
import com.example.internship_project.recyclerViewActivity.API.RetrofitInstance
import kotlin.getValue

class InternshipApp : Application() {
    val repository by lazy {
        PostRepository(RetrofitInstance.api, AppDatabase.getInstance(this).postDao())
    }
    override fun onCreate() {
        super.onCreate()
        NotiHelper.createChannel(this)
    }
}

