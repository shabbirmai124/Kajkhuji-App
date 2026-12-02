package com.kajkhujibd.app.ui.theme

import com.kajkhujibd.shared.i18n.AppLanguage

/**
 * Helper for instant zero-reload Bangla / English text resolution across all KajKhuji screens.
 */
fun AppLanguage.t(en: String, bn: String): String = when (this) {
    AppLanguage.EN -> en
    AppLanguage.BN -> bn
}
