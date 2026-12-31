package app.template.patches.vinted.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VINTED

private const val OFFER_AD_ACTION_NONE =
    "Lcom/vinted/shared/ads/offerad/OfferAdAction;->SHOULD_NOT_SHOW_VAN_OFFER_AD:Lcom/vinted/shared/ads/offerad/OfferAdAction;"

private fun MutableMethod.returnBoxedZero() = addInstructions(
    0,
    """
        const/4 t0, 0x0
        invoke-static { t0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object t0
        return-object t0
    """
)

private fun MutableMethod.returnBoxedFalse() = addInstructions(
    0,
    """
        sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object t0
    """
)

private fun MutableMethod.returnOfferAdActionNone() = addInstructions(
    0,
    """
        sget-object t0, $OFFER_AD_ACTION_NONE
        return-object t0
    """
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes banner, native, catalog, offer, VAN, Rokt, AppLovin, GAM, inbox, and Vungle ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VINTED)

    execute {
        // Void no-ops (preloaders, SDK init, Vungle mediation).
        listOf(
            applovinStartAdPreloadingFingerprint,
            gamStartAdPreloadingFingerprint,
            bannerAdLoaderStartAdPreloadingFingerprint,
            roktSdkInitOnCreateFingerprint,
            roktSdkInitSyncConsentFingerprint,
            vungleBannerValidateAndLoadFingerprint,
            vungleShowAdFingerprint
        ).forEach { it.method.returnEarly() }

        // Primitive boolean false.
        inboxAnchoredShouldShowAdFingerprint.method.returnEarly(false)

        // Nullable Object/ad returns.
        // Note: vanManagerLoadAdWithPlacementFingerprint takes a Function2 callback; verify no hangs at runtime.
        listOf(
            vintedAdManagerAwaitBannerAdFingerprint,
            catalogAdLoaderLoadFingerprint,
            catalogAdLoaderLoadVanMrecFingerprint,
            catalogAdLoaderLoadVanSlotAdFingerprint,
            vanManagerLoadAdWithPlacementFingerprint,
            vanManagerLoadControlSlotAdFingerprint,
            vanManagerLoadFixedSizeMrecAdFingerprint,
            vanManagerLoadItemBoxNativeAdFingerprint,
            vanManagerLoadSlotAdFingerprint,
            applovinAwaitBannerAdFingerprint,
            applovinGetBannerAdFingerprint,
            gamAwaitBannerAdFingerprint,
            gamGetBannerAdFingerprint,
            bannerAdLoaderAwaitAdFingerprint,
            bannerAdLoaderGetAdFingerprint,
            bannerAdLoaderLoadAdFingerprint,
            blockedAdBackfillLoadVanAdFingerprint
        ).forEach { it.method.returnEarly(null as Void?) }

        // Boxed Integer(0) returns.
        listOf(
            vintedAdManagerLoadDigitalLabelOfferAdFingerprint,
            offerAdManagerLoadDigitalLabelOfferAdFingerprint
        ).forEach { it.method.returnBoxedZero() }

        // Boxed Boolean.FALSE returns (avoid null to prevent unboxing NPEs).
        listOf(
            offerAdManagerLoadRoktAdFingerprint,
            offerAdManagerLoadVanOfferAdFingerprint,
            roktManagerLoadOfferAdFingerprint,
            adsInteractorShouldShowOfferAdFingerprint
        ).forEach { it.method.returnBoxedFalse() }

        // OfferAdAction.SHOULD_NOT_SHOW_VAN_OFFER_AD enum returns.
        listOf(
            vintedAdManagerLoadPostTransactionalOfferAdFingerprint,
            offerAdManagerLoadPostTransactionalOfferAdFingerprint
        ).forEach { it.method.returnOfferAdActionNone() }
    }
}

// VintedAdManager
private val vintedAdManagerAwaitBannerAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/VintedAdManager;",
    name = "awaitBannerAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vintedAdManagerLoadDigitalLabelOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/VintedAdManager;",
    name = "loadDigitalLabelOfferAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vintedAdManagerLoadPostTransactionalOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/VintedAdManager;",
    name = "loadPostTransactionalOfferAd",
    returnType = "Ljava/lang/Enum;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/vinted/core/money/Money;",
        "Ljava/util/List;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

// CatalogAdLoader
private val catalogAdLoaderLoadFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/catalog/listings/CatalogAdLoader;",
    name = "load",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val catalogAdLoaderLoadVanMrecFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/catalog/listings/CatalogAdLoader;",
    name = "loadVanMrec",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
)

private val catalogAdLoaderLoadVanSlotAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/catalog/listings/CatalogAdLoader;",
    name = "loadVanSlotAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
)

// OfferAdManager
private val offerAdManagerLoadDigitalLabelOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/offerad/OfferAdManager;",
    name = "loadDigitalLabelOfferAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val offerAdManagerLoadPostTransactionalOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/offerad/OfferAdManager;",
    name = "loadPostTransactionalOfferAd",
    returnType = "Ljava/lang/Enum;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/vinted/core/money/Money;",
        "Ljava/util/List;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val offerAdManagerLoadRoktAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/offerad/OfferAdManager;",
    name = "loadRoktAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/vinted/core/money/Money;",
        "Ljava/util/List;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val offerAdManagerLoadVanOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/offerad/OfferAdManager;",
    name = "loadVanOfferAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

// VanManager
private val vanManagerLoadAdWithPlacementFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/van/VanManager;",
    name = "loadAdWithPlacement",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/AdSource;",
        "Lkotlin/jvm/functions/Function2;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vanManagerLoadControlSlotAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/van/VanManager;",
    name = "loadControlSlotAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/van/VanSlotAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vanManagerLoadFixedSizeMrecAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/van/VanManager;",
    name = "loadFixedSizeMrecAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vanManagerLoadItemBoxNativeAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/van/VanManager;",
    name = "loadItemBoxNativeAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/NativeAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val vanManagerLoadSlotAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/van/VanManager;",
    name = "loadSlotAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/van/VanSlotAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

// ApplovinManager
private val applovinAwaitBannerAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/applovin/ApplovinManager;",
    name = "awaitBannerAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val applovinGetBannerAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/applovin/ApplovinManager;",
    name = "getBannerAd",
    returnType = "Lcom/vinted/shared/ads/BannerAd;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Ljava/lang/String;"
    )
)

private val applovinStartAdPreloadingFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/applovin/ApplovinManager;",
    name = "startAdPreloading",
    returnType = "V",
    parameters = listOf("Lcom/vinted/shared/ads/BannerAdSource;")
)

// GamManager
private val gamAwaitBannerAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/gam/GamManager;",
    name = "awaitBannerAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val gamGetBannerAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/gam/GamManager;",
    name = "getBannerAd",
    returnType = "Lcom/vinted/shared/ads/BannerAd;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/BannerAdSource;",
        "Ljava/lang/String;"
    )
)

private val gamStartAdPreloadingFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/gam/GamManager;",
    name = "startAdPreloading",
    returnType = "V",
    parameters = listOf("Lcom/vinted/shared/ads/BannerAdSource;")
)

// BannerAdLoader & backfill
private val bannerAdLoaderAwaitAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/mediation/BannerAdLoader;",
    name = "awaitAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/mediation/MediatedAdSource;",
        "Lcom/vinted/analytics/screens/Screen;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val bannerAdLoaderGetAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/mediation/BannerAdLoader;",
    name = "getAd",
    returnType = "Lcom/vinted/shared/ads/Ad;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/mediation/MediatedAdSource;",
        "Lcom/vinted/analytics/screens/Screen;"
    )
)

private val bannerAdLoaderLoadAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/mediation/BannerAdLoader;",
    name = "loadAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/vinted/shared/ads/mediation/BannerPlacement;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val bannerAdLoaderStartAdPreloadingFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/mediation/BannerAdLoader;",
    name = "startAdPreloading",
    returnType = "V",
    parameters = listOf("Lcom/vinted/shared/ads/mediation/MediatedAdSource;")
)

private val blockedAdBackfillLoadVanAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/mediation/BlockedAdBackfillBannerAd;",
    name = "loadVanAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
)

// Rokt
private val roktManagerLoadOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/rokt/RoktManager;",
    name = "loadOfferAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/vinted/core/money/Money;",
        "Ljava/util/List;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val roktSdkInitOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/rokt/RoktSdkInitializer;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf()
)

private val roktSdkInitSyncConsentFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/rokt/RoktSdkInitializer;",
    name = "syncConsent",
    returnType = "V",
    parameters = listOf()
)

// Other ad surfaces
private val adsInteractorShouldShowOfferAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/shared/ads/api/AdsInteractor;",
    name = "shouldShowOfferAd",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    )
)

private val inboxAnchoredShouldShowAdFingerprint = Fingerprint(
    definingClass = "Lcom/vinted/feature/conversation/inbox/InboxAnchoredAdManagerImpl;",
    name = "shouldShowAd",
    returnType = "Z",
    parameters = listOf("Ljava/lang/Long;")
)

// Vungle mediation (merged from generated RemoveAdsPatch)
private val vungleBannerValidateAndLoadFingerprint = Fingerprint(
    definingClass = "Lcom/google/ads/mediation/vungle/renderers/VungleBannerAd;",
    name = "validateParamsAndLoadAd",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/mediation/MediationBannerAdConfiguration;"),
    strings = listOf(
        "Failed to load bidding banner ad from Liftoff Monetize. Missing or invalid App ID configured for this ad source instance in the AdMob or Ad Manager UI.",
        "com.google.ads.mediation.vungle",
        "placementID"
    )
)

private val vungleShowAdFingerprint = Fingerprint(
    definingClass = "Lcom/google/ads/mediation/vungle/VungleMediationAdapter;",
    name = "showAd",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "com.google.ads.mediation.vungle",
        "Failed to show waterfall rewarded ad from Liftoff Monetize."
    )
)
