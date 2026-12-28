// the digits are the WordNet version, not a module version
@SuppressWarnings("module")
module org.yawni.wordnet.data30 {
  requires org.yawni.wordnet.data.spi;
  provides org.yawni.wordnet.data.spi.WordNetData with org.yawni.wordnet.data.Data30;
}
