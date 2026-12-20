package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.ui.components.FixoraAmbientCanvas
import com.example.ui.components.FixoraLogoWordmark
import com.example.ui.components.FixoraPrimaryButton
import com.example.ui.components.GlowingTagChip
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PremiumWhite
import com.example.ui.theme.PureWhiteInk
import com.example.ui.theme.PurpleAccent
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingSlide(
    val badge: String,
    val title: String,
    val subtitle: String,
    val drawableRes: Int,
    val accent: Color
)

private val onboardingSlides = listOf(
    OnboardingSlide(
        badge = "LASER OLED LAB",
        title = "Broken Screen?\nWe've Got You.",
        subtitle = "Genuine LTPO OLED panels restored with True Tone calibration and zero dead-pixel warranty.",
        drawableRes = R.drawable.img_light_screen_1797748968442,
        accent = NeonCyan
    ),
    OnboardingSlide(
        badge = "DOORSTEP VAN",
        title = "Expert Repair At\nYour Doorstep.",
        subtitle = "Certified Level-4 technicians arrive with cleanroom tools and complete most fixes in 45 minutes.",
        drawableRes = R.drawable.img_light_tech_clean_1797748998961,
        accent = ElectricBlue
    ),
    OnboardingSlide(
        badge = "VAULT DELIVERY",
        title = "Fast, Safe &\nReliable Repairs.",
        subtitle = "Sealed shock-proof return vaults, live tracking telemetry, and up to 12-month digital coverage.",
        drawableRes = R.drawable.img_light_delivery_1797748967661,
        accent = PurpleAccent
    )
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingSlides.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingSlides.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBlack)
    ) {
        FixoraAmbientCanvas(glowIntensity = 0.9f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(vertical = 16.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FixoraLogoWordmark(compact = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onFinish)
                        .testTag("onboarding_skip_button")
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.titleSmall.copy(color = MistText)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val slide = onboardingSlides[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp)
                        .graphicsLayer {
                            val scale = lerp(0.90f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(0.55f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                        },
                    horizontalAlignment = Alignment.Start
                ) {
                    // Bright Ceramic 3D Studio Render Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .shadow(
                                elevation = 18.dp,
                                shape = RoundedCornerShape(32.dp),
                                ambientColor = Color(0xFFA0B8E0).copy(alpha = 0.45f),
                                spotColor = slide.accent.copy(alpha = 0.2f)
                            )
                            .clip(RoundedCornerShape(32.dp))
                            .background(PureWhiteInk)
                            .border(
                                width = 1.dp,
                                color = GlassBorder,
                                shape = RoundedCornerShape(32.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = slide.drawableRes),
                            contentDescription = slide.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )
                        GlowingTagChip(
                            label = slide.badge,
                            accent = slide.accent,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = PremiumWhite,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyLarge.copy(color = MistText),
                        maxLines = 3
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingSlides.size) { index ->
                        val active = pagerState.currentPage == index
                        val width by animateDpAsState(
                            targetValue = if (active) 32.dp else 10.dp,
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
                            label = "dot_w_$index"
                        )
                        Box(
                            modifier = Modifier
                                .width(width)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(ElectricBlue, NeonCyan))
                                    else Brush.horizontalGradient(listOf(Color(0xFFD5E1F2), Color(0xFFD5E1F2)))
                                )
                        )
                    }
                }

                FixoraPrimaryButton(
                    text = if (isLastPage) "Get Started" else "Next",
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    testTag = if (isLastPage) "onboarding_start_button" else "onboarding_next_button",
                    modifier = Modifier.width(176.dp)
                )
            }
        }
    }
}
