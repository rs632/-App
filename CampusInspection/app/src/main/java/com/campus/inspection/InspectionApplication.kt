package com.campus.inspection

import android.app.Application
import com.campus.inspection.data.InspectionRepository

class InspectionApplication : Application() {
    val repository: InspectionRepository by lazy { InspectionRepository.get(this) }
}
