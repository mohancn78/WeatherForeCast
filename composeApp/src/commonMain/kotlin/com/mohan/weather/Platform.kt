package com.mohan.weather

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform