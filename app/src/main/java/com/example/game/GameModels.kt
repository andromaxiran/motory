package com.example.game

enum class GamePhase {
  COUNTDOWN,
  RUNNING,
  PAUSED,
  VICTORY,
  CRASHED
}

enum class IranianCarType(
  val widthNorm: Float,
  val heightNorm: Float,
  val baseSpeedFactor: Float,
  val canChangeLane: Boolean
) {
  PAYKAN_WHITE(widthNorm = 0.145f, heightNorm = 0.145f, baseSpeedFactor = 0.85f, canChangeLane = false),
  PAYKAN_TAXI(widthNorm = 0.145f, heightNorm = 0.145f, baseSpeedFactor = 0.95f, canChangeLane = true),
  PRIDE_131(widthNorm = 0.135f, heightNorm = 0.135f, baseSpeedFactor = 0.98f, canChangeLane = true),
  PEUGEOT_405(widthNorm = 0.148f, heightNorm = 0.155f, baseSpeedFactor = 1.12f, canChangeLane = true),
  NISSAN_BLUE(widthNorm = 0.162f, heightNorm = 0.175f, baseSpeedFactor = 0.78f, canChangeLane = false),
  KHAVAR_TRUCK(widthNorm = 0.185f, heightNorm = 0.235f, baseSpeedFactor = 0.65f, canChangeLane = false),
  ROAD_CONE(widthNorm = 0.085f, heightNorm = 0.065f, baseSpeedFactor = 0.0f, canChangeLane = false)
}

enum class CollectibleKind {
  COIN,
  TURBO_CAN,
  SHIELD_HELMET,
  MAGNET
}

data class TrafficVehicle(
  val id: Int,
  val type: IranianCarType,
  val laneIndex: Int,
  val targetLaneIndex: Int,
  val xNorm: Float,
  val yNorm: Float,
  val speedKmh: Float,
  val isOncoming: Boolean,
  val bodyColorHex: Long,
  val blinkerDir: Int = 0, // -1 left, 0 none, +1 right
  val blinkerTimer: Float = 0f,
  val nearMissAwarded: Boolean = false
)

data class CollectibleItem(
  val id: Int,
  val kind: CollectibleKind,
  val xNorm: Float,
  val yNorm: Float,
  val pulsePhase: Float = 0f
)

data class ParticleEffect(
  val xNorm: Float,
  val yNorm: Float,
  val vx: Float,
  val vy: Float,
  val life: Float,
  val maxLife: Float,
  val radiusDp: Float,
  val colorHex: Long
)

data class FloatingCallout(
  val id: Int,
  val textFa: String,
  val xNorm: Float,
  val yNorm: Float,
  val life: Float,
  val maxLife: Float,
  val colorHex: Long
)

data class GameHudState(
  val phase: GamePhase = GamePhase.COUNTDOWN,
  val countdownSeconds: Int = 3,
  val distanceMeters: Float = 0f,
  val targetDistanceMeters: Int = 800,
  val speedKmh: Float = 65f,
  val maxSpeedKmh: Float = 120f,
  val score: Int = 0,
  val coinsCollected: Int = 0,
  val nearMissCount: Int = 0,
  val comboMultiplier: Int = 1,
  val comboTimer: Float = 0f,
  val hearts: Int = 2,
  val maxHearts: Int = 2,
  val turboCharge: Float = 0.5f, // 0f..1f
  val isTurboActive: Boolean = false,
  val shieldTimer: Float = 0f,
  val magnetTimer: Float = 0f,
  val invulnerableTimer: Float = 0f,
  val playerXNorm: Float = 0.5f,
  val playerYNorm: Float = 0.78f,
  val playerLeanDegrees: Float = 0f,
  val roadScrollOffset: Float = 0f,
  val vehicles: List<TrafficVehicle> = emptyList(),
  val collectibles: List<CollectibleItem> = emptyList(),
  val particles: List<ParticleEffect> = emptyList(),
  val callouts: List<FloatingCallout> = emptyList(),
  val screenShake: Float = 0f
)
