/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.metrics.bluetooth

import android.bluetooth.le.ScanCallback
import com.facebook.battery.metrics.core.ShadowSystemClock
import com.facebook.battery.metrics.core.SystemMetricsCollectorTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tests for [BluetoothMetricsCollector]. */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [ShadowSystemClock::class])
class BluetoothMetricsCollectorTest :
    SystemMetricsCollectorTest<BluetoothMetrics, BluetoothMetricsCollector>() {

  private lateinit var bluetoothMetricsCollector: BluetoothMetricsCollector

  @Before
  fun setup() {
    bluetoothMetricsCollector = BluetoothMetricsCollector()
  }

  @Test
  fun testNonOpportunisticScan() {
    val bluetoothMetrics = BluetoothMetrics()

    val callback = mock<ScanCallback>()

    // Zero at beginning
    var isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(0)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(0)

    // Start scan
    ShadowSystemClock.setUptimeMillis(1)
    bluetoothMetricsCollector.startScan(callback, false)

    // Intermediate snapshot
    ShadowSystemClock.setUptimeMillis(21)
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(20)

    // Stop scan
    ShadowSystemClock.setUptimeMillis(51)
    bluetoothMetricsCollector.stopScan(callback)

    // Snapshot at stop
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(50)

    // Snapshot after stop
    ShadowSystemClock.setUptimeMillis(61)
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(50)

    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(0)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(0)
  }

  @Test
  fun testOpportunisticScan() {
    val bluetoothMetrics = BluetoothMetrics()
    val callback = mock<ScanCallback>()

    // Zero at beginning
    var isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(0)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(0)

    // Start scan
    ShadowSystemClock.setUptimeMillis(1)
    bluetoothMetricsCollector.startScan(callback, true)

    // Intermediate snapshot
    ShadowSystemClock.setUptimeMillis(21)
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(20)

    // Stop scan
    ShadowSystemClock.setUptimeMillis(51)
    bluetoothMetricsCollector.stopScan(callback)

    // Snapshot at stop
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(50)

    // Snapshot after stop
    ShadowSystemClock.setUptimeMillis(61)
    isSuccess = bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(isSuccess).isTrue
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(50)

    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(0)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(0)
  }

  /**
   * Tests multiple scans that overlap, both opportunistic and non-opportunistic.
   *
   * ```
   * t = 00 01 02 04 08 16 32
   * A =    [...............]  (Opportunistic)
   * B =       [.........]     (Non-opportunistic)
   * C =          [...]        (Non-opportunistic)
   *
   * ```
   */
  @Test
  fun testOverlappingScans() {
    val bluetoothMetrics = BluetoothMetrics()

    val callbackA = mock<ScanCallback>()
    val callbackB = mock<ScanCallback>()
    val callbackC = mock<ScanCallback>()

    ShadowSystemClock.setUptimeMillis(1)
    bluetoothMetricsCollector.startScan(callbackA, true)

    ShadowSystemClock.setUptimeMillis(2)
    bluetoothMetricsCollector.startScan(callbackB, false)

    ShadowSystemClock.setUptimeMillis(4)
    bluetoothMetricsCollector.startScan(callbackC, false)

    ShadowSystemClock.setUptimeMillis(8)
    bluetoothMetricsCollector.stopScan(callbackC)

    // Intermediate snapshot
    bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(2)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(8 - 2)
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(8 - 1)

    ShadowSystemClock.setUptimeMillis(16)
    bluetoothMetricsCollector.stopScan(callbackB)

    ShadowSystemClock.setUptimeMillis(32)
    bluetoothMetricsCollector.stopScan(callbackA)

    // Final snapshot
    ShadowSystemClock.setUptimeMillis(64)
    bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(2)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(16 - 2)
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(32 - 1)
  }

  @Test
  fun testDuplicateStarts() {
    val callbackA = mock<ScanCallback>()

    ShadowSystemClock.setUptimeMillis(1)
    bluetoothMetricsCollector.stopScan(
        mock<ScanCallback>(),
    )
    ShadowSystemClock.setUptimeMillis(2)
    bluetoothMetricsCollector.startScan(callbackA, false)
    ShadowSystemClock.setUptimeMillis(4)
    bluetoothMetricsCollector.startScan(callbackA, false)
    ShadowSystemClock.setUptimeMillis(8)
    bluetoothMetricsCollector.startScan(callbackA, true)
    ShadowSystemClock.setUptimeMillis(16)
    bluetoothMetricsCollector.stopScan(
        mock<ScanCallback>(),
    )
    ShadowSystemClock.setUptimeMillis(32)
    bluetoothMetricsCollector.stopScan(callbackA)
    ShadowSystemClock.setUptimeMillis(64)
    bluetoothMetricsCollector.stopScan(callbackA)
    ShadowSystemClock.setUptimeMillis(128)

    val bluetoothMetrics = BluetoothMetrics()
    bluetoothMetricsCollector.getSnapshot(bluetoothMetrics)
    assertThat(bluetoothMetrics.bleScanCount).isEqualTo(1)
    assertThat(bluetoothMetrics.bleScanDurationMs).isEqualTo(32 - 2)
    assertThat(bluetoothMetrics.bleOpportunisticScanCount).isEqualTo(0)
    assertThat(bluetoothMetrics.bleOpportunisticScanDurationMs).isEqualTo(0)
  }

  override fun getClazz(): Class<BluetoothMetricsCollector> = BluetoothMetricsCollector::class.java
}
