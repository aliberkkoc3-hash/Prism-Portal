package com.prismcrew.prismPortal.ui.profile

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcrew.prismPortal.ui.PrismTheme

@Composable
fun ProfileEditCard(
    avatarBitmap: Bitmap?,
    followersCount: Int,
    followingCount: Int,
    engineCode: String,
    usernameInput: String,
    onUsernameChange: (String) -> Unit,
    bioInput: String,
    onBioChange: (String) -> Unit,
    isSaving: Boolean,
    onPickAvatar: () -> Unit,
    onSaveProfile: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PrismTheme.CardDark.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, PrismTheme.CardBorderGradient)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(PrismTheme.PrismGradient)
                    .border(2.dp, PrismTheme.AccentCyan, CircleShape)
                    .clickable { onPickAvatar() },
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Profil Fotoğrafı",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = usernameInput.take(1).uppercase(),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PrismTheme.CardDark)
                        .border(1.dp, PrismTheme.AccentCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Fotoğraf Değiştir",
                        tint = PrismTheme.AccentCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Fotoğraf değiştirmek için dokun",
                fontSize = 11.sp,
                color = PrismTheme.AccentCyan
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B0E1A))
                    .border(1.dp, PrismTheme.BorderGlow, RoundedCornerShape(14.dp))
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$followersCount",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrismTheme.AccentCyan
                    )
                    Text(text = "Takipçi", fontSize = 11.sp, color = PrismTheme.TextMuted)
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(PrismTheme.BorderDark)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$followingCount",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrismTheme.AccentPink
                    )
                    Text(text = "Takip Edilen", fontSize = 11.sp, color = PrismTheme.TextMuted)
                }
            }
                        Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0E1324))
                    .border(1.dp, PrismTheme.AccentCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable(enabled = engineCode.isNotBlank()) {
                        clipboard.setText(AnnotatedString(engineCode))
                        Toast.makeText(context, "Engine Code kopyalandı: $engineCode", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = "Engine Code",
                        tint = PrismTheme.AccentCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Prism Engine Giriş Kodun",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = PrismTheme.TextMuted
                        )
                        Text(
                            text = engineCode.ifBlank { "Yükleniyor..." },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            color = PrismTheme.AccentCyan
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Kopyala",
                    tint = PrismTheme.AccentPink,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = usernameInput,
                onValueChange = onUsernameChange,
                label = { Text("Kullanıcı Adı") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = PrismTheme.PrimaryPurple) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = bioInput,
                onValueChange = { if (it.length <= 140) onBioChange(it) },
                label = { Text("Biyografi (Maks. 140 karakter)") },
                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = PrismTheme.AccentCyan) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSaveProfile,
                enabled = !isSaving,
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrismTheme.ButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Profili Kaydet", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
