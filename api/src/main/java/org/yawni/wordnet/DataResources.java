package org.yawni.wordnet;

import com.google.common.collect.ImmutableList;
import java.net.URL;
import java.util.ServiceLoader;
import org.yawni.wordnet.data.spi.WordNetData;

/**
 * Finds WordNet data resources in the yawni-wordnet-data* jars.
 * Asking each jar (rather than the class loader) works on the module path, where a jar's
 * resources are encapsulated and the jar is only resolved because it provides {@link WordNetData}.
 */
final class DataResources {
  private DataResources() {}

  private static final ImmutableList<WordNetData> DATA = ImmutableList.copyOf(
    ServiceLoader.load(WordNetData.class, DataResources.class.getClassLoader()));

  /** @param resource absolute resource path, e.g., {@code dict/index.noun} */
  static URL find(final String resource) {
    for (final WordNetData data : DATA) {
      final URL url = data.find(resource);
      if (url != null) {
        return url;
      }
    }
    // not in a data jar, e.g., a dict/ directory in the classpath
    return DataResources.class.getClassLoader().getResource(resource);
  }
}
