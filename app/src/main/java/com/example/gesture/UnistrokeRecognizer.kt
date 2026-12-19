package com.example.gesture

import java.security.MessageDigest
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import org.json.JSONArray
import org.json.JSONObject

data class GesturePoint(val x: Float, val y: Float)

/**
 * Lightweight $1 Unistroke Recognizer for custom secret letters/symbols/paths.
 * Scale-, position-, and resolution-invariant matching against a recorded template.
 */
object UnistrokeRecognizer {

  private const val RESAMPLE_COUNT = 48
  private const val SQUARE_SIZE = 250f
  private val DIAGONAL = hypot(SQUARE_SIZE, SQUARE_SIZE)
  private val HALF_DIAGONAL = 0.5f * DIAGONAL
  private const val ANGLE_RANGE = (45.0 * PI / 180.0).toFloat()
  private const val ANGLE_PRECISION = (2.0 * PI / 180.0).toFloat()
  private val PHI = (0.5 * (-1.0 + kotlin.math.sqrt(5.0))).toFloat()

  fun normalize(rawPoints: List<GesturePoint>): List<GesturePoint> {
    if (rawPoints.size < 4) return emptyList()
    val resampled = resample(rawPoints, RESAMPLE_COUNT)
    val angle = indicativeAngle(resampled)
    val rotated = rotateBy(resampled, -angle)
    val scaled = scaleTo(rotated, SQUARE_SIZE)
    return translateTo(scaled, GesturePoint(0f, 0f))
  }

  fun matchScore(candidateRaw: List<GesturePoint>, templateNormalized: List<GesturePoint>): Float {
    if (candidateRaw.size < 4 || templateNormalized.size < 4) return 0f
    val candidate = normalize(candidateRaw)
    if (candidate.isEmpty()) return 0f
    val distance = distanceAtBestAngle(candidate, templateNormalized, -ANGLE_RANGE, ANGLE_RANGE, ANGLE_PRECISION)
    return (1f - distance / HALF_DIAGONAL).coerceIn(0f, 1f)
  }

  fun serializePoints(points: List<GesturePoint>): String {
    val array = JSONArray()
    points.forEach { p ->
      array.put(
        JSONObject().apply {
          put("x", p.x.toDouble())
          put("y", p.y.toDouble())
        }
      )
    }
    return array.toString()
  }

  fun deserializePoints(json: String): List<GesturePoint> {
    if (json.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(json)
      buildList(array.length()) {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          add(GesturePoint(obj.getDouble("x").toFloat(), obj.getDouble("y").toFloat()))
        }
      }
    }.getOrDefault(emptyList())
  }

  fun hashPin(pin: String): String {
    val salted = "rapids_recovery_v1::$pin"
    val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
  }

  private fun resample(points: List<GesturePoint>, n: Int): List<GesturePoint> {
    val src = points.toMutableList()
    val totalLength = pathLength(src)
    if (totalLength <= 1e-4f) return src.take(n)
    val interval = totalLength / (n - 1)
    var accumulated = 0f
    val out = mutableListOf(src[0])
    var i = 1
    while (i < src.size) {
      val d = distance(src[i - 1], src[i])
      if (accumulated + d >= interval && d > 1e-4f) {
        val ratio = (interval - accumulated) / d
        val qx = src[i - 1].x + ratio * (src[i].x - src[i - 1].x)
        val qy = src[i - 1].y + ratio * (src[i].y - src[i - 1].y)
        val q = GesturePoint(qx, qy)
        out.add(q)
        src.add(i, q)
        accumulated = 0f
      } else {
        accumulated += d
      }
      i++
    }
    while (out.size < n) out.add(src.last())
    return out.take(n)
  }

  private fun pathLength(points: List<GesturePoint>): Float {
    var d = 0f
    for (i in 1 until points.size) d += distance(points[i - 1], points[i])
    return d
  }

  private fun indicativeAngle(points: List<GesturePoint>): Float {
    val c = centroid(points)
    return atan2(c.y - points[0].y, c.x - points[0].x)
  }

  private fun rotateBy(points: List<GesturePoint>, radians: Float): List<GesturePoint> {
    val c = centroid(points)
    val cosA = cos(radians)
    val sinA = sin(radians)
    return points.map { p ->
      val dx = p.x - c.x
      val dy = p.y - c.y
      GesturePoint(dx * cosA - dy * sinA + c.x, dx * sinA + dy * cosA + c.y)
    }
  }

  private fun scaleTo(points: List<GesturePoint>, size: Float): List<GesturePoint> {
    var minX = Float.MAX_VALUE
    var maxX = Float.MIN_VALUE
    var minY = Float.MAX_VALUE
    var maxY = Float.MIN_VALUE
    points.forEach { p ->
      minX = min(minX, p.x)
      maxX = max(maxX, p.x)
      minY = min(minY, p.y)
      maxY = max(maxY, p.y)
    }
    val w = max(1f, maxX - minX)
    val h = max(1f, maxY - minY)
    return points.map { p -> GesturePoint(p.x * (size / w), p.y * (size / h)) }
  }

  private fun translateTo(points: List<GesturePoint>, target: GesturePoint): List<GesturePoint> {
    val c = centroid(points)
    return points.map { p -> GesturePoint(p.x + target.x - c.x, p.y + target.y - c.y) }
  }

  private fun distanceAtBestAngle(
    points: List<GesturePoint>,
    template: List<GesturePoint>,
    aStart: Float,
    bStart: Float,
    threshold: Float,
  ): Float {
    var a = aStart
    var b = bStart
    var x1 = PHI * a + (1f - PHI) * b
    var f1 = pathDistance(rotateBy(points, x1), template)
    var x2 = (1f - PHI) * a + PHI * b
    var f2 = pathDistance(rotateBy(points, x2), template)
    while (kotlin.math.abs(b - a) > threshold) {
      if (f1 < f2) {
        b = x2
        x2 = x1
        f2 = f1
        x1 = PHI * a + (1f - PHI) * b
        f1 = pathDistance(rotateBy(points, x1), template)
      } else {
        a = x1
        x1 = x2
        f1 = f2
        x2 = (1f - PHI) * a + PHI * b
        f2 = pathDistance(rotateBy(points, x2), template)
      }
    }
    return min(f1, f2)
  }

  private fun pathDistance(a: List<GesturePoint>, b: List<GesturePoint>): Float {
    val count = min(a.size, b.size)
    if (count == 0) return Float.MAX_VALUE
    var sum = 0f
    for (i in 0 until count) sum += distance(a[i], b[i])
    return sum / count
  }

  private fun centroid(points: List<GesturePoint>): GesturePoint {
    var x = 0f
    var y = 0f
    points.forEach {
      x += it.x
      y += it.y
    }
    return GesturePoint(x / points.size, y / points.size)
  }

  private fun distance(a: GesturePoint, b: GesturePoint): Float = hypot(b.x - a.x, b.y - a.y)
}
