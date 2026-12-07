package com.meyastra.astrafit.domain.model

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class PremiumFeature(
    val id: String,
    val titleEn: String,
    val titleKm: String,
    val descriptionEn: String,
    val descriptionKm: String
) {
    UNLIMITED_HISTORY(
        id = "unlimited_history",
        titleEn = "Unlimited Session History (>3 Sessions)",
        titleKm = "ប្រវត្តិហាត់ប្រាណមិនកំណត់ (> 3 វគ្គ)",
        descriptionEn = "Unlock all recorded workouts in your vault beyond the free 3-session preview.",
        descriptionKm = "បើកមើលប្រវត្តិហាត់ប្រាណទាំងអស់លើសពី 3 វគ្គដោយឥតកំណត់។"
    ),
    EXTENDED_CALENDAR_ARCHIVE(
        id = "extended_calendar_archive",
        titleEn = "Extended Calendar Archive (>7 Days)",
        titleKm = "មើលប្រតិទិនចាស់ៗក្រោយ 7 ថ្ងៃ (> 7 ថ្ងៃ)",
        descriptionEn = "Inspect past workout days older than 7 days on the Home calendar strip.",
        descriptionKm = "អាចចុចមើលទិន្នន័យថ្ងៃហាត់ប្រាណចាស់ៗដែលលើសពី 7 ថ្ងៃមុន។"
    ),
    VIDEO_3D_HD_EXPORT(
        id = "video_3d_hd_export",
        titleEn = "3D Route Replay Video (MP4) & 2.0x Speed",
        titleKm = "រក្សាទុកវីដេអូផែនទី 3D (MP4) & ល្បឿន 2.0x",
        descriptionEn = "Save & share animated H.264 MP4 3D Route Replay Videos with 0.2x–2.0x speed control.",
        descriptionKm = "រក្សាទុក និងចែករំលែកវីដេអូ 3D MP4 ចូលទូរស័ព្ទជាមួយការកំណត់ល្បឿន 0.2x–2.0x។"
    ),
    CUSTOM_VEHICLE_AVATARS(
        id = "custom_vehicle_avatars",
        titleEn = "Vehicle & 3D Pointers (Motorbike, Car, 3D Arrow)",
        titleKm = "រូបសញ្ញា GPS ពិសេស (ម៉ូតូ, ឡាន, ព្រួញ 3D)",
        descriptionEn = "Unlock Motorbike, Car, and 3D Arrow map avatars with adaptive vehicle speed heatmap zones.",
        descriptionKm = "បើកប្រើរូបសញ្ញា ម៉ូតូ, ឡាន និងព្រួញ 3D ជាមួយពណ៌ខ្សែផ្លូវតាមល្បឿនយានយន្ត។"
    ),
    AI_COACH_UNLIMITED(
        id = "ai_coach_unlimited",
        titleEn = "AI Coach Pro Insights & Pacing Plans",
        titleKm = "គ្រូបង្វឹក AI វិភាគស៊ីជម្រៅ",
        descriptionEn = "Unlimited personalized AI training analysis, recovery checks, and race pacing plans.",
        descriptionKm = "សុំយោបល់គ្រូបង្វឹក AI វិភាគការហាត់ប្រាណ និងផែនការរត់ដោយឥតកំណត់។"
    ),
    GHOST_PACER_PRO(
        id = "ghost_pacer_pro",
        titleEn = "Ghost Pacer Pro (Race Saved Routes)",
        titleKm = "Ghost Pacer Pro (ប្រណាំងជាមួយផ្លូវចាស់)",
        descriptionEn = "Race live against your historical GPS route polylines and custom target paces.",
        descriptionKm = "ប្រណាំងផ្ទាល់ជាមួយខ្សែផ្លូវចាស់របស់អ្នក និងកំណត់ល្បឿនគោលដៅលើផែនទី។"
    );

    fun title(isKhmer: Boolean): String = if (isKhmer) titleKm else titleEn
    fun description(isKhmer: Boolean): String = if (isKhmer) descriptionKm else descriptionEn

    companion object {
        fun fromId(id: String): PremiumFeature? = entries.firstOrNull { it.id == id }
    }
}

data class RedeemCodeSpec(
    val code: String,
    val isUnlimitedMaster: Boolean,
    val labelEn: String,
    val labelKm: String
)

data class PremiumEntitlementState(
    val isFullVipUnlocked: Boolean = false,
    val unlockedFeatures: Set<PremiumFeature> = emptySet(),
    val redeemedSingleUseCodes: Set<String> = emptySet(),
    val codeToUnlockedFeatureId: Map<String, String> = emptyMap(),
    val masterCodeUseCount: Int = 0
) {
    fun hasFeature(feature: PremiumFeature): Boolean {
        return isFullVipUnlocked || feature in unlockedFeatures
    }

    val unlockedCount: Int
        get() = if (isFullVipUnlocked) PremiumFeature.entries.size else unlockedFeatures.size
}

sealed interface RedeemCodeResult {
    data class MasterVipUnlocked(
        val code: String,
        val totalUses: Int
    ) : RedeemCodeResult

    data class SingleFeatureUnlocked(
        val code: String,
        val unlockedFeature: PremiumFeature
    ) : RedeemCodeResult

    data class ErrorAlreadyUsed(
        val code: String,
        val previouslyUnlocked: PremiumFeature?
    ) : RedeemCodeResult

    data class ErrorInvalidCode(
        val rawInput: String
    ) : RedeemCodeResult
}

object PremiumRedeemManager {
    private const val PREFS_NAME = "astrafit_premium_entitlements_v295"
    private const val KEY_FULL_VIP = "is_full_vip_unlocked"
    private const val KEY_UNLOCKED_FEATURES = "unlocked_features_csv"
    private const val KEY_USED_CODES = "redeemed_single_use_codes_csv"
    private const val KEY_CODE_MAP = "code_to_feature_map_csv"
    private const val KEY_MASTER_USES = "master_code_use_count"

    const val FREE_MAX_VISIBLE_SESSIONS = 3
    const val FREE_MAX_CALENDAR_DAYS = 7

    const val MASTER_UNLIMITED_CODE = "ASTRA-VIP-UNLIMITED"

    val SINGLE_USE_RANDOM_CODES: List<String> = listOf(
        "ASTRA-GIFT-01",
        "ASTRA-GIFT-02",
        "ASTRA-GIFT-03",
        "ASTRA-GIFT-04",
        "ASTRA-GIFT-05",
        "ASTRA-GIFT-06",
        "ASTRA-GIFT-07",
        "ASTRA-GIFT-08",
        "ASTRA-GIFT-09"
    )

    val ALL_TEN_CODES: List<RedeemCodeSpec> = buildList {
        add(
            RedeemCodeSpec(
                code = MASTER_UNLIMITED_CODE,
                isUnlimitedMaster = true,
                labelEn = "Master VIP Code · Unlocks ALL 6 PRO Features · No Use Limit (∞)",
                labelKm = "កូដ VIP ពេញលេញ · បើកមុខងារ PRO ទាំងអស់ · ប្រើបានមិនកំណត់ (∞)"
            )
        )
        SINGLE_USE_RANDOM_CODES.forEachIndexed { idx, code ->
            add(
                RedeemCodeSpec(
                    code = code,
                    isUnlimitedMaster = false,
                    labelEn = "Mystery Code #${idx + 1} · Random 1 PRO Feature · 1-Use Limit (1/1)",
                    labelKm = "កូដចាប់រង្វាន់ #${idx + 1} · បើកមុខងារ PRO ចៃដន្យ 1 · ប្រើបាន 1 ដងគត់"
                )
            )
        }
    }

    private val _state = MutableStateFlow(PremiumEntitlementState())
    val state: StateFlow<PremiumEntitlementState> = _state.asStateFlow()

    @Volatile
    private var isInitialized = false

    fun ensureLoaded(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (!isInitialized) {
                _state.value = readFromPrefs(context.applicationContext)
                isInitialized = true
            }
        }
    }

    fun redeemCode(
        context: Context,
        rawCodeInput: String,
        randomSource: Random = Random.Default
    ): RedeemCodeResult {
        ensureLoaded(context)
        val normalized = rawCodeInput.trim().uppercase()
        if (normalized.isBlank()) {
            return RedeemCodeResult.ErrorInvalidCode(rawCodeInput)
        }

        val current = _state.value

        // 1. Check if it is the 1 Master Unlimited VIP Code
        if (normalized == MASTER_UNLIMITED_CODE) {
            val nextMasterUses = current.masterCodeUseCount + 1
            val updated = current.copy(
                isFullVipUnlocked = true,
                unlockedFeatures = PremiumFeature.entries.toSet(),
                masterCodeUseCount = nextMasterUses
            )
            saveAndPublish(context.applicationContext, updated)
            return RedeemCodeResult.MasterVipUnlocked(
                code = normalized,
                totalUses = nextMasterUses
            )
        }

        // 2. Check if it is one of the 9 Single-Use Random 1-Feature Codes
        if (normalized in SINGLE_USE_RANDOM_CODES) {
            if (normalized in current.redeemedSingleUseCodes) {
                val prevFeature = current.codeToUnlockedFeatureId[normalized]
                    ?.let { PremiumFeature.fromId(it) }
                return RedeemCodeResult.ErrorAlreadyUsed(
                    code = normalized,
                    previouslyUnlocked = prevFeature
                )
            }

            // Pick a random feature that is not yet in unlockedFeatures (if any remain locked)
            val remainingLocked = PremiumFeature.entries.filter { it !in current.unlockedFeatures }
            val chosenFeature = if (remainingLocked.isNotEmpty()) {
                remainingLocked[randomSource.nextInt(remainingLocked.size)]
            } else {
                PremiumFeature.entries[randomSource.nextInt(PremiumFeature.entries.size)]
            }

            val nextUnlockedFeatures = current.unlockedFeatures + chosenFeature
            val nextUsedCodes = current.redeemedSingleUseCodes + normalized
            val nextMap = current.codeToUnlockedFeatureId + (normalized to chosenFeature.id)
            val allUnlockedNow = nextUnlockedFeatures.size >= PremiumFeature.entries.size

            val updated = current.copy(
                isFullVipUnlocked = current.isFullVipUnlocked || allUnlockedNow,
                unlockedFeatures = nextUnlockedFeatures,
                redeemedSingleUseCodes = nextUsedCodes,
                codeToUnlockedFeatureId = nextMap
            )
            saveAndPublish(context.applicationContext, updated)
            return RedeemCodeResult.SingleFeatureUnlocked(
                code = normalized,
                unlockedFeature = chosenFeature
            )
        }

        return RedeemCodeResult.ErrorInvalidCode(rawCodeInput)
    }

    fun resetAllForTesting(context: Context) {
        val clean = PremiumEntitlementState()
        saveAndPublish(context.applicationContext, clean)
    }

    private fun readFromPrefs(context: Context): PremiumEntitlementState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val fullVip = prefs.getBoolean(KEY_FULL_VIP, false)
        val featuresCsv = prefs.getString(KEY_UNLOCKED_FEATURES, "").orEmpty()
        val usedCodesCsv = prefs.getString(KEY_USED_CODES, "").orEmpty()
        val mapCsv = prefs.getString(KEY_CODE_MAP, "").orEmpty()
        val masterUses = prefs.getInt(KEY_MASTER_USES, 0)

        val features = featuresCsv.split(",")
            .mapNotNull { PremiumFeature.fromId(it.trim()) }
            .toSet()
        val usedCodes = usedCodesCsv.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .toSet()
        val codeMap = mapCsv.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                    parts[0].trim().uppercase() to parts[1].trim()
                } else {
                    null
                }
            }
            .toMap()

        return PremiumEntitlementState(
            isFullVipUnlocked = fullVip,
            unlockedFeatures = if (fullVip) PremiumFeature.entries.toSet() else features,
            redeemedSingleUseCodes = usedCodes,
            codeToUnlockedFeatureId = codeMap,
            masterCodeUseCount = masterUses
        )
    }

    private fun saveAndPublish(context: Context, newState: PremiumEntitlementState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val featuresCsv = newState.unlockedFeatures.joinToString(",") { it.id }
        val usedCodesCsv = newState.redeemedSingleUseCodes.joinToString(",")
        val mapCsv = newState.codeToUnlockedFeatureId.entries.joinToString(",") { "${it.key}:${it.value}" }

        prefs.edit()
            .putBoolean(KEY_FULL_VIP, newState.isFullVipUnlocked)
            .putString(KEY_UNLOCKED_FEATURES, featuresCsv)
            .putString(KEY_USED_CODES, usedCodesCsv)
            .putString(KEY_CODE_MAP, mapCsv)
            .putInt(KEY_MASTER_USES, newState.masterCodeUseCount)
            .apply()

        _state.value = newState
        isInitialized = true
    }
}
