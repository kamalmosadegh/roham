package io.github.nanomuse.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.openminis.app.R

/**
 * Vazirmatn — bundled TTF, the UI face when the app runs in Persian.
 * SIL Open Font License 1.1; the license text ships in
 * `assets/nanomuse/licenses/Vazirmatn-OFL.txt` and is noted in
 * THIRD_PARTY_NOTICES.md. Vazirmatn v33.003, from
 * https://github.com/rastikerdar/vazirmatn.
 *
 * Four static weights cover every weight museTypography() uses: Normal
 * (body), Medium (labels, titleSmall), SemiBold (titles, display) and Bold
 * (reserved; the scale never asks for it today, but a FontFamily without
 * its Bold falls back to synthetic bolding). Glyphs Vazirmatn does not
 * carry (Chinese, emoji) fall through to the system face per glyph, the
 * same way the default face behaves; its Latin glyphs cover model names,
 * URLs and code-ish text in Persian UI.
 *
 * Applied only when the current locale is Persian (see Theme.kt): other
 * locales keep the device default, as the theme comment there requires.
 */
val VazirmatnFontFamily: FontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)
