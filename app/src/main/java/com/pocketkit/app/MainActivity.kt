package com.pocketkit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pocketkit.app.model.UtilityTool
import com.pocketkit.app.ui.screens.BubbleLevelScreen
import com.pocketkit.app.ui.screens.ColorPreviewerScreen
import com.pocketkit.app.ui.screens.CompassScreen
import com.pocketkit.app.ui.screens.CurrencyScreen
import com.pocketkit.app.ui.screens.DateDiffScreen
import com.pocketkit.app.ui.screens.DecibelMeterScreen
import com.pocketkit.app.ui.screens.FlashlightScreen
import com.pocketkit.app.ui.screens.HexBinaryTextScreen
import com.pocketkit.app.ui.screens.HomeScreen
import com.pocketkit.app.ui.screens.LatLongScreen
import com.pocketkit.app.ui.screens.PasswordGenScreen
import com.pocketkit.app.ui.screens.PercentageScreen
import com.pocketkit.app.ui.screens.TextCounterScreen
import com.pocketkit.app.ui.screens.TimeConverterScreen
import com.pocketkit.app.ui.screens.TipCalculatorScreen
import com.pocketkit.app.ui.screens.UnitConverterScreen
import com.pocketkit.app.ui.theme.PocketKitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketKitTheme {
                PocketKitApp()
            }
        }
    }
}

@Composable
fun PocketKitApp() {
    val navController = rememberNavController()
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onToolSelected = { tool ->
                navController.navigate(tool.route)
            })
        }
        composable(UtilityTool.UNIT_CONVERTER.route) { UnitConverterScreen(onBack = goBack) }
        composable(UtilityTool.CURRENCY.route) { CurrencyScreen(onBack = goBack) }
        composable(UtilityTool.COMPASS.route) { CompassScreen(onBack = goBack) }
        composable(UtilityTool.LAT_LONG.route) { LatLongScreen(onBack = goBack) }
        composable(UtilityTool.DATE_DIFF.route) { DateDiffScreen(onBack = goBack) }
        composable(UtilityTool.TIME_CONVERTER.route) { TimeConverterScreen(onBack = goBack) }
        composable(UtilityTool.COLOR_PREVIEWER.route) { ColorPreviewerScreen(onBack = goBack) }
        composable(UtilityTool.HEX_BINARY_TEXT.route) { HexBinaryTextScreen(onBack = goBack) }
        composable(UtilityTool.DECIBEL_METER.route) { DecibelMeterScreen(onBack = goBack) }
        composable(UtilityTool.TIP_CALCULATOR.route) { TipCalculatorScreen(onBack = goBack) }
        composable(UtilityTool.BUBBLE_LEVEL.route) { BubbleLevelScreen(onBack = goBack) }
        composable(UtilityTool.PASSWORD_GEN.route) { PasswordGenScreen(onBack = goBack) }
        composable(UtilityTool.FLASHLIGHT.route) { FlashlightScreen(onBack = goBack) }
        composable(UtilityTool.PERCENTAGE.route) { PercentageScreen(onBack = goBack) }
        composable(UtilityTool.TEXT_COUNTER.route) { TextCounterScreen(onBack = goBack) }
    }
}
