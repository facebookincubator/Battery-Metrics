/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 *
 * This source code is licensed under the MIT license found in the
 * LICENSE file in the root directory of this source tree.
 */

package com.facebook.battery.serializer.core

import com.facebook.battery.metrics.core.SystemMetrics
import java.io.DataInput
import java.io.DataOutput
import java.io.IOException

private const val MAGIC: Short = 0xFB
private const val VERSION: Short = 2

/**
 * These help serialize SystemMetrics objects to disk cheaply as binary; using these helps avoid
 * reflection and unnecessary writes (as opposed to using Serializable).
 */
abstract class SystemMetricsSerializer<T : SystemMetrics<T>?> {

  /**
   * Serialize the complete metrics object with a tag that indicates the type of object serialized.
   */
  @Throws(IOException::class)
  fun serialize(metrics: T, output: DataOutput) {
    output.writeShort(MAGIC.toInt())
    output.writeShort(VERSION.toInt())
    output.writeLong(tag)
    serializeContents(metrics, output)
  }

  /** Deserialize the given object from the input stream. */
  @Throws(IOException::class)
  fun deserialize(metrics: T, input: DataInput): Boolean {
    if (input.readShort() != MAGIC || input.readShort() != VERSION || input.readLong() != tag) {
      return false
    }

    return deserializeContents(metrics, input)
  }

  /**
   * Identifies the class being encoded/decoded: this MUST be unique per serializer.
   *
   * A convenient way to generate these is to simply use serialver -- similar to Serializable
   */
  abstract val tag: Long

  /** Must be implemented by every SystemMetricsSerializer to actually save data to output. */
  @Throws(IOException::class) abstract fun serializeContents(metrics: T, output: DataOutput)

  /** Must be implemented by every SystemMetricsSerializer to read data from input. */
  @Throws(IOException::class)
  abstract fun deserializeContents(metrics: T, input: DataInput): Boolean
}
