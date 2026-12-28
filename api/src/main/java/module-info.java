// the browser module depends on this one, so it isn't known when this module is compiled
@SuppressWarnings("module")
module org.yawni.wordnet {
  requires com.google.common;
  requires org.slf4j;
  requires org.yawni.wordnet.data.spi;
  uses org.yawni.wordnet.data.spi.WordNetData;
  exports org.yawni.wordnet;
  exports org.yawni.util to org.yawni.wordnet.browser;
}
