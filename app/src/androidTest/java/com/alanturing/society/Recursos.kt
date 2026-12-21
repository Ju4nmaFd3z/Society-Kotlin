package com.alanturing.society

import androidx.test.platform.app.InstrumentationRegistry

// Coil carga las imágenes de prueba desde los drawables de la app
internal fun recurso(id: Int) =
    "android.resource://" + InstrumentationRegistry.getInstrumentation().targetContext.packageName + "/" + id
