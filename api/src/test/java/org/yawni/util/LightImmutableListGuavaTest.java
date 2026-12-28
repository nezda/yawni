/*
 *  Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.yawni.util;

import com.google.common.collect.testing.ListTestSuiteBuilder;
import com.google.common.collect.testing.TestStringListGenerator;
import com.google.common.collect.testing.features.CollectionFeature;
import com.google.common.collect.testing.features.CollectionSize;
import java.util.Arrays;
import java.util.List;
import junit.framework.Test;
import junit.framework.TestSuite;
import org.junit.runner.RunWith;
import org.junit.runners.AllTests;

/**
 * Runs Guava's {@code List} conformance suite against {@link LightImmutableList},
 * once per construction path.
 */
@RunWith(AllTests.class)
public class LightImmutableListGuavaTest {
  public static Test suite() {
    final TestSuite suite = new TestSuite(LightImmutableListGuavaTest.class.getSimpleName());
    suite.addTest(suiteFor("of-array", new TestStringListGenerator() {
      @Override
      protected List<String> create(final String[] elements) {
        return LightImmutableList.of(elements);
      }
    }));
    suite.addTest(suiteFor("copyOf-Iterable", new TestStringListGenerator() {
      @Override
      protected List<String> create(final String[] elements) {
        return LightImmutableList.copyOf(Arrays.asList(elements));
      }
    }));
    suite.addTest(suiteFor("copyOf-Iterator", new TestStringListGenerator() {
      @Override
      protected List<String> create(final String[] elements) {
        return LightImmutableList.copyOf(Arrays.asList(elements).iterator());
      }
    }));
    return suite;
  }

  private static Test suiteFor(final String name, final TestStringListGenerator generator) {
    return ListTestSuiteBuilder.using(generator)
      .named("LightImmutableList." + name)
      .withFeatures(
        CollectionSize.ANY,
        CollectionFeature.ALLOWS_NULL_VALUES,
        CollectionFeature.ALLOWS_NULL_QUERIES,
        CollectionFeature.KNOWN_ORDER)
      .createTestSuite();
  }
}
