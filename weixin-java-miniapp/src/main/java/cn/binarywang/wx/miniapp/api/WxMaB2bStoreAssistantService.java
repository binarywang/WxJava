package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailOpenidListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailBusinessApplyRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailNotifyBusinessRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序 B2b 门店助手与消息通知服务接口。
 */
public interface WxMaB2bStoreAssistantService {

  /**
   * 申请开通门店助手功能权限（服务商代开通，所属权限集 ID：158）。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_retailbusinessapply.html">开通流程</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/retailbusinessapply?access_token=ACCESS_TOKEN
   *
   * @param request 开通申请参数
   * @return 微信基础响应结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse retailBusinessApply(WxMaB2bRetailBusinessApplyRequest request)
      throws WxErrorException;

  /**
   * 批量预录入门店信息（每次最多导入 100 个门店）。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_batchcreateretail.html">预录入门店信息</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/batchcreateretail?access_token=ACCESS_TOKEN
   *
   * @param request 预录入门店信息列表请求
   * @return 成功数、失败数及失败记录列表
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bBatchCreateRetailResult batchCreateRetail(WxMaB2bBatchCreateRetailRequest request)
      throws WxErrorException;

  /**
   * 查询已完成门店认证授权用户的门店信息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_getretailinfo.html">门店信息查询</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/getretailinfo?access_token=ACCESS_TOKEN
   *
   * @param request 查询条件（openid 或 mobilePhone）
   * @return 门店认证信息与员工列表
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetRetailInfoResult getRetailInfo(WxMaB2bGetRetailInfoRequest request)
      throws WxErrorException;

  /**
   * 拉取小程序下所有已授权门店 openid 列表。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_getretailopenidlist.html">全量授权门店查询</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/getretailopenidlist?access_token=ACCESS_TOKEN
   *
   * @param limit 分页拉取最大返回结果数，取值范围 1-100
   * @param pageContext 分页上下文，首次调用传空字符串 ""（传 null 时自动转为空串），后续传上一页返回的 pageContext
   * @return openid 列表与下一页分页上下文
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetRetailOpenidListResult getRetailOpenidList(int limit, String pageContext)
      throws WxErrorException;

  /**
   * 下发 B2b 门店助手模板消息。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/notify/api_retailnotifybusiness.html">模板消息列表及下发</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/retailnotifybusiness?access_token=ACCESS_TOKEN
   *
   * @param request 模板消息类型、接收人 openid 列表及 JSON 内容
   * @return 微信基础响应结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse retailNotifyBusiness(WxMaB2bRetailNotifyBusinessRequest request)
      throws WxErrorException;

  /**
   * 查询 B2b 门店助手模板消息发送效果数据。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/notify/api_getretailmessagelist.html">消息效果数据查询</a>
   * <br>请求方式：POST https://api.weixin.qq.com/wxa/business/getretailmessagelist?access_token=ACCESS_TOKEN
   *
   * @param request 分页与起止日期查询条件
   * @return 消息发送与进入 UV 等效果数据列表
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaB2bGetRetailMessageListResult getRetailMessageList(
      WxMaB2bGetRetailMessageListRequest request) throws WxErrorException;
}
