
package com.derivpricealarm.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AlarmScreenCoordinator {

    var isMainActivityResumed by mutableStateOf(false)

    var isAlarmActivityVisible by mutableStateOf(false)
}
