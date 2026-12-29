/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.metrics.bluetooth

import com.facebook.battery.metrics.core.SystemMetricsTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tests for [BluetoothMetrics]. */
@RunWith(RobolectricTestRunner::class)
class BluetoothMetricsTest : SystemMetricsTest<BluetoothMetrics>() {

  @Test
  override fun testEquals() {
    val metricsA = BluetoothMetrics()
    metricsA.bleScanDurationMs = 1_000
    metricsA.bleScanCount = 2
    metricsA.bleOpportunisticScanDurationMs = 4_000
    metricsA.bleOpportunisticScanCount = 8

    val metricsB = BluetoothMetrics()
    metricsB.bleScanDurationMs = 1_000
    metricsB.bleScanCount = 2
    metricsB.bleOpportunisticScanDurationMs = 4_000
    metricsB.bleOpportunisticScanCount = 8

    assertThat(BluetoothMetrics()).isEqualTo(BluetoothMetrics())
    assertThat(metricsA).isEqualTo(metricsB)
  }

  @Test
  override fun testDefaultValues() {
    val metrics = BluetoothMetrics()
    assertThat(metrics.bleScanCount).isEqualTo(0)
    assertThat(metrics.bleScanDurationMs).isEqualTo(0)
    assertThat(metrics.bleOpportunisticScanCount).isEqualTo(0)
    assertThat(metrics.bleOpportunisticScanDurationMs).isEqualTo(0)
  }

  @Test
  override fun testSet() {
    val metrics = BluetoothMetrics()
    metrics.bleScanDurationMs = 1_000
    metrics.bleScanCount = 10
    metrics.bleOpportunisticScanDurationMs = 5_000
    metrics.bleOpportunisticScanCount = 3
    val alternate = BluetoothMetrics()
    alternate.set(metrics)
    assertThat(alternate).isEqualTo(metrics)
  }

  @Test
  override fun testDiff() {
    val metrics = BluetoothMetrics()
    metrics.bleScanDurationMs = 1_000
    metrics.bleScanCount = 10
    metrics.bleOpportunisticScanDurationMs = 5_000
    metrics.bleOpportunisticScanCount = 3

    val olderMetrics = BluetoothMetrics()
    olderMetrics.bleScanDurationMs = 800
    olderMetrics.bleScanCount = 7
    olderMetrics.bleOpportunisticScanDurationMs = 2_000
    olderMetrics.bleOpportunisticScanCount = 1

    var deltaMetrics = BluetoothMetrics()
    deltaMetrics = metrics.diff(olderMetrics, deltaMetrics)

    assertThat(deltaMetrics.bleScanCount).isEqualTo(3)
    assertThat(deltaMetrics.bleScanDurationMs).isEqualTo(200)
    assertThat(deltaMetrics.bleOpportunisticScanCount).isEqualTo(2)
    assertThat(deltaMetrics.bleOpportunisticScanDurationMs).isEqualTo(3_000)
  }

  @Test
  override fun testSum() {
    val metricsA = BluetoothMetrics()
    metricsA.bleScanDurationMs = 1_000
    metricsA.bleScanCount = 10
    metricsA.bleOpportunisticScanDurationMs = 4_000
    metricsA.bleOpportunisticScanCount = 1

    val metricsB = BluetoothMetrics()
    metricsB.bleScanDurationMs = 2_000
    metricsB.bleScanCount = 20
    metricsB.bleOpportunisticScanDurationMs = 8_000
    metricsB.bleOpportunisticScanCount = 2

    val output = BluetoothMetrics()
    metricsA.sum(metricsB, output)

    assertThat(output.bleScanCount).isEqualTo(30)
    assertThat(output.bleScanDurationMs).isEqualTo(3_000)
    assertThat(output.bleOpportunisticScanCount).isEqualTo(3)
    assertThat(output.bleOpportunisticScanDurationMs).isEqualTo(12_000)
  }

  override fun getClazz(): Class<BluetoothMetrics> = BluetoothMetrics::class.java
}
