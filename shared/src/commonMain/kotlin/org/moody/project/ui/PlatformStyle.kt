package org.moody.project.ui

enum class PlatformStyle {
    IOS,
    ANDROID,
}

expect fun currentPlatformStyle(): PlatformStyle
