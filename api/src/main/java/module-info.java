// the browser module depends on this one, so it isn't known when this module is compiled
@SuppressWarnings("module")
module org.yawni.wordnet {
  requires com.google.common;
  requires org.slf4j;
  exports org.yawni.wordnet;
  exports org.yawni.util to org.yawni.wordnet.browser;
}
