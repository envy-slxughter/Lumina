package com.lumina.music

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import com.lumina.music.ui.image.EmbeddedArtFetcher

@HiltAndroidApp
class LuminaApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .crossfade(true)
        .components {
            add(EmbeddedArtFetcher.Factory(this@LuminaApp))
        }
        .build()
}
