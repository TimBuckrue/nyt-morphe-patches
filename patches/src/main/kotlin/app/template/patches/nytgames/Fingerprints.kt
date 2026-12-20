package app.template.patches.nytgames

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// NYT Games (com.nytimes.crossword) v6.53.0
//
// Subscription architecture (as of 6.53.0, subauth rewrite):
//   SubauthClientImpl — new facade that implements SubauthClient,
//     SubauthEntitlementClient, SubauthPurchaseClient, SubauthUserClient and
//     SubauthUserUIClient; every entitlement method is a 3-instruction
//     forward to the delegate in field `a`.
//   SubauthEntitlementClientImpl — real implementation:
//     D() → NYTUserImpl.d() == REGISTERED_SUBSCRIBED_LINKED (fully entitled)
//     J() → Google Play activeEntitlements().contains(Games)
//     P() → NYTUserState.f  ← the "has Games subscription" flag
//     R() → level == ANONYMOUSLY_SUBSCRIBED || REGISTERED_SUBSCRIBED_UNLINKED
//     k() → active entitlement set is not empty
//
// "isSubscribed" gate chain:
//   AppEntitlementsImpl.g() → SubauthRxJavaClientImpl.i()
//   → GamesSubauth2PurchaseClientImpl.d() → SubauthEntitlementClient.P()
//   → UserEntitlements.isSubscriber
//   30+ call sites (archive, family archive, victory dialogs, Me tab,
//   AccountSettingsViewModel, ...) read this single boolean.
//
// Patch strategy (single target):
//   SubauthEntitlementClientImpl.P() → always return true
//
// Uniqueness:
//   P()Z is `public final` with no parameters, and SubauthEntitlementClientImpl
//   defines exactly one P()Z (verified by disassembly of the 6.53.0 APK).
//   The facade SubauthClientImpl also has a P()Z, but Fingerprint compares
//   definingClass with EQUALS semantics for full type declarations, so the
//   facade can never match. The methodCall filter below additionally pins the
//   body to the DI delegation that makes P() the root of the gate chain:
//
//     iget-object v0, v0, ...SubauthEntitlementClientImpl;->b  L.../Subauth;
//     iget-object v0, v0, L.../Subauth;->e  L.../di/SubauthComponent;
//     invoke-interface v0, L.../di/SubauthComponent;->c()L.../ NYTUser;   ← filter
//     move-result-object v0
//     check-cast v0, L.../nytuser/NYTUserImpl;
//     iget-object v0, v0, L.../NYTUserImpl;->d  L.../NYTUserState;
//     iget-boolean v0, v0, L.../NYTUserState;->f Z
//     return v0
//
// Only isSubscribed is patched — isLoggedIn is deliberately left alone, since
// forcing it triggers a getMe network call without a real session and shows
// "Oops, something went wrong" on the Me page (same lesson as 6.33.0).

/**
 * Matches SubauthEntitlementClientImpl.P()Z — the "has Games subscription" gate.
 *
 * The single instruction filter matches the invoke-interface that resolves
 * SubauthComponent.c() (the DI getter for NYTUser), which is how P() reaches
 * the NYTUserState.f subscription flag. Patching the method to always return
 * true propagates through every downstream entitlement check.
 */
internal object IsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/games/integrations/subauth/library/SubauthEntitlementClientImpl;",
    name = "P",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/nytimes/android/subauth/core/di/SubauthComponent;",
            name = "c",
            returnType = "Lcom/nytimes/android/subauth/core/api/client/NYTUser;",
            opcode = Opcode.INVOKE_INTERFACE,
        ),
    ),
)