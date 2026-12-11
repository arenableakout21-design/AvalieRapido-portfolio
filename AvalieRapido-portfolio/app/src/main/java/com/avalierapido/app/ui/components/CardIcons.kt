package com.avalierapido.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import com.avalierapido.app.model.CardIcon

fun CardIcon.toVector(): ImageVector = when (this) {
    CardIcon.STAR -> Icons.Rounded.Star
    CardIcon.WHATSAPP -> Icons.AutoMirrored.Rounded.Chat
    CardIcon.INSTAGRAM -> Icons.Rounded.CameraAlt
    CardIcon.WEBSITE -> Icons.Rounded.Language
    CardIcon.PIX -> Icons.Rounded.Payments
    CardIcon.STORE -> Icons.Rounded.Storefront
    CardIcon.CONTACT -> Icons.Rounded.ContactPage
    CardIcon.LINK -> Icons.Rounded.Link
}
