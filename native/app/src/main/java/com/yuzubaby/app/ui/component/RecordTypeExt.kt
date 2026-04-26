package com.yuzubaby.app.ui.component

import androidx.compose.ui.graphics.Color
import com.yuzubaby.app.data.model.RecordType

val RecordType.composeColor: Color get() = Color(this.colorHex)
