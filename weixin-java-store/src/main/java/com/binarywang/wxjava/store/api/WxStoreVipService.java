package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.vip.MiniappVipInfo;
import com.binarywang.wxjava.store.bean.vip.MiniappVipInfoResponse;
import com.binarywang.wxjava.store.bean.vip.MiniappVipListResponse;
import com.binarywang.wxjava.store.bean.vip.MiniappVipShopListResponse;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.vip.VipInfoResponse;
import com.binarywang.wxjava.store.bean.vip.VipListParam;
import com.binarywang.wxjava.store.bean.vip.VipListResponse;
import com.binarywang.wxjava.store.bean.vip.VipScoreFlowRecordParam;
import com.binarywang.wxjava.store.bean.vip.VipScoreFlowRecordResponse;
import com.binarywang.wxjava.store.bean.vip.VipScoreResponse;
import com.binarywang.wxjava.store.bean.vip.VipWxaInfoResponse;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店会员功能接口。
 * 小程序会员方法须在使用小程序凭证配置的独立服务实例上调用。服务商代调用时使用对应小程序的授权令牌。
 *
 * @author <a href="https://github.com/asushiye">aushiye</a>
 * @link <a href="https://developers.weixin.qq.com/doc/channels/API/vip/access_guide.html">会员功能接口文档</a>
 */
public interface WxStoreVipService {
  /** 拉取用户详情 */
  // String VIP_USER_INFO_URL = "https://api.weixin.qq.com/channels/ec/vip/user/info/get";
  // /** 拉取用户列表 */
  // String VIP_USER_LIST_URL = "https://api.weixin.qq.com/channels/ec/vip/user/list/get";
  //
  // /** 获取用户积分 */
  // String VIP_SCORE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/get";
  // /** 增加用户积分 */
  // String SCORE_INCREASE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/increase";
  // /** 减少用户积分 */
  // String SCORE_DECREASE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/decrease";
  //
  // /** 更新用户等级 */
  // String GRADE_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/grade/update";


  /**
   * 获取用户详情
   *
   * @param openId          the open id
   * @param needPhoneNumber the need phone number
   * @return the vip info
   * @throws WxErrorException the wx error exception
   */
  VipInfoResponse getVipInfo(String openId, Boolean needPhoneNumber) throws WxErrorException;


  /**
   * 获取用户积分
   *
   * @param needPhoneNumber the need phone number
   * @param pageNum         the page num
   * @param pageSize        the page size
   * @return the vip list
   * @throws WxErrorException the wx error exception
   */
  VipListResponse getVipList(Boolean needPhoneNumber, Integer pageNum, Integer pageSize) throws WxErrorException;

  /**
   * 获取用户积分
   *
   * @param openId the open id
   * @return the vip score
   * @throws WxErrorException the wx error exception
   */
  VipScoreResponse getVipScore(String openId) throws WxErrorException;

  /**
   * 增加用户积分
   *
   * @param openId    the open id
   * @param score     the score
   * @param remark    the remark
   * @param requestId the request id
   * @return the wx channel base response
   * @throws WxErrorException the wx error exception
   */
  WxStoreBaseResponse increaseVipScore(String openId, String score, String remark, String requestId) throws WxErrorException;

  /**
   * 减少用户积分
   *
   * @param openId    the open id
   * @param score     the score
   * @param remark    the remark
   * @param requestId the request id
   * @return the wx channel base response
   * @throws WxErrorException the wx error exception
   */
  WxStoreBaseResponse decreaseVipScore(String openId, String score, String remark, String requestId) throws WxErrorException;

  /**
   * 更新用户等级
   *
   * @param openId the open id
   * @param score  the score
   * @return the wx channel base response
   * @throws WxErrorException the wx error exception
   */
  WxStoreBaseResponse updateVipGrade(String openId, Integer score) throws WxErrorException;


  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_adduserinfo.html">新增小程序会员</a>。
   *
   * @param sessionId 小店传递给小程序的会话 ID，有效期 10 分钟
   * @param openId 用户在小程序下的 OpenID
   * @param info 小程序定义的会员身份及可选会员 ID
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse addMiniappVip(String sessionId, String openId, MiniappVipInfo info) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_updateuserinfo.html">更新小程序会员</a>。
   *
   * @param openId 用户在小程序下的 OpenID
   * @param info 小程序定义的会员身份及可选会员 ID
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse updateMiniappVip(String openId, MiniappVipInfo info) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_getuserinfo.html">获取小程序会员</a>。
   *
   * @param openId 用户在小程序下的 OpenID
   * @return 小程序会员身份和已关联小店
   * @throws WxErrorException 微信接口调用失败
   */
  default MiniappVipInfoResponse getMiniappVip(String openId) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_getuserlist.html">获取小程序会员列表</a>。
   *
   * @param offset 分页偏移量
   * @param limit 本次读取数量
   * @return 小程序会员列表
   * @throws WxErrorException 微信接口调用失败
   */
  default MiniappVipListResponse listMiniappVips(long offset, int limit) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_deluserinfo.html">删除小程序会员</a>。
   *
   * @param openId 用户在小程序下的 OpenID
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse deleteMiniappVip(String openId) throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/wxa/api_v3_wxa_getshoplist.html">获取小程序关联小店列表</a>。
   *
   * @return 已关联的小店 AppID 列表
   * @throws WxErrorException 微信接口调用失败
   */
  default MiniappVipShopListResponse listMiniappVipShops() throws WxErrorException {
    throw new UnsupportedOperationException();
  }

  /**
   * 获取用户积分流水.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/vip/api_getuserscoreflowrecord.html">获取用户积分流水</a>
   * </p>
   *
   * @param param 查询参数（含 openid、pageNum 与 pageSize）
   * @return 积分流水列表与总记录数
   * @throws IllegalArgumentException param、openid为空或pageNum/pageSize小于1时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default VipScoreFlowRecordResponse getVipScoreFlowRecord(VipScoreFlowRecordParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getVipScoreFlowRecord is not implemented");
  }

  /**
   * 获取用户积分流水.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/vip/api_getuserscoreflowrecord.html">获取用户积分流水</a>
   * </p>
   *
   * @param openId   用户 openid（必填）
   * @param pageNum  当前页，从 1 开始（必填）
   * @param pageSize 每页数量（必填，正整数）
   * @return 积分流水列表与总记录数
   * @throws IllegalArgumentException openId为空或pageNum/pageSize小于1时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default VipScoreFlowRecordResponse getVipScoreFlowRecord(String openId, Integer pageNum, Integer pageSize)
    throws WxErrorException {
    VipScoreFlowRecordParam param = new VipScoreFlowRecordParam();
    param.setOpenid(openId);
    param.setPageNum(pageNum);
    param.setPageSize(pageSize);
    return getVipScoreFlowRecord(param);
  }

  /**
   * 小店获取关联小程序信息.
   * <p>
   * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/wxamember/shop/api_v3_getwxainfo.html">小店获取关联小程序信息</a>
   * </p>
   *
   * @return 关联小程序信息及上线状态
   * @throws WxErrorException 微信接口调用失败
   */
  default VipWxaInfoResponse getVipWxaInfo() throws WxErrorException {
    throw new UnsupportedOperationException("getVipWxaInfo is not implemented");
  }

  /**
   * 获取会员用户列表（支持 last_id 深度游标分页）.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/channels/ec/vip/user/list/get?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/vip/api_getuserlist.html
   * </pre>
   *
   * @param param 查询参数
   * @return 会员用户列表响应
   * @throws WxErrorException 微信接口调用失败
   */
  default VipListResponse getVipList(VipListParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getVipList(VipListParam) is not implemented");
  }
}
