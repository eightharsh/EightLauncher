package com.eightharsh.eightharsh.core.theme.type

import androidx.compose.ui.text.font.FontVariation
import android.content.Context
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.eightharsh.eightharsh.core.theme.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

@Suppress("DiscouragedApi")
fun getFontFamily(context: Context, fontName: String): FontFamily {
    if (fontName == "Jost") {
        // Bundled, so eight's default font is there on the first frame, offline and without Google services.
        // One variable file supplies every weight the app uses, instead of faking bold.
        return FontFamily(
            listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
                androidx.compose.ui.text.font.Font(
                    R.font.jost,
                    weight = weight,
                    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
                )
            }
        )
    }
    if (fontName == "Atkinson Hyperlegible") {
        return FontFamily(
            androidx.compose.ui.text.font.Font(R.font.atkinson_hyperlegible, FontWeight.Normal),
            androidx.compose.ui.text.font.Font(R.font.atkinson_hyperlegible_bold, FontWeight.Bold)
        )
    }
    val resourceId = context.resources.getIdentifier(
        fontName.lowercase().replace(" ", "_"),
        "font",
        context.packageName
    )

    return if (resourceId != 0) {
        FontFamily(androidx.compose.ui.text.font.Font(resourceId))
    } else FontFamily(
        Font(
            googleFont = GoogleFont(fontName),
            fontProvider = provider
        )
    )
}
