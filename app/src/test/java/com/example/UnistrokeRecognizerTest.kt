package com.example

import com.example.gesture.GesturePoint
import com.example.gesture.UnistrokeRecognizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UnistrokeRecognizerTest {

  private fun makeLShape(scale: Float = 1f, offsetX: Float = 0f, offsetY: Float = 0f): List<GesturePoint> {
    val pts = mutableListOf<GesturePoint>()
    for (i in 0..15) pts += GesturePoint(offsetX, offsetY + i * 10f * scale)
    for (i in 1..15) pts += GesturePoint(offsetX + i * 10f * scale, offsetY + 150f * scale)
    return pts
  }

  private fun makeCircle(radius: Float = 80f): List<GesturePoint> {
    return (0..32).map { i ->
      val angle = (2.0 * Math.PI * i) / 32.0
      GesturePoint((Math.cos(angle) * radius).toFloat(), (Math.sin(angle) * radius).toFloat())
    }
  }

  @Test
  fun similarShapesMatchWithScaleAndTranslationInvariance() {
    val template = UnistrokeRecognizer.normalize(makeLShape(scale = 1f, offsetX = 0f, offsetY = 0f))
    val candidate = makeLShape(scale = 2.4f, offsetX = 140f, offsetY = 220f)
    val score = UnistrokeRecognizer.matchScore(candidate, template)
    assertTrue("Expected high match score >= 0.85, got $score", score >= 0.85f)
  }

  @Test
  fun distinctShapesDoNotMatch() {
    val template = UnistrokeRecognizer.normalize(makeLShape())
    val circleCandidate = makeCircle()
    val score = UnistrokeRecognizer.matchScore(circleCandidate, template)
    assertTrue("Expected low match score < 0.72, got $score", score < 0.72f)
  }

  @Test
  fun pointSerializationRoundTripPreservesCount() {
    val normalized = UnistrokeRecognizer.normalize(makeLShape())
    val json = UnistrokeRecognizer.serializePoints(normalized)
    val restored = UnistrokeRecognizer.deserializePoints(json)
    assertEquals(normalized.size, restored.size)
  }

  @Test
  fun pinHashingIsDeterministicAndUnique() {
    assertEquals(UnistrokeRecognizer.hashPin("4829"), UnistrokeRecognizer.hashPin("4829"))
    assertNotEquals(UnistrokeRecognizer.hashPin("4829"), UnistrokeRecognizer.hashPin("1234"))
  }
}
