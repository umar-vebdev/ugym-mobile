package com.example.ui.components

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, UTF-8, ECC Level M, Versions 1..10).
 * Produces genuinely scannable QR matrices with zero external dependencies.
 */
object QrCodeEncoder {
  class QrMatrix(val size: Int, val modules: Array<BooleanArray>) {
    operator fun get(row: Int, col: Int): Boolean = modules[row][col]
  }

  private data class VersionSpec(
    val version: Int,
    val totalDataCodewords: Int,
    val ecPerBlock: Int,
    val g1Blocks: Int,
    val g1Data: Int,
    val g2Blocks: Int,
    val g2Data: Int,
    val alignmentCenters: IntArray,
  ) {
    val size: Int get() = 17 + version * 4
    val byteCountBits: Int get() = if (version <= 9) 8 else 16
    val maxBytes: Int get() = (totalDataCodewords * 8 - 4 - byteCountBits) / 8
  }

  private val VERSION_SPECS_M =
    listOf(
      VersionSpec(1, 16, 10, 1, 16, 0, 0, intArrayOf()),
      VersionSpec(2, 28, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
      VersionSpec(3, 44, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
      VersionSpec(4, 64, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
      VersionSpec(5, 86, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
      VersionSpec(6, 108, 16, 4, 27, 0, 0, intArrayOf(6, 34)),
      VersionSpec(7, 124, 18, 4, 31, 0, 0, intArrayOf(6, 22, 38)),
      VersionSpec(8, 154, 22, 2, 38, 2, 39, intArrayOf(6, 24, 42)),
      VersionSpec(9, 182, 22, 3, 36, 2, 37, intArrayOf(6, 26, 46)),
      VersionSpec(10, 216, 26, 4, 43, 1, 44, intArrayOf(6, 28, 50)),
    )

  // GF(256) with primitive polynomial x^8 + x^4 + x^3 + x^2 + 1 (0x11D)
  private val gfExp = IntArray(512)
  private val gfLog = IntArray(256)

  init {
    var x = 1
    for (i in 0 until 255) {
      gfExp[i] = x
      gfLog[x] = i
      x = x shl 1
      if (x and 0x100 != 0) x = x xor 0x11D
    }
    for (i in 255 until 512) {
      gfExp[i] = gfExp[i - 255]
    }
  }

  private fun gfMul(a: Int, b: Int): Int = if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]

  private fun rsGeneratorPoly(degree: Int): IntArray {
    var result = intArrayOf(1)
    for (i in 0 until degree) {
      val next = IntArray(result.size + 1)
      val factor = gfExp[i]
      for (j in result.indices) {
        next[j] = next[j] xor result[j]
        next[j + 1] = next[j + 1] xor gfMul(result[j], factor)
      }
      result = next
    }
    return result
  }

  private fun rsComputeRemainder(data: IntArray, degree: Int): IntArray {
    val gen = rsGeneratorPoly(degree)
    val result = IntArray(degree)
    for (b in data) {
      val factor = b xor result[0]
      System.arraycopy(result, 1, result, 0, degree - 1)
      result[degree - 1] = 0
      if (factor != 0) {
        for (i in 0 until degree) {
          result[i] = result[i] xor gfMul(gen[i + 1], factor)
        }
      }
    }
    return result
  }

  private fun encodeDataCodewords(bytes: ByteArray, spec: VersionSpec): IntArray {
    val totalBits = spec.totalDataCodewords * 8
    val bits = BooleanArray(totalBits)
    var pos = 0

    fun appendBits(value: Int, count: Int) {
      for (i in count - 1 downTo 0) {
        if (pos < totalBits) {
          bits[pos++] = ((value ushr i) and 1) != 0
        }
      }
    }

    // Mode indicator: Byte = 0100
    appendBits(0b0100, 4)
    // Character count indicator
    appendBits(bytes.size, spec.byteCountBits)
    // Data bytes
    for (b in bytes) {
      appendBits(b.toInt() and 0xFF, 8)
    }
    // Terminator (up to 4 zeros)
    val terminator = minOf(4, totalBits - pos)
    appendBits(0, terminator)
    // Align to byte boundary
    while (pos % 8 != 0 && pos < totalBits) {
      bits[pos++] = false
    }
    // Pad bytes 0xEC, 0x11
    val padBytes = intArrayOf(0xEC, 0x11)
    var padIdx = 0
    while (pos < totalBits) {
      appendBits(padBytes[padIdx % 2], 8)
      padIdx++
    }

    return IntArray(spec.totalDataCodewords) { i ->
      var v = 0
      for (b in 0 until 8) {
        v = (v shl 1) or (if (bits[i * 8 + b]) 1 else 0)
      }
      v
    }
  }

  private fun interleaveWithEc(dataCodewords: IntArray, spec: VersionSpec): IntArray {
    val blocksData = ArrayList<IntArray>()
    val blocksEc = ArrayList<IntArray>()
    var offset = 0

    repeat(spec.g1Blocks) {
      val block = dataCodewords.copyOfRange(offset, offset + spec.g1Data)
      offset += spec.g1Data
      blocksData.add(block)
      blocksEc.add(rsComputeRemainder(block, spec.ecPerBlock))
    }
    repeat(spec.g2Blocks) {
      val block = dataCodewords.copyOfRange(offset, offset + spec.g2Data)
      offset += spec.g2Data
      blocksData.add(block)
      blocksEc.add(rsComputeRemainder(block, spec.ecPerBlock))
    }

    val out = ArrayList<Int>()
    val maxDataLen = maxOf(spec.g1Data, spec.g2Data)
    for (i in 0 until maxDataLen) {
      for (blk in blocksData) {
        if (i < blk.size) out.add(blk[i])
      }
    }
    for (i in 0 until spec.ecPerBlock) {
      for (ec in blocksEc) {
        out.add(ec[i])
      }
    }
    return out.toIntArray()
  }

  private fun formatInfoBits(mask: Int): Int {
    // ECC Level M = 00
    val data = (0b00 shl 3) or (mask and 0b111)
    var rem = data shl 10
    for (i in 14 downTo 10) {
      if ((rem ushr i) and 1 != 0) {
        rem = rem xor (0x537 shl (i - 10))
      }
    }
    return ((data shl 10) or rem) xor 0x5412
  }

  private fun versionInfoBits(version: Int): Int {
    var rem = version shl 12
    for (i in 17 downTo 12) {
      if ((rem ushr i) and 1 != 0) {
        rem = rem xor (0x1F25 shl (i - 12))
      }
    }
    return (version shl 12) or rem
  }

  private fun buildMatrix(spec: VersionSpec, codewords: IntArray, mask: Int): Array<BooleanArray> {
    val size = spec.size
    val modules = Array(size) { BooleanArray(size) }
    val isFunction = Array(size) { BooleanArray(size) }

    fun setFunction(r: Int, c: Int, dark: Boolean) {
      if (r in 0 until size && c in 0 until size) {
        modules[r][c] = dark
        isFunction[r][c] = true
      }
    }

    fun drawFinder(top: Int, left: Int) {
      for (dy in -1..7) {
        for (dx in -1..7) {
          val r = top + dy
          val c = left + dx
          if (r !in 0 until size || c !in 0 until size) continue
          val dark =
            (dx in 0..6 && dy in 0..6) &&
              (dx == 0 || dx == 6 || dy == 0 || dy == 6 || (dx in 2..4 && dy in 2..4))
          setFunction(r, c, dark)
        }
      }
    }

    drawFinder(0, 0)
    drawFinder(0, size - 7)
    drawFinder(size - 7, 0)

    // Timing patterns
    for (i in 8 until size - 8) {
      setFunction(6, i, i % 2 == 0)
      setFunction(i, 6, i % 2 == 0)
    }

    // Alignment patterns
    val centers = spec.alignmentCenters
    for (cy in centers) {
      for (cx in centers) {
        if (isFunction[cy][cx]) continue
        for (dy in -2..2) {
          for (dx in -2..2) {
            val dark = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy)) != 1
            setFunction(cy + dy, cx + dx, dark)
          }
        }
      }
    }

    // Reserve format info areas & dark module
    for (i in 0..8) {
      if (i != 6) {
        setFunction(8, i, false)
        setFunction(i, 8, false)
      }
    }
    for (i in 0..7) {
      setFunction(8, size - 1 - i, false)
      setFunction(size - 1 - i, 8, false)
    }
    setFunction(4 * spec.version + 9, 8, true)

    // Version info (V7+)
    if (spec.version >= 7) {
      val vBits = versionInfoBits(spec.version)
      for (i in 0 until 18) {
        val bit = ((vBits ushr i) and 1) != 0
        val a = size - 11 + i % 3
        val b = i / 3
        setFunction(a, b, bit)
        setFunction(b, a, bit)
      }
    }

    // Place data bits in zigzag
    val totalBits = codewords.size * 8
    var bitIdx = 0
    var right = size - 1
    var upward = true
    while (right >= 1) {
      if (right == 6) right--
      for (vert in 0 until size) {
        val r = if (upward) size - 1 - vert else vert
        for (j in 0..1) {
          val c = right - j
          if (!isFunction[r][c]) {
            val rawBit =
              if (bitIdx < totalBits) {
                ((codewords[bitIdx / 8] ushr (7 - (bitIdx % 8))) and 1) != 0
              } else {
                false
              }
            bitIdx++
            val invert =
              when (mask) {
                0 -> (r + c) % 2 == 0
                1 -> r % 2 == 0
                2 -> c % 3 == 0
                3 -> (r + c) % 3 == 0
                4 -> ((r / 2) + (c / 3)) % 2 == 0
                5 -> (r * c) % 2 + (r * c) % 3 == 0
                6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
                7 -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
                else -> false
              }
            modules[r][c] = rawBit xor invert
          }
        }
      }
      right -= 2
      upward = !upward
    }

    // Draw format info bits
    val fmt = formatInfoBits(mask)
    for (i in 0..5) setFunction(8, i, ((fmt ushr i) and 1) != 0)
    setFunction(8, 7, ((fmt ushr 6) and 1) != 0)
    setFunction(8, 8, ((fmt ushr 7) and 1) != 0)
    setFunction(7, 8, ((fmt ushr 8) and 1) != 0)
    for (i in 9..14) setFunction(14 - i, 8, ((fmt ushr i) and 1) != 0)

    for (i in 0..7) setFunction(size - 1 - i, 8, ((fmt ushr i) and 1) != 0)
    for (i in 8..14) setFunction(8, size - 15 + i, ((fmt ushr i) and 1) != 0)

    return modules
  }

  private fun penaltyScore(m: Array<BooleanArray>): Int {
    val n = m.size
    var score = 0

    // Rule 1: 5+ same color in a row/col
    for (r in 0 until n) {
      var run = 1
      for (c in 1 until n) {
        if (m[r][c] == m[r][c - 1]) {
          run++
          if (run == 5) score += 3 else if (run > 5) score += 1
        } else run = 1
      }
    }
    for (c in 0 until n) {
      var run = 1
      for (r in 1 until n) {
        if (m[r][c] == m[r - 1][c]) {
          run++
          if (run == 5) score += 3 else if (run > 5) score += 1
        } else run = 1
      }
    }

    // Rule 2: 2x2 blocks
    for (r in 0 until n - 1) {
      for (c in 0 until n - 1) {
        val v = m[r][c]
        if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) {
          score += 3
        }
      }
    }

    // Rule 4: Balance of dark modules
    var dark = 0
    for (r in 0 until n) for (c in 0 until n) if (m[r][c]) dark++
    val k = kotlin.math.abs(dark * 20 - n * n * 10) / (n * n)
    score += k * 10

    return score
  }

  fun encode(content: String): QrMatrix {
    val bytes = content.toByteArray(Charsets.UTF_8)
    val spec = VERSION_SPECS_M.firstOrNull { bytes.size <= it.maxBytes } ?: VERSION_SPECS_M.last()
    val safeBytes = if (bytes.size <= spec.maxBytes) bytes else bytes.copyOfRange(0, spec.maxBytes)
    val dataCodewords = encodeDataCodewords(safeBytes, spec)
    val interleaved = interleaveWithEc(dataCodewords, spec)

    var bestMask = 0
    var bestScore = Int.MAX_VALUE
    var bestModules: Array<BooleanArray>? = null
    for (mask in 0..7) {
      val m = buildMatrix(spec, interleaved, mask)
      val s = penaltyScore(m)
      if (s < bestScore) {
        bestScore = s
        bestMask = mask
        bestModules = m
      }
    }
    return QrMatrix(spec.size, bestModules ?: buildMatrix(spec, interleaved, bestMask))
  }
}

