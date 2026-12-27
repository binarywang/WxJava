package com.github.binarywang.wxpay.bean.result;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import me.chanjar.weixin.common.util.xml.WxXmlReader;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.util.XmlConfig;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.Data;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * <pre>
 * 微信支付结果共用属性类.
 * Created by Binary Wang on 2016-10-24.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
public abstract class BaseWxPayResult {
  /**
   * 返回状态码.
   */
  @WxXmlAlias("return_code")
  protected String returnCode;
  /**
   * 返回信息.
   */
  @WxXmlAlias("return_msg")
  protected String returnMsg;

  //当return_code为SUCCESS的时候，还会包括以下字段：

  /**
   * 业务结果.
   */
  @WxXmlAlias("result_code")
  private String resultCode;

  /**
   * 错误代码.
   */
  @WxXmlAlias("err_code")
  private String errCode;
  /**
   * 错误代码描述.
   */
  @WxXmlAlias("err_code_des")
  private String errCodeDes;

  /**
   * 错误代码.
   */
  @WxXmlAlias("error_code")
  private String errorCode;
  /**
   * 错误代码描述.
   */
  @WxXmlAlias("error_message")
  private String errorMessage;

  /**
   * 公众账号ID.
   */
  @WxXmlAlias("appid")
  private String appid;
  /**
   * 商户号.
   */
  @WxXmlAlias("mch_id")
  private String mchId;
  /**
   * 服务商模式下的子公众账号ID.
   */
  @WxXmlAlias("sub_appid")
  private String subAppId;
  /**
   * 服务商模式下的子商户号.
   */
  @WxXmlAlias("sub_mch_id")
  private String subMchId;
  /**
   * 随机字符串.
   */
  @WxXmlAlias("nonce_str")
  private String nonceStr;
  /**
   * 签名.
   */
  @WxXmlAlias("sign")
  private String sign;

  //以下为辅助属性
  /**
   * xml字符串.
   */
  private String xmlString;

  /**
   * xml的Document对象，用于解析xml文本.
   * make xmlDoc transient to ensure toString() can work.
   */
  private transient Document xmlDoc;

  /**
   * 将单位分转换成单位圆.
   *
   * @param fen 将要被转换为元的分的数值
   * @return the string
   */
  public static String fenToYuan(Integer fen) {
    return BigDecimal.valueOf(Double.valueOf(fen) / 100).setScale(2, RoundingMode.HALF_UP).toPlainString();
  }

  /**
   * 从xml字符串创建bean对象.
   *
   * @param <T>       the type parameter
   * @param xmlString the xml string
   * @param clz       the clz
   * @return the t
   */
  public static <T extends BaseWxPayResult> T fromXML(String xmlString, Class<T> clz) {
    if (XmlConfig.fastMode) {
      try {
        BaseWxPayResult t = clz.newInstance();
        t.setXmlString(xmlString);
        Document doc = t.getXmlDoc();
        t.loadBasicXML(doc);
        t.loadXml(doc);
        return (T) t;
      } catch (Exception e) {
        throw new WxRuntimeException("parse xml error", e);
      }
    }
    T result = WxXmlMapper.fromXml(clz, xmlString);
    result.setXmlString(xmlString);
    return result;
  }

  /**
   * 从XML文档中加载属性,供子类覆盖加载额外的属性
   *
   * @param d Document
   */
  protected abstract void loadXml(Document d);

  /**
   * 从XML文档中加载基础属性
   *
   * @param d Document
   */
  private void loadBasicXML(Document d) {
    returnCode = readXmlString(d, "return_code");
    returnMsg = readXmlString(d, "return_msg");
    resultCode = readXmlString(d, "result_code");
    errCode = readXmlString(d, "err_code");
    errorCode = readXmlString(d, "error_code");
    errCodeDes = readXmlString(d, "err_code_des");
    appid = readXmlString(d, "appid");
    mchId = readXmlString(d, "mch_id");
    subAppId = readXmlString(d, "sub_appid");
    subMchId = readXmlString(d, "sub_mch_id");
    nonceStr = readXmlString(d, "nonce_str");
    sign = readXmlString(d, "sign");
  }

  protected static Integer readXmlInteger(Node d, String tagName) {
    String content = readXmlString(d, tagName);
    if (content == null || content.trim().isEmpty()) {
      return null;
    }
    return Integer.parseInt(content);
  }

  protected static String readXmlString(Node d, String tagName) {
    if (!d.hasChildNodes()) {
      return null;
    }
    NodeList childNodes = d.getChildNodes();
    for (int i = 0, j = childNodes.getLength(); i < j; i++) {
      Node node = childNodes.item(i);
      if (tagName.equals(node.getNodeName())) {
        if (!node.hasChildNodes()) {
          return null;
        }
        return node.getFirstChild().getNodeValue();
      }
    }
    return null;
  }

  public static String readXmlString(Document d, String tagName) {
    NodeList elements = d.getElementsByTagName(tagName);
    if (elements == null || elements.getLength() == 0) {
      return null;
    }

    Node node = elements.item(0).getFirstChild();
    if (node == null) {
      return null;
    }
    return node.getNodeValue();
  }

  protected static Integer readXmlInteger(Document d, String tagName) {
    String content = readXmlString(d, tagName);
    if (content == null || content.trim().isEmpty()) {
      return null;
    }

    return Integer.parseInt(content);
  }

  protected static Long readXmlLong(Document d, String tagName) {
    String content = readXmlString(d, tagName);
    if (content == null || content.trim().isEmpty()) {
      return null;
    }

    return Long.parseLong(content);
  }

  /**
   * Gets logger.
   *
   * @return the logger
   */
  protected Logger getLogger() {
    return LoggerFactory.getLogger(this.getClass());
  }

  @Override
  public String toString() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 将bean通过保存的xml字符串转换成map.
   *
   * @return the map
   */
  public Map<String, String> toMap() {
    if (StringUtils.isBlank(this.xmlString)) {
      throw new WxRuntimeException("xml数据有问题，请核实！");
    }

    return xmlFields();
  }

  private Map<String, String> xmlFields() {
    Map<String, String> result = Maps.newHashMap();
    // 与 /xml/* 一致，只收集根节点下的直接子元素，重复名称以最后一个为准。
    Node root = getXmlDoc().getDocumentElement();
    if (root != null && "xml".equals(root.getNodeName())) {
      for (Node child = root.getFirstChild(); child != null; child = child.getNextSibling()) {
        if (child.getNodeType() == Node.ELEMENT_NODE) {
          result.put(child.getNodeName(), child.getTextContent());
        }
      }
    }

    return result;
  }

  /** 对优惠券、退款等带下标的字段只建一次索引，所有嵌套循环共享同一数量上限。 */
  protected final class IndexedFields {
    private final Map<String, String> values = xmlFields();
    private int remaining = Math.min(4096, values.size());

    /** @param count 即将分配的明细数，超过报文字段数或总上限时拒绝 */
    public void reserve(int count) {
      if (count < 0 || count > remaining) {
        throw new IllegalArgumentException("Invalid XML record count");
      }
      remaining -= count;
    }

    /** 根据字段名 key 返回文本，缺失时保持 XPath 的空串语义。 */
    public String text(String key) {
      return values.getOrDefault(key, "");
    }

    /** 根据字段名 key 返回整数，空白或缺失时返回 null。 */
    public Integer number(String key) {
      String value = text(key);
      return StringUtils.isBlank(value) ? null : Integer.valueOf(value);
    }
  }

  /** @return 当前 XML 的明细字段索引 */
  protected final IndexedFields indexedFields() {
    return new IndexedFields();
  }

  /**
   * 将xml字符串转换成Document对象，以便读取其元素值.
   */
  private Document getXmlDoc() {
    if (this.xmlDoc != null) {
      return this.xmlDoc;
    }
    xmlDoc = openXML(xmlString);
    return xmlDoc;
  }

  protected Document openXML(String content) {
    try {
      return WxXmlReader.read(content);
    } catch (IllegalArgumentException e) {
      throw new WxRuntimeException("非法的xml文本内容", e);
    }
  }

  /**
   * 获取xml中元素的值.
   *
   * @param path the path
   * @return the xml value
   */
  protected String getXmlValue(String... path) {
    Document doc = this.getXmlDoc();
    String expression = String.format("/%s//text()", Joiner.on("/").join(path));
    try {
      return (String) XPathFactory
        .newInstance()
        .newXPath()
        .compile(expression)
        .evaluate(doc, XPathConstants.STRING);
    } catch (XPathExpressionException e) {
      throw new WxRuntimeException("未找到相应路径的文本：" + expression);
    }
  }

  /**
   * 获取xml中元素的值，作为int值返回.
   *
   * @param path the path
   * @return the xml value as int
   */
  protected Integer getXmlValueAsInt(String... path) {
    String result = this.getXmlValue(path);
    if (StringUtils.isBlank(result)) {
      return null;
    }

    return Integer.valueOf(result);
  }

  /**
   * 校验返回结果签名.
   *
   * @param wxPayService the wx pay service
   * @param signType     签名类型
   * @param checkSuccess 是否同时检查结果是否成功
   * @throws WxPayException the wx pay exception
   */
  public void checkResult(WxPayService wxPayService, String signType, boolean checkSuccess) throws WxPayException {
    //校验返回结果签名
    Map<String, String> map = toMap();
    if (getSign() != null && !SignUtils.checkSign(map, signType, wxPayService.getConfig().getMchKey())) {
      this.getLogger().debug("校验结果签名失败");
      throw new WxPayException("参数格式校验错误！");
    }

    if (checkSuccess && (!isSuccessCode(getReturnCode()) || !isSuccessCode(getResultCode()))) {
      logBusinessFailure();
      throw WxPayException.from(this);
    }
  }

  private static boolean isSuccessCode(String code) {
    String value = StringUtils.trimToEmpty(code);
    return value.isEmpty() || WxPayConstants.ResultCode.SUCCESS.equalsIgnoreCase(value);
  }

  void logBusinessFailure() {
    getLogger().error("支付业务失败，返回码 {}，结果码 {}，错误码 {}，扩展错误码 {}",
      getReturnCode(), getResultCode(), getErrCode(), getErrorCode());
  }
}
