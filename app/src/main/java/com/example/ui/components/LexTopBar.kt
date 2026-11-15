package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.legal.OfficialLegalSources
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeSilverBright
import com.example.ui.theme.ChromeSilverMuted
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.NavyDarkSurface
import com.example.ui.theme.NavySurfaceContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexTopBar(
    sectionTitle: String = "Inicio",
    onMenuClick: (() -> Unit)? = null,
    onInfoClick: () -> Unit,
    onHomeClick: (() -> Unit)? = null,
    onChatClick: (() -> Unit)? = null,
    onHistoryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier
            .testTag("lex_top_bar")
            .border(0.5.dp, ChromeBorder, RoundedCornerShape(0.dp)),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyDarkSurface,
            titleContentColor = ChromeSilverBright,
            actionIconContentColor = ChromeSilverBright,
            navigationIconContentColor = ChromeSilverBright
        ),
        navigationIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onMenuClick != null) {
                    IconButton(onClick = onMenuClick, modifier = Modifier.testTag("btn_open_drawer")) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú de navegación LEX IA",
                            tint = GoldAccent
                        )
                    }
                }
                if (onHomeClick != null) {
                    IconButton(onClick = onHomeClick, modifier = Modifier.testTag("btn_top_home")) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Volver a Inicio",
                            tint = ChromeSilverBright
                        )
                    }
                }
            }
        },
        title = {
            Column(modifier = Modifier.padding(start = 2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LEX IA",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp,
                        color = ChromeSilverBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = NavySurfaceContainer,
                        modifier = Modifier.border(0.5.dp, GoldAccent, RoundedCornerShape(4.dp))
                    ) {
                        Text(
                            text = sectionTitle,
                            color = GoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${OfficialLegalSources.PLATFORM_DOMAIN} • Legislación PY",
                    fontSize = 10.sp,
                    color = ChromeSilverMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            if (onHistoryClick != null) {
                IconButton(onClick = onHistoryClick, modifier = Modifier.testTag("btn_top_history")) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Historial de Cálculos",
                        tint = ChromeSilverBright
                    )
                }
            }

            if (onChatClick != null) {
                IconButton(onClick = onChatClick, modifier = Modifier.testTag("btn_top_chat")) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Abrir Lexia IA",
                        tint = GoldAccent
                    )
                }
            }

            IconButton(
                onClick = onInfoClick,
                modifier = Modifier.testTag("btn_info_dialog")
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Información del Ecosistema",
                    tint = ChromeSilverBright
                )
            }
        }
    )
}
