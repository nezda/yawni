package org.yawni.wordnet.data;

import java.net.URL;
import org.yawni.wordnet.data.spi.WordNetData;

public final class Data21 implements WordNetData {
  @Override
  public URL find(final String resource) {
    return Data21.class.getResource("/" + resource);
  }
}
