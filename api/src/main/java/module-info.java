module org.yawni.wordnet {
  requires com.google.common;
  requires org.slf4j;
  exports org.yawni.wordnet;
  exports org.yawni.util to org.yawni.wordnet.browser;
}
