package me.chanjar.weixin.open.test;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.api.impl.WxOpenInMemoryConfigStorage;

@Getter
@Setter
@WxXmlAlias("xml")
public class TestConfigStorage extends WxOpenInMemoryConfigStorage {

  private String testMpAppId;

  private String testMaAppId;
}
