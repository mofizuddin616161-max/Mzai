package com.example.domain.model

data class NovaPhaseInfo(
    val phaseNumber: Int,
    val title: String,
    val summary: String,
    val isActive: Boolean
)

object NovaRoadmapCatalog {
    val phases = listOf(
        NovaPhaseInfo(
            phaseNumber = 1,
            title = "Foundation, Theme & Permissions",
            summary = "Material 3 Dark/Light/AMOLED engine, adaptive bottom navigation, onboarding, and full Permission Dashboard.",
            isActive = true
        ),
        NovaPhaseInfo(
            phaseNumber = 2,
            title = "AI Chat, Room History & API Keys",
            summary = "Streaming Markdown chat, long-term memory, persona selector, PDF/image analysis, and custom API key settings.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 3,
            title = "Voice Engine & Wake Word",
            summary = "Bangla/English/Hindi STT & TTS, pitch/speed controls, continuous chat, and 'Hey Nova' foreground service.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 4,
            title = "Device Automation & Accessibility",
            summary = "Calls, WhatsApp, alarms, system toggles, routines, notification reader, and Accessibility screen control.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 5,
            title = "Neural Lens (CameraX + ML Kit)",
            summary = "Live object detection, food/plant identification, OCR text copy, QR scanner, and visual Q&A.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 6,
            title = "AI Search & Deep Research",
            summary = "Grounded web citations, weather, prayer times, cricket scores, and multi-step cited research reports.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 7,
            title = "Floating Bubble, Widgets & Tile",
            summary = "System overlay bubble, home widget, Quick Settings tile, daily planner, and habit tracker.",
            isActive = false
        ),
        NovaPhaseInfo(
            phaseNumber = 8,
            title = "Final Polish & Release APK",
            summary = "End-to-end verification, battery tuning, ProGuard optimization, and signed release build.",
            isActive = false
        )
    )
}
