package dev.freecode.sonora

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import dev.freecode.sonora.ui.image.EmbeddedArtFetcher

@HiltAndroidApp
class SonoraApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .crossfade(true)
        .components {
            add(EmbeddedArtFetcher.Factory(this@SonoraApp))
        }
        .build()
}
