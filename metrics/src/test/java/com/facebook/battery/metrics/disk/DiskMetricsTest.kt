/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.metrics.disk

import com.facebook.battery.metrics.core.SystemMetricsTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DiskMetricsTest : SystemMetricsTest<DiskMetrics>() {
  override fun getClazz(): Class<DiskMetrics> = DiskMetrics::class.java
}
