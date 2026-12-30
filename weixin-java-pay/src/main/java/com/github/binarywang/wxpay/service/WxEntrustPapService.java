package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.request.*;
import com.github.binarywang.wxpay.bean.result.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * <pre>
 *   微信签约代扣相关接口.
 *   <a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter2_8.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter2_8.shtml</a>
 *  </pre>
 *
 * @author chenliang
 * created on  2021 -08-02 4:50 下午
 */
public interface WxEntrustPapService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011986768">公众号纯签约</a>。
   * 按直连商户参数进行 MD5 签名，再对参数值编码。仅在 return_web 为 1 时传入该字段。
   *
   * @param wxMpEntrustRequest 协议模板、商户协议号、展示账号及未编码的通知地址等
   * @return 供微信内浏览器跳转的签约链接，含签名，请勿记录
   * @throws WxPayException 参数校验或签名失败
   */
  String mpSign(WxMpEntrustRequest wxMpEntrustRequest) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987274">小程序纯签约</a>。
   * 对原始参数使用 MD5 签名，只在返回的 JSON 中编码通知地址。客户端跳转路径为 pages/index/index。
   *
   * @param wxMaEntrustRequest 直连商户签约参数，通知地址传原文
   * @return 供小程序跳转使用的 extraData JSON，含签名，请勿记录
   * @throws WxPayException 参数校验或签名失败
   */
  String maSign(WxMaEntrustRequest wxMaEntrustRequest) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987295">H5 纯签约</a>。
   * 使用 V2 GET 获取跳转地址，未指定签名方式时默认 HMAC-SHA256，支持显式 MD5。
   *
   * @param wxH5EntrustRequest 直连商户签约参数，通知地址传原文，须提供用户 IP
   * @return 签约跳转信息，redirect_url 有效期为十分钟
   * @throws WxPayException 签名、请求或业务处理失败
   */
  WxH5EntrustResult h5Sign(WxH5EntrustRequest wxH5EntrustRequest) throws WxPayException;

  /**
   * <pre>
   *   支付中签约
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_5.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_5.shtml</a>
   *   请求微信 若微信内请求 需要构造json返回，
   *   若h5请求 直接使用mweb_url 链接即可拉起微信
   * </pre>
   *
   * @param wxPayEntrustRequest the wx pay entrust request
   * @return wx pay entrust result
   * @throws WxPayException the wx pay exception
   */
  WxPayEntrustResult paySign(WxPayEntrustRequest wxPayEntrustRequest) throws WxPayException;

  /**
   * 申请扣款
   * <pre>
   *   申请扣款
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_8.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_8.shtml</a>
   *   请求微信发起委托扣款，扣款额度和次数由使用的签约模板限制，
   *   该扣款接口是立即扣款 无延时 扣款前无消息通知。
   *
   *   • 特殊情况：周期扣费为通知后24小时扣费方式情况下，如果用户为首次签约（包含解约后重新签约），
   *   从用户签约成功时间开始算，商户在12小时内发起的扣款，会被立即执行，无延迟。商户超过12小时以后发起的扣款，都按24小时扣费规则执行
   * </pre>
   *
   * @param wxWithholdRequest the wx withhold request
   * @return wx withhold result
   * @throws WxPayException the wx pay exception
   */
  WxWithholdResult withhold(WxWithholdRequest wxWithholdRequest) throws WxPayException;

  /**
   * 服务商模式的申请扣款
   * <pre>
   *   申请扣款
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter5_8.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter5_8.shtml</a>
   *   请求微信发起委托扣款，扣款额度和次数由使用的签约模板限制，
   *   该扣款接口是立即扣款 无延时 扣款前无消息通知。
   *
   *   • 特殊情况：周期扣费为通知后24小时扣费方式情况下，如果用户为首次签约（包含解约后重新签约），
   *   从用户签约成功时间开始算，商户在12小时内发起的扣款，会被立即执行，无延迟。商户超过12小时以后发起的扣款，都按24小时扣费规则执行
   * </pre>
   *
   * @param wxWithholdRequest the wx withhold request
   * @return wx withhold result
   * @throws WxPayException the wx pay exception
   */
  WxPayCommonResult withholdPartner(WxWithholdRequest wxWithholdRequest) throws WxPayException;

  /**
   * 预扣费通知
   * <pre>
   *   预扣费接口
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_10.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_10.shtml</a>
   *   商户进行委托代扣扣费前需要在可通知时间段内调用「预扣费通知」的接口为用户发送扣费提醒，
   *   并设定扣费持续天数和预计扣费金额，经过扣费等待期后，在可扣费期内可发起扣费，扣款金额不能高于预计扣费金额，
   *   扣费失败可主动发起重试扣费（重试次数由其他规则限制），直到扣费成功，或者可扣费期结束。
   *   商户只能在北京时间每天 6:00～22:00调用「预扣费通知」
   * </pre>
   *
   * @param wxPreWithholdRequest the wx pre withhold request
   * @return string
   * @throws WxPayException the wx pay exception
   */
  String preWithhold(WxPreWithholdRequest wxPreWithholdRequest) throws WxPayException;

  /**
   * 签约状态查询
   * <pre>
   *   签约状态查询
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_7.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_7.shtml</a>
   *   查询签约关系接口提供单笔签约关系查询。
   * </pre>
   *
   * @param wxSignQueryRequest the wx sign query request
   * @return wx sign query result
   * @throws WxPayException the wx pay exception
   */
  WxSignQueryResult querySign(WxSignQueryRequest wxSignQueryRequest) throws WxPayException;


  /**
   * 申请解约
   * <pre>
   *   申请解约
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_9.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter3_9.shtml</a>
   *   商户与用户的签约关系有误或者商户主动要求与用户解除之前的签约协议时可调用此接口完成解约。
   *   商户可以在商户后台（pay.weixin.qq.com）设置解约回调地址，当发生解约关系的时候，微信服务器会向此地址通知解约信息，内容与签约返回一致
   * </pre>
   *
   * @param wxTerminatedContractRequest the wx terminated contract request
   * @return wx termination contract result
   * @throws WxPayException the wx pay exception
   */
  WxTerminationContractResult terminationContract(WxTerminatedContractRequest wxTerminatedContractRequest) throws WxPayException;

  /**
   * <pre>
   *   查询代扣订单
   *   详见：<a href="https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter4_5.shtml">https://pay.weixin.qq.com/wiki/doc/api/wxpay_v2/papay/chapter4_5.shtml</a>
   *   该接口仅提供微信扣款服务申请扣款接口创建的订单进行查询，商户可以通过该接口主动查询微信代扣订单状态，完成下一步的业务逻辑。
   *   ACCEPT等待扣款：为24小时延时扣费场景下独有的，当没有达到24小时前一直是这种状态；
   *   NOTPAY未支付：系统已经启动扣款流程，这个状态只是瞬间状态，很快会进入终态（SUCCESS、PAY_FAIL）
   *
   * </pre>
   *
   * @param wxWithholdOrderQueryRequest the wx withhold order query request
   * @return wx withhold order query result
   * @throws WxPayException the wx pay exception
   */
  WxWithholdOrderQueryResult papOrderQuery(WxWithholdOrderQueryRequest wxWithholdOrderQueryRequest) throws WxPayException;

  /**
   * <pre>
   *   签约、解约结果通知解析
   *   详见：<a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987586">签约、解约结果通知</a>
   *   注意：
   *    1、同样的通知可能会多次发送给商户系统。商户系统必须能够正确处理重复的通知。 推荐的做法是：当商户系统收到通知进行处理时，先检查对应业务数据的状态，并判断该通知是否已经处理。如果未处理，则再进行处理；如果已处理，则直接返回结果成功。在对业务数据进行状态检查和处理之前，要采用数据锁进行并发控制，以避免函数重入造成的数据混乱。
   *    2、如果在所有通知频率(0/10/10/10/30/30/30/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300/300（单位：秒）)后没有收到微信侧回调,商户应调用查询订单接口确认订单状态。
   *   特别提醒：
   *    1、商户系统对于签约、解约结果通知的内容一定要做签名验证,并校验返回的商户协议号和用户openid信息是否一致，防止数据泄露导致出现“假通知”，造成损失。
   *    2、当收到通知进行处理时，首先检查对应业务数据的状态，判断该通知是否已经处理过，如果没有处理过再进行处理，如果处理过直接返回结果成功。在对业务数据进行状态检查和处理之前，要采用数据锁进行并发控制，以避免函数重入造成的数据混乱。
   * </pre>
   *
   * @param xmlData the wx withhold order query request
   * @return wx sign result
   * @throws WxPayException the wx pay exception
   */
  WxSignQueryResult parseSignNotifyResult(String xmlData) throws WxPayException;

  /**
   * 解析签约、解约通知，并通过原有通知解析方法进行校验。
   *
   * @param xmlData 签约、解约通知 XML
   * @return 签约、解约通知结果
   * @throws WxPayException 通知校验失败时抛出
   */
  default WxSignStatusNotifyResult parseSignStatusNotifyResult(String xmlData) throws WxPayException {
    parseSignNotifyResult(xmlData);
    return BaseWxPayResult.fromXML(xmlData, WxSignStatusNotifyResult.class);
  }

  /**
   * <pre>
   *   委托代扣扣款结果通知解析（支持扣款成功及扣款失败通知，自动校验签名）
   *   详见：<a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987465">扣款结果通知</a>
   * </pre>
   *
   * @param xmlData 扣款结果通知 XML 报文
   * @return 解析并验签后的扣款结果通知对象
   * @throws WxPayException 报文为空、签名缺失或签名校验失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default WxWithholdNotifyResult parseWithholdNotifyResult(String xmlData) throws WxPayException {
    return parseWithholdNotifyResult(xmlData, null);
  }

  /**
   * <pre>
   *   委托代扣扣款结果通知解析（显式指定签名类型，支持 MD5 / HMAC-SHA256）
   *   详见：<a href="https://pay.weixin.qq.com/doc/v2/merchant/4011987465">扣款结果通知</a>
   * </pre>
   *
   * @param xmlData  扣款结果通知 XML 报文
   * @param signType 签名类型（可选，未传时优先取配置 signType，默认 MD5）
   * @return 解析并验签后的扣款结果通知对象
   * @throws WxPayException 报文为空、签名缺失或签名校验失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default WxWithholdNotifyResult parseWithholdNotifyResult(String xmlData, String signType) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析委托代扣扣款结果通知");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011986804">APP 纯签约的服务端预签约</a>。
   * 返回小程序参数后，移动端应立即按<a href="https://pay.weixin.qq.com/doc/v2/merchant/4015996790">调起签约指引</a>
   * 调用 WXLaunchMiniProgram。仅有原权限的存量模板可继续使用 OpenBusinessWebview。
   *
   * @param request 直连商户的模板、协议号、唯一请求序列号、展示账号及回调地址等
   * @return 已验签的预签约 ID 和可选的小程序调起参数，用户仍需完成签约
   * @throws WxPayException 参数、请求、应答验签或业务处理失败
   * @throws UnsupportedOperationException 当前实现未提供 APP 预签约
   */
  default WxAppEntrustResult appSign(WxAppEntrustRequest request) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持 APP 预签约");
  }
}
