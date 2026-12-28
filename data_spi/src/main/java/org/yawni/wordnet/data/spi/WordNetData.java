package org.yawni.wordnet.data.spi;

import java.net.URL;

/**
 * Implemented by each yawni-wordnet-data* jar and found via {@link java.util.ServiceLoader}.
 * A module's own resources are only reachable from inside it, so the data jar has to look them up.
 */
public interface WordNetData {
  /**
   * @param resource absolute resource path, e.g., {@code dict/index.noun}
   * @return URL of {@code resource} in this data jar, or {@code null} if it has none
   */
  URL find(String resource);
}
