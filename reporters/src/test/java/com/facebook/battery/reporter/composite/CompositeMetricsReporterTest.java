/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.reporter.composite;

import static org.assertj.core.api.Assertions.assertThat;

import com.facebook.battery.metrics.composite.CompositeMetrics;
import com.facebook.battery.metrics.core.ReporterEvent;
import com.facebook.battery.metrics.cpu.CpuMetrics;
import com.facebook.battery.metrics.time.TimeMetrics;
import com.facebook.battery.reporter.cpu.CpuMetricsReporter;
import com.facebook.battery.reporter.time.TimeMetricsReporter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class CompositeMetricsReporterTest {

  private CompositeMetricsReporter mReporter;
  private ReporterEvent mEvent;

  @Before
  public void setUp() {
    mReporter = new CompositeMetricsReporter();
    mReporter.addMetricsReporter(TimeMetrics.class, new TimeMetricsReporter());
    mEvent = new ReporterEvent();
  }

  @Test
  public void testInvalidMetricsSkipped() {
    TimeMetrics timeMetrics = new TimeMetrics();
    timeMetrics.realtimeMs = 100;
    timeMetrics.uptimeMs = 10;
    CompositeMetrics metrics = new CompositeMetrics().putMetric(TimeMetrics.class, timeMetrics);
    metrics.setIsValid(TimeMetrics.class, false);

    mReporter.reportTo(metrics, mEvent);
    assertThat(mEvent.eventMap.size()).isEqualTo(0);
  }

  @Test
  public void testValidMetricsLogged() {
    TimeMetrics timeMetrics = new TimeMetrics();
    timeMetrics.realtimeMs = 100;
    timeMetrics.uptimeMs = 10;
    CompositeMetrics metrics = new CompositeMetrics().putMetric(TimeMetrics.class, timeMetrics);
    metrics.setIsValid(TimeMetrics.class, true);

    mReporter.reportTo(metrics, mEvent);
    assertThat(mEvent.eventMap.size()).isEqualTo(2);
  }

  @Test
  public void testHeterogeneousMetricsUseTheirPairedReporters() {
    mReporter.addMetricsReporter(CpuMetrics.class, new CpuMetricsReporter());
    TimeMetrics timeMetrics = new TimeMetrics();
    timeMetrics.realtimeMs = 100;
    timeMetrics.uptimeMs = 10;
    CpuMetrics cpuMetrics = new CpuMetrics();
    cpuMetrics.userTimeS = 3.5;
    CompositeMetrics metrics =
        new CompositeMetrics()
            .putValidMetric(TimeMetrics.class, timeMetrics)
            .putValidMetric(CpuMetrics.class, cpuMetrics);

    mReporter.reportTo(metrics, mEvent);

    assertThat(mEvent.eventMap.size()).isEqualTo(3);
    assertThat(mEvent.eventMap).containsEntry(CpuMetricsReporter.CPU_USER_TIME_S, 3.5);
  }

  @Test
  public void testInvalidMetricDoesNotPreventOtherMetricFromReporting() {
    mReporter.addMetricsReporter(CpuMetrics.class, new CpuMetricsReporter());
    TimeMetrics timeMetrics = new TimeMetrics();
    timeMetrics.realtimeMs = 100;
    timeMetrics.uptimeMs = 10;
    CpuMetrics cpuMetrics = new CpuMetrics();
    cpuMetrics.userTimeS = 3.5;
    CompositeMetrics metrics =
        new CompositeMetrics()
            .putValidMetric(TimeMetrics.class, timeMetrics)
            .putMetric(CpuMetrics.class, cpuMetrics);

    mReporter.reportTo(metrics, mEvent);

    assertThat(mEvent.eventMap.size()).isEqualTo(2);
    assertThat(mEvent.eventMap).doesNotContainKey(CpuMetricsReporter.CPU_USER_TIME_S);
  }

  @Test
  public void testGetReporterReturnsReplacementForItsMetricClass() {
    TimeMetricsReporter replacement = new TimeMetricsReporter();
    mReporter.addMetricsReporter(TimeMetrics.class, replacement);

    assertThat(mReporter.<TimeMetrics, TimeMetricsReporter>getReporter(TimeMetrics.class))
        .isSameAs(replacement);
  }

  @Test
  public void testGetReporterReturnsNullForUnregisteredMetricClass() {
    assertThat(mReporter.<CpuMetrics, CpuMetricsReporter>getReporter(CpuMetrics.class)).isNull();
  }
}
