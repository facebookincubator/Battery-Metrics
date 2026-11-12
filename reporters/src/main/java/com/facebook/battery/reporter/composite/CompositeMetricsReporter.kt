/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.reporter.composite

import androidx.collection.SimpleArrayMap
import com.facebook.battery.metrics.composite.CompositeMetrics
import com.facebook.battery.metrics.core.SystemMetrics
import com.facebook.battery.reporter.core.SystemMetricsReporter

class CompositeMetricsReporter() : SystemMetricsReporter<CompositeMetrics> {

  private val metricsReporterMap = SimpleArrayMap<Class<out SystemMetrics<*>?>, ReporterEntry<*>>()

  private class ReporterEntry<T : SystemMetrics<T>?>(
      private val metricsClass: Class<T>,
      val reporter: SystemMetricsReporter<T>,
  ) {
    fun reportTo(metrics: CompositeMetrics, event: SystemMetricsReporter.Event) {
      reporter.reportTo(metrics.getMetric(metricsClass), event)
    }
  }

  override fun reportTo(metrics: CompositeMetrics, event: SystemMetricsReporter.Event) {
    for (i in 0..<metricsReporterMap.size()) {
      val metricsClass = metricsReporterMap.keyAt(i)
      if (metrics.isValid(metricsClass)) {
        checkNotNull(metricsReporterMap[metricsClass]).reportTo(metrics, event)
      }
    }
  }

  /**
   * Add a metric and its reporter to the CompositeMetricsReporter.
   *
   * @param metricsClass Class of the metric
   * @param reporter Reporter that reports the metrics class
   * @return Instance of this CompositeMetricsReporter
   */
  fun <T : SystemMetrics<T>?> addMetricsReporter(
      metricsClass: Class<out T>,
      reporter: SystemMetricsReporter<out T>,
  ): CompositeMetricsReporter {
    // Capture the Class/reporter pairing while T still satisfies the recursive metrics bound.
    @Suppress("UNCHECKED_CAST")
    val entry = ReporterEntry(metricsClass as Class<T>, reporter as SystemMetricsReporter<T>)
    metricsReporterMap.put(metricsClass, entry)
    return this
  }

  @Suppress("UNCHECKED_CAST") // heterogeneous map read (input contract)
  fun <S : SystemMetrics<S>?, T : SystemMetricsReporter<S>?> getReporter(
      metricsClass: Class<S>,
  ): T? = metricsReporterMap[metricsClass]?.reporter as T
}
