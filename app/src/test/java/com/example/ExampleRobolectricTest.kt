package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FallbackCatalog
import com.example.ui.DzittonUiState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Dzitton", appName)
  }

  @Test
  fun `fallback catalog contains 69 wilayas and shipping zones`() {
    val state = DzittonUiState(
      siteContent = FallbackCatalog.defaultSiteContent(),
      cartQuantities = mapOf("45" to 2), // 2 * 1000 = 2000 DZD
    )
    assertEquals(69, state.siteContent.wilayas.size)
    assertEquals(400, state.shippingCostFor("16")) // Algiers (Zone A)
    assertEquals(600, state.shippingCostFor("31")) // Oran (Zone N)
    assertEquals(800, state.shippingCostFor("19")) // Setif (Zone H)
    assertEquals(1200, state.shippingCostFor("11")) // Tamanrasset (Zone S)
  }

  @Test
  fun `free shipping applies at 10000 DZD or more`() {
    val state = DzittonUiState(
      siteContent = FallbackCatalog.defaultSiteContent(),
      cartQuantities = mapOf("47" to 3), // 3 * 4500 = 13500 DZD
    )
    assertEquals(0, state.shippingCostFor("11"))
  }
}
