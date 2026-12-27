package me.chanjar.weixin.common.util.xml;

import com.google.common.base.Strings;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.expectThrows;

public class WxXmlMapperTest {
  @WxXmlAlias("xml")
  static class Message {
    @WxXmlAlias(value = "Text", alternate = "Content")
    @WxXmlCData
    String text;

    @WxXmlImplicit(itemFieldName = "Item")
    List<String> items;

    @WxXmlAlias("Ids")
    @WxXmlCData
    Integer[] ids;

    @WxXmlAlias("Nested")
    Message nested;

    @WxXmlAlias(value = "Options", item = "Option")
    List<String> options;

    @WxXmlOmitField
    String ignored;
  }

  @Test
  public void roundTrip() {
    String xml = "<xml><Unknown>skip</Unknown><Content>中文]]&gt;&amp;&lt;</Content>"
      + "<Item>a</Item><Item>b</Item><Ids>1,2</Ids><ignored>skip</ignored></xml>";
    Message value = WxXmlMapper.fromXml(Message.class, new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    assertEquals(value.text, "中文]]>&<");
    assertEquals(value.items.size(), 2);
    assertEquals(value.ids, new Integer[]{1, 2});
    String output = WxXmlMapper.toXml(value);
    assertFalse(output.contains("skip"));
    assertEquals(WxXmlMapper.fromXml(Message.class, output).text, value.text);
  }

  @Test
  public void wrappedListAndRecursionLimit() {
    Message value = WxXmlMapper.fromXml(Message.class, "<xml><Options><Option>1</Option></Options></xml>");
    assertEquals(value.options.get(0), "1");
    assertEquals(WxXmlMapper.toXml(value), "<xml><Options><Option>1</Option></Options></xml>");
    value.nested = value;
    expectThrows(IllegalArgumentException.class, () -> WxXmlMapper.toXml(value));
  }

  private void reject(String xml) {
    expectThrows(IllegalArgumentException.class, () -> WxXmlMapper.fromXml(Message.class, xml));
  }

  @Test
  public void elementOnlyFormat() {
    reject("<!DOCTYPE xml><xml/>");
    reject("<xml class='other'/>");
    reject("<xml><Item reference='other'/></xml>");
    reject("<other/>");
    reject("<xml><Text>a</Text><Content>b</Content></xml>");
    reject("<xml><Text></xml>");
  }

  @Test
  public void depthAndElementBudgetIncludesUnknownFields() {
    int levels = WxXmlReader.MAX_DEPTH - 1;
    String nested = Strings.repeat("<a>", levels) + Strings.repeat("</a>", levels);
    WxXmlMapper.fromXml(Message.class, "<xml>" + nested + "</xml>");
    reject("<xml><b>" + nested + "</b></xml>");
    reject("<xml>" + Strings.repeat("<a/>", WxXmlReader.MAX_ELEMENTS) + "</xml>");
  }

  @Test
  public void collectionBudgets() {
    String items = Strings.repeat("<Item>a</Item>", WxXmlReader.MAX_ITEMS);
    assertEquals(WxXmlMapper.fromXml(Message.class, "<xml>" + items + "</xml>").items.size(), WxXmlReader.MAX_ITEMS);
    reject("<xml>" + items + "<Item>b</Item></xml>");
    reject("<xml><Ids>" + Strings.repeat("1,", WxXmlReader.MAX_ITEMS) + "2</Ids></xml>");
  }

  @Test
  public void textAndInputBudgets() {
    String text = Strings.repeat("a", WxXmlReader.MAX_TEXT);
    assertEquals(WxXmlMapper.fromXml(Message.class, "<xml><Text>" + text + "</Text></xml>").text, text);
    reject("<xml><Text>" + text + "<![CDATA[b]]></Text></xml>");
    reject(Strings.repeat(" ", WxXmlReader.MAX_INPUT) + "<xml/>");
    ByteArrayInputStream stream = new ByteArrayInputStream(new byte[WxXmlReader.MAX_INPUT + 2]);
    expectThrows(IllegalArgumentException.class, () -> WxXmlMapper.fromXml(Message.class, stream));
    assertEquals(stream.available(), 1);
  }
}
