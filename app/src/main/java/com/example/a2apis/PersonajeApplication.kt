package com.example.a2apis

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class PersonajeApplication :
    Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false)
            .build()
}