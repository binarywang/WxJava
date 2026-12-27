package me.chanjar.weixin.mp.demo;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import java.io.InputStream;
import java.util.concurrent.locks.ReentrantLock;

import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

/**
 * @author Daniel Qian
 */
@WxXmlAlias("xml")
class WxMpDemoInMemoryConfigStorage extends WxMpDefaultConfigImpl {
  private static final long serialVersionUID = -3706236839197109704L;

  public static WxMpDemoInMemoryConfigStorage fromXml(InputStream is) {
    WxMpDemoInMemoryConfigStorage wxMpDemoInMemoryConfigStorage = WxXmlMapper.fromXml(WxMpDemoInMemoryConfigStorage.class, is);
    wxMpDemoInMemoryConfigStorage.accessTokenLock = new ReentrantLock();
    wxMpDemoInMemoryConfigStorage.cardApiTicketLock = new ReentrantLock();
    wxMpDemoInMemoryConfigStorage.jsapiTicketLock = new ReentrantLock();
    return wxMpDemoInMemoryConfigStorage;
  }

}
