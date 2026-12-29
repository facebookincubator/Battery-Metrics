/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.metrics.disk

import com.facebook.battery.metrics.core.SystemMetricsCollectorTest
import java.io.File
import java.io.FileOutputStream
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DiskMetricsCollectorTest : SystemMetricsCollectorTest<DiskMetrics, DiskMetricsCollector>() {

  @JvmField var folder: TemporaryFolder = TemporaryFolder()

  @Before
  fun setUp() {
    folder.create()
  }

  @Test
  fun testBrokenFile() {
    val collector =
        DiskMetricsCollectorWithProcFile()
            .setPath(createFile("I am a weird android"), createFile("manufacturer"))

    val snapshot = DiskMetrics()
    assertThat(collector.getSnapshot(snapshot)).isFalse
  }

  @Test
  fun testDefaultDisabled() {
    val collector = DiskMetricsCollector()
    val snapshot = DiskMetrics()
    assertThat(collector.getSnapshot(snapshot)).isFalse
    assertThat(snapshot.rcharBytes).isEqualTo(0)
    assertThat(snapshot.wcharBytes).isEqualTo(0)
  }

  @Test
  fun testRealProcfile() {
    val io =
        """
        rchar: 100
        wchar: 101
        syscr: 1000
        syscw: 1001
        read_bytes: 500
        write_bytes: 501
        cancelled_write_bytes: 10

        """
            .trimIndent()

    val stat =
        "1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39 40 41 42 43 44 45 46"

    val collector = DiskMetricsCollectorWithProcFile().setPath(createFile(io), createFile(stat))

    val snapshot = DiskMetrics()
    assertThat(collector.getSnapshot(snapshot)).isTrue

    assertThat(snapshot.rcharBytes).isEqualTo(100)
    assertThat(snapshot.wcharBytes).isEqualTo(101)
    assertThat(snapshot.syscrCount).isEqualTo(1_000)
    assertThat(snapshot.syscwCount).isEqualTo(1_001)
    assertThat(snapshot.readBytes).isEqualTo(500)
    assertThat(snapshot.writeBytes).isEqualTo(501)
    assertThat(snapshot.cancelledWriteBytes).isEqualTo(10)
    assertThat(snapshot.majorFaults).isEqualTo(12)
    assertThat(snapshot.blkIoTicks).isEqualTo(42)
  }

  @Test
  fun testRealProcfileRepeat() {
    val io =
        """
        rchar: 100
        wchar: 101
        syscr: 1000
        syscw: 1001
        read_bytes: 500
        write_bytes: 501
        cancelled_write_bytes: 10

        """
            .trimIndent()

    val stat =
        "1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39 40 41 42 43 44 45 46"

    val collector = DiskMetricsCollectorWithProcFile().setPath(createFile(io), createFile(stat))

    val snapshot = DiskMetrics()
    assertThat(collector.getSnapshot(snapshot)).isTrue
    assertThat(collector.getSnapshot(snapshot)).isTrue
    assertThat(collector.getSnapshot(snapshot)).isTrue

    assertThat(snapshot.rcharBytes).isEqualTo(100)
    assertThat(snapshot.wcharBytes).isEqualTo(101)
    assertThat(snapshot.syscrCount).isEqualTo(1_000)
    assertThat(snapshot.syscwCount).isEqualTo(1_001)
    assertThat(snapshot.readBytes).isEqualTo(500)
    assertThat(snapshot.writeBytes).isEqualTo(501)
    assertThat(snapshot.cancelledWriteBytes).isEqualTo(10)
    assertThat(snapshot.majorFaults).isEqualTo(12)
    assertThat(snapshot.blkIoTicks).isEqualTo(42)
  }

  @Test
  fun testRealProcfileWithNegative() {
    val io =
        """
        rchar: 100
        wchar: 101
        syscr: 1000
        syscw: 1001
        read_bytes: 500
        write_bytes: 501
        cancelled_write_bytes: -1

        """
            .trimIndent()

    val stat =
        "1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26 27 28 29 30 31 32 33 34 35 36 37 38 39 40 41 42 43 44 45 46"

    val collector = DiskMetricsCollectorWithProcFile().setPath(createFile(io), createFile(stat))

    val snapshot = DiskMetrics()
    assertThat(collector.getSnapshot(snapshot)).isTrue

    assertThat(snapshot.rcharBytes).isEqualTo(100)
    assertThat(snapshot.wcharBytes).isEqualTo(101)
    assertThat(snapshot.syscrCount).isEqualTo(1_000)
    assertThat(snapshot.syscwCount).isEqualTo(1_001)
    assertThat(snapshot.readBytes).isEqualTo(500)
    assertThat(snapshot.writeBytes).isEqualTo(501)
    assertThat(snapshot.cancelledWriteBytes).isEqualTo(-1)
    assertThat(snapshot.majorFaults).isEqualTo(12)
    assertThat(snapshot.blkIoTicks).isEqualTo(42)
  }

  private fun createFile(contents: String): String {
    val file = folder.newFile()
    return overwriteFile(file, contents)
  }

  override fun getClazz(): Class<DiskMetricsCollector> = DiskMetricsCollector::class.java

  companion object {

    private fun overwriteFile(file: File, contents: String): String {
      val os = FileOutputStream(file, false)
      os.write(contents.toByteArray())
      os.close()
      return file.canonicalPath
    }
  }
}

internal class DiskMetricsCollectorWithProcFile : DiskMetricsCollector() {
  @get:Synchronized
  override var ioFilePath: String? = null
    private set

  @get:Synchronized
  override var statFilePath: String? = null
    private set

  @Synchronized
  fun setPath(io: String?, stat: String?): DiskMetricsCollectorWithProcFile {
    this.ioFilePath = io
    this.statFilePath = stat
    enable()
    return this
  }
}
