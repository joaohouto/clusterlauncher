package com.joaohouto.clusterlauncher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale

/**
 * Design tokens reutilizáveis do ClusterLauncher para padronização visual
 * (raios de borda, espessuras, alvos táteis veiculares, cores de switch e formatação).
 */
object ClusterTokens {
    // Raios de borda padronizados
    val RadiusCard = 16.dp
    val RadiusCardCompact = 14.dp
    val RadiusItem = 12.dp
    val RadiusButton = 16.dp
    val RadiusArt = 14.dp
    val RadiusChip = 8.dp

    val CardShape = RoundedCornerShape(RadiusCard)
    val CardCompactShape = RoundedCornerShape(RadiusCardCompact)
    val ItemShape = RoundedCornerShape(RadiusItem)
    val ButtonShape = RoundedCornerShape(RadiusButton)
    val ArtShape = RoundedCornerShape(RadiusArt)
    val ChipShape = RoundedCornerShape(RadiusChip)

    // Espessuras de borda padronizadas
    val BorderDefault = 1.dp
    val BorderActive = 1.5.dp
    val BorderStrong = 2.dp

    // Alvos de toque mínimos (veicular)
    val MinTouchTarget = 48.dp
    val DrivingTouchTarget = 56.dp

    // Tamanhos de ícone padronizados
    val IconSmall = 18.dp
    val IconMedium = 24.dp
    val IconLarge = 30.dp

    // Cores de status explícito
    val StatusConnectedGreen = Color(0xFF22C55E)
    val StatusDisconnectedGray = Color(0xFF7C8496)

    // Cores de switch em estado desligado com alto contraste sobre cards escuros
    val SwitchOffThumb = Color(0xFFD2D8E4)
    val SwitchOffTrack = Color(0xFF353B48)
    val SwitchOffBorder = Color(0xFF6E778A)

    /**
     * Formata duração em segundos:
     * - Abaixo de 60 minutos: MM:SS (ex.: 04:32)
     * - 60 minutos ou mais: H:MM:SS (ex.: 1:29:04)
     */
    fun formatMediaTime(totalSecs: Long, forceHours: Boolean = false): String {
        val safeSecs = totalSecs.coerceAtLeast(0L)
        val hours = safeSecs / 3600L
        val minutes = (safeSecs % 3600L) / 60L
        val seconds = safeSecs % 60L
        return if (hours > 0L || forceHours) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    /**
     * Identifica valores vazios ou genéricos de artista ("Artista Desconhecido", "<unknown>", etc.).
     */
    fun isUnknownArtist(artist: String?): Boolean {
        if (artist.isNullOrBlank()) return true
        val normalized = artist.trim().lowercase(Locale.ROOT)
        return normalized == "artista desconhecido" ||
            normalized == "unknown artist" ||
            normalized == "<unknown>" ||
            normalized == "unknown" ||
            normalized == "desconhecido"
    }

    /**
     * Identifica valores vazios ou genéricos de álbum.
     */
    fun isUnknownAlbum(album: String?): Boolean {
        if (album.isNullOrBlank()) return true
        val normalized = album.trim().lowercase(Locale.ROOT)
        return normalized == "álbum desconhecido" ||
            normalized == "album desconhecido" ||
            normalized == "unknown album" ||
            normalized == "<unknown>" ||
            normalized == "unknown"
    }

    /**
     * Retorna o artista válido ou um fallback discreto baseado no nome da pasta, ou null se indisponível.
     */
    fun resolveDisplayArtist(artist: String?, folderPath: String? = null): Pair<String?, Boolean> {
        if (!isUnknownArtist(artist)) {
            return artist!!.trim() to false
        }
        val folderName = folderPath
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { File(it).name }.getOrNull() }
            ?.takeIf { it.isNotBlank() && it != "Root" }
        return folderName to true
    }

    /**
     * Monta a linha de subtítulo "Artista • Álbum" evitando "Artista Desconhecido" e
     * deduplicando quando o fallback de pasta coincide com o nome do álbum (ex.: "Music • Music").
     */
    fun formatArtistAndAlbum(
        artist: String?,
        album: String?,
        folderPath: String? = null
    ): Pair<String, Boolean> {
        val (resolvedArtist, isArtistFallback) = resolveDisplayArtist(artist, folderPath)
        val validAlbum = album?.trim()?.takeIf { !isUnknownAlbum(it) }

        val text = when {
            !resolvedArtist.isNullOrBlank() && !validAlbum.isNullOrBlank() -> {
                if (resolvedArtist.equals(validAlbum, ignoreCase = true)) {
                    resolvedArtist
                } else {
                    "$resolvedArtist • $validAlbum"
                }
            }
            !resolvedArtist.isNullOrBlank() -> resolvedArtist
            !validAlbum.isNullOrBlank() -> validAlbum
            else -> ""
        }
        val isPureFallback = isArtistFallback && (validAlbum.isNullOrBlank() || resolvedArtist.equals(validAlbum, ignoreCase = true))
        return text to isPureFallback
    }
}

@Composable
fun clusterSwitchColors(accent: Color = LocalClusterAccent.current.primary): SwitchColors {
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = accent,
        checkedBorderColor = accent,
        uncheckedThumbColor = ClusterTokens.SwitchOffThumb,
        uncheckedTrackColor = ClusterTokens.SwitchOffTrack,
        uncheckedBorderColor = ClusterTokens.SwitchOffBorder
    )
}
