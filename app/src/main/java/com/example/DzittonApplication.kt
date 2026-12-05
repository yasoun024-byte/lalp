package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.data.DzittonRepository

class DzittonApplication : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(DzittonRepository.sharedHttpClient)
            .crossfade(true)
            .build()
    }
}
