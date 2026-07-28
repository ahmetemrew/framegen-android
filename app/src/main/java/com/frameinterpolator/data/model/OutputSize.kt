package com.frameinterpolator.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class OutputSize(
    val width: Int,
    val height: Int,
    val label: String
) : Parcelable
