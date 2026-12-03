package com.linkside.app

/**
 * Global compile-time feature flags.
 *
 * [SUBSCRIPTIONS_ENABLED] gates the paid tier system (Silver / Gold).
 * While it is `false` the app ships as fully free: every tier-gated feature is
 * unlocked (see [com.linkside.app.data.model.User.isSilver] / `isGold`) and tier UI is hidden.
 * Paid-feature call sites still go through [com.linkside.app.ui.components.hasTier] and
 * [com.linkside.app.ui.components.TierUpsellSheet], so flipping this flag later can
 * grandfather existing users and start charging new ones without rewriting screens.
 * Mirrors iOS `FeatureFlags.subscriptionsEnabled` and the backend `SUBSCRIPTIONS_ENABLED`;
 * flip all three together.
 */
object FeatureFlags {
    const val SUBSCRIPTIONS_ENABLED = false
}
