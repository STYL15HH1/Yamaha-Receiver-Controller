package com.styl15hh1.rn301controller
import com.styl15hh1.rn301controller.ui.*
import com.styl15hh1.rn301controller.data.settings.*
import org.junit.Assert.*
import org.junit.Test

class M1PolicyTest {
 @Test fun boundariesAndPreferences() {
  for ((w,c) in listOf(599f to WindowWidth.COMPACT,600f to WindowWidth.MEDIUM,839f to WindowWidth.MEDIUM,840f to WindowWidth.EXPANDED)) {
   assertEquals(c,AdaptiveLayoutPolicy.widthClass(w))
   for (f in listOf(1f,1.3f,2f)) {
    assertFalse(AdaptiveLayoutPolicy.supporting(w,800f,f,DisplayLayout.PHONE))
    assertEquals(w>=maxOf(840f,720*f),AdaptiveLayoutPolicy.supporting(w,800f,f,DisplayLayout.AUTOMATIC))
    assertEquals(w>=maxOf(720f,720*f),AdaptiveLayoutPolicy.supporting(w,800f,f,DisplayLayout.TABLET))
   }
  }
 }
 @Test fun shortHeightAndForcedTabletFallback() {
  assertFalse(AdaptiveLayoutPolicy.supporting(1200f,239f,1f,DisplayLayout.TABLET))
  assertTrue(AdaptiveLayoutPolicy.supporting(1200f,300f,1.3f,DisplayLayout.AUTOMATIC))
  assertFalse(AdaptiveLayoutPolicy.supporting(599f,900f,1f,DisplayLayout.TABLET))
 }
 @Test fun preferencesPersistAndDefaultsPreserveOldBehavior() {
  val store=MemorySettingsStore();val settings=AppSettings(store)
  assertEquals(DisplayLayout.AUTOMATIC,settings.state.value.displayLayout);assertFalse(settings.state.value.keepScreenOn)
  for (mode in DisplayLayout.entries) {settings.displayLayout(mode);assertEquals(mode,AppSettings(store).state.value.displayLayout)}
  settings.keepScreenOn(true);assertTrue(AppSettings(store).state.value.keepScreenOn)
  settings.keepScreenOn(false);assertFalse(AppSettings(store).state.value.keepScreenOn)
  store.write("display_layout","invalid");assertEquals(DisplayLayout.AUTOMATIC,AppSettings(store).state.value.displayLayout)
 }
}
