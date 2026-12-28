package org.yawni.wordnet.data;

import java.net.URL;
import org.yawni.wordnet.data.spi.WordNetData;

public final class Data31 implements WordNetData {
  @Override
  public URL find(final String resource) {
    return Data31.class.getResource("/" + resource);
  }
}
