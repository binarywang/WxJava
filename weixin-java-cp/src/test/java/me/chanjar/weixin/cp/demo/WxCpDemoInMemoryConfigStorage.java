package me.chanjar.weixin.cp.demo;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import lombok.ToString;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;

import java.io.InputStream;

/**
 * The type Wx cp demo in memory config storage.
 *
 * @author Daniel Qian
 */
@WxXmlAlias("xml")
@ToString
public class WxCpDemoInMemoryConfigStorage extends WxCpDefaultConfigImpl {
  /**
   * From xml wx cp demo in memory config storage.
   *
   * @param is the is
   * @return the wx cp demo in memory config storage
   */
  public static WxCpDemoInMemoryConfigStorage fromXml(InputStream is) {
    return WxXmlMapper.fromXml(WxCpDemoInMemoryConfigStorage.class, is);
  }

}
