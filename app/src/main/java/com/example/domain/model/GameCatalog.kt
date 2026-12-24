package com.example.domain.model

enum class DistrictTheme(
  val titleFa: String,
  val subtitleFa: String,
) {
  BAZAAR_DAY(
    titleFa = "محله ۱: بازار قدیم و لاله‌زار",
    subtitleFa = "تاق‌های آجری، کاشی فیروزه‌ای و ترافیک روزانه"
  ),
  VALIASR_SUNSET(
    titleFa = "محله ۲: بلوار چنار و غروب",
    subtitleFa = "درختان چنار پاییزی، جوب آب و ترافیک شلوغ غروب"
  ),
  OLD_BRIDGE_NIGHT(
    titleFa = "محله ۳: پل‌های قدیمی و شب تهران",
    subtitleFa = "نور چراغ‌های قدیمی، کامیون خاور و سرعت شبانه"
  )
}

enum class UpgradeStat(val titleFa: String, val maxLevel: Int = 5) {
  SPEED("سرعت و شتاب"),
  HANDLING("چابکی فرمان"),
  ARMOR("استحکام بدنه"),
  TURBO("توربو و آهنربا")
}

data class BikeSpec(
  val id: String,
  val nameFa: String,
  val taglineFa: String,
  val priceCoins: Int,
  val baseTopSpeedKmh: Float,
  val baseHandling: Float,
  val baseHearts: Int,
  val baseTurboDurationSec: Float,
  val primaryColorHex: Long,
  val accentColorHex: Long,
  val helmetColorHex: Long
)

data class StageSpec(
  val stageNumber: Int,
  val titleFa: String,
  val district: DistrictTheme,
  val distanceMeters: Int,
  val laneCount: Int,
  val hasOncomingLane: Boolean,
  val trafficDensity: Float,
  val trafficBaseSpeed: Float,
  val allowLaneChangers: Boolean,
  val allowRoadCones: Boolean,
  val oneStarScore: Int,
  val twoStarScore: Int,
  val threeStarScore: Int,
  val completionRewardCoins: Int
)

object GameCatalog {
  val bikes: List<BikeSpec> = listOf(
    BikeSpec(
      id = "honda_125",
      nameFa = "هوندا ۱۲۵ کلاسیک",
      taglineFa = "موتور خاطره‌انگیز و چابک کوچه‌های قدیم",
      priceCoins = 0,
      baseTopSpeedKmh = 115f,
      baseHandling = 1.0f,
      baseHearts = 2,
      baseTurboDurationSec = 2.6f,
      primaryColorHex = 0xFFD62828,
      accentColorHex = 0xFFF77F00,
      helmetColorHex = 0xFF2EC4B6
    ),
    BikeSpec(
      id = "pulse_180",
      nameFa = "پالس اسپرت ۱۸۰",
      taglineFa = "شتاب سریع و تغییر لاین تیز برای لایی‌کشی",
      priceCoins = 350,
      baseTopSpeedKmh = 135f,
      baseHandling = 1.18f,
      baseHearts = 2,
      baseTurboDurationSec = 3.2f,
      primaryColorHex = 0xFF0096C7,
      accentColorHex = 0xFF48CAE4,
      helmetColorHex = 0xFFFFB703
    ),
    BikeSpec(
      id = "trail_250",
      nameFa = "کراس آفرود ۲۵۰",
      taglineFa = "بدنه مستحکم و تعادل عالی بین وانت و کامیون",
      priceCoins = 850,
      baseTopSpeedKmh = 148f,
      baseHandling = 1.28f,
      baseHearts = 3,
      baseTurboDurationSec = 3.6f,
      primaryColorHex = 0xFFE07A5F,
      accentColorHex = 0xFFF2CC8F,
      helmetColorHex = 0xFF2A9D8F
    ),
    BikeSpec(
      id = "super_1000",
      nameFa = "سوپربایک توربو ۱۰۰۰",
      taglineFa = "نهایت سرعت در بزرگراه‌های شبانه تهران",
      priceCoins = 1800,
      baseTopSpeedKmh = 175f,
      baseHandling = 1.42f,
      baseHearts = 3,
      baseTurboDurationSec = 4.5f,
      primaryColorHex = 0xFFE63946,
      accentColorHex = 0xFFFFD166,
      helmetColorHex = 0xFFF1FAEE
    )
  )

  val stages: List<StageSpec> = listOf(
    StageSpec(
      stageNumber = 1,
      titleFa = "کوچه‌پس‌کوچه‌های لاله‌زار",
      district = DistrictTheme.BAZAAR_DAY,
      distanceMeters = 750,
      laneCount = 3,
      hasOncomingLane = false,
      trafficDensity = 0.52f,
      trafficBaseSpeed = 165f,
      allowLaneChangers = false,
      allowRoadCones = false,
      oneStarScore = 450,
      twoStarScore = 950,
      threeStarScore = 1550,
      completionRewardCoins = 90
    ),
    StageSpec(
      stageNumber = 2,
      titleFa = "چهارراه حسن‌آباد",
      district = DistrictTheme.BAZAAR_DAY,
      distanceMeters = 950,
      laneCount = 3,
      hasOncomingLane = false,
      trafficDensity = 0.65f,
      trafficBaseSpeed = 185f,
      allowLaneChangers = true,
      allowRoadCones = false,
      oneStarScore = 650,
      twoStarScore = 1300,
      threeStarScore = 2050,
      completionRewardCoins = 120
    ),
    StageSpec(
      stageNumber = 3,
      titleFa = "شلوغی سبزه میدان",
      district = DistrictTheme.BAZAAR_DAY,
      distanceMeters = 1150,
      laneCount = 4,
      hasOncomingLane = false,
      trafficDensity = 0.76f,
      trafficBaseSpeed = 205f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 850,
      twoStarScore = 1650,
      threeStarScore = 2500,
      completionRewardCoins = 150
    ),
    StageSpec(
      stageNumber = 4,
      titleFa = "سایه‌سار چنارهای ولیعصر",
      district = DistrictTheme.VALIASR_SUNSET,
      distanceMeters = 1300,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 0.72f,
      trafficBaseSpeed = 215f,
      allowLaneChangers = true,
      allowRoadCones = false,
      oneStarScore = 1050,
      twoStarScore = 1950,
      threeStarScore = 2900,
      completionRewardCoins = 180
    ),
    StageSpec(
      stageNumber = 5,
      titleFa = "غروب میدان منیریه",
      district = DistrictTheme.VALIASR_SUNSET,
      distanceMeters = 1500,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 0.82f,
      trafficBaseSpeed = 230f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 1250,
      twoStarScore = 2300,
      threeStarScore = 3400,
      completionRewardCoins = 220
    ),
    StageSpec(
      stageNumber = 6,
      titleFa = "سربالایی پهلوی قدیم",
      district = DistrictTheme.VALIASR_SUNSET,
      distanceMeters = 1700,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 0.90f,
      trafficBaseSpeed = 245f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 1500,
      twoStarScore = 2650,
      threeStarScore = 3900,
      completionRewardCoins = 260
    ),
    StageSpec(
      stageNumber = 7,
      titleFa = "ترافیک عصرگاهی پل چوبی",
      district = DistrictTheme.VALIASR_SUNSET,
      distanceMeters = 1900,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 0.98f,
      trafficBaseSpeed = 260f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 1750,
      twoStarScore = 3000,
      threeStarScore = 4400,
      completionRewardCoins = 300
    ),
    StageSpec(
      stageNumber = 8,
      titleFa = "شب‌گردی پل مدیریت",
      district = DistrictTheme.OLD_BRIDGE_NIGHT,
      distanceMeters = 2100,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 1.02f,
      trafficBaseSpeed = 275f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 2000,
      twoStarScore = 3450,
      threeStarScore = 5000,
      completionRewardCoins = 360
    ),
    StageSpec(
      stageNumber = 9,
      titleFa = "بزرگراه چمران در نیمه‌شب",
      district = DistrictTheme.OLD_BRIDGE_NIGHT,
      distanceMeters = 2350,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 1.12f,
      trafficBaseSpeed = 290f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 2350,
      twoStarScore = 3950,
      threeStarScore = 5700,
      completionRewardCoins = 420
    ),
    StageSpec(
      stageNumber = 10,
      titleFa = "فینال آزادی: پادشاه لایی",
      district = DistrictTheme.OLD_BRIDGE_NIGHT,
      distanceMeters = 2700,
      laneCount = 4,
      hasOncomingLane = true,
      trafficDensity = 1.22f,
      trafficBaseSpeed = 310f,
      allowLaneChangers = true,
      allowRoadCones = true,
      oneStarScore = 2800,
      twoStarScore = 4600,
      threeStarScore = 6600,
      completionRewardCoins = 600
    )
  )

  fun getBike(id: String): BikeSpec = bikes.firstOrNull { it.id == id } ?: bikes.first()

  fun getStage(stageNumber: Int): StageSpec =
    stages.firstOrNull { it.stageNumber == stageNumber } ?: stages.first()

  fun upgradeCost(currentLevel: Int): Int = when (currentLevel) {
    1 -> 80
    2 -> 160
    3 -> 280
    4 -> 450
    else -> 9999
  }
}
