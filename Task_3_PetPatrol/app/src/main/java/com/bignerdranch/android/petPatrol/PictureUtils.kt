package com.bignerdranch.android.petPatrol

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlin.math.roundToInt

fun getScaledBitmap(path: String, destWidth: Int, destHeight: Int): Bitmap {
    // Read image dimensions
    val options = BitmapFactory.Options()
    options.inJustDecodeBounds = true
    BitmapFactory.decodeFile(path, options)

    val srcWidth = options.outWidth.toFloat()
    val srcHeight = options.outHeight.toFloat()

    // Determine scale down amount
    val sampleSize = if(srcHeight <= destHeight && srcWidth <= destWidth){
        1
    }else {
        val heightScale = srcHeight / destHeight
        val widthScale = srcWidth / destWidth
        minOf(heightScale, widthScale).roundToInt()
    }
        // Read in and create final bitmap
    return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply{
        inSampleSize = sampleSize
    })
}