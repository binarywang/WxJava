package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfGetBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfListBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfRegisterBusinessResponse;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfGetBusinessRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfRegisterBusinessRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfTypingRequest;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfUpdateBusinessRequest;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfInfo;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfOnlineList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfSession;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfSessionList;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfAccountRequest;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * <pre>
 * 小程序客服管理接口.
 * 不同于 WxMaCustomserviceWorkService (企业微信客服绑定) 和 WxMaMsgService.sendKefuMsg (发送客服消息),
 * 此接口专门处理小程序客服账号管理、会话管理等功能。
 * 
 * 注意：小程序客服管理接口与公众号客服管理接口在API端点和功能上有所不同。
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxMaKefuService {

  /**
   * <pre>
   * 获取客服基本信息
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_getkflist.html">获取所有客服账号</a>
   * 接口url格式：https://api.weixin.qq.com/cgi-bin/customservice/getkflist?access_token=ACCESS_TOKEN
   * </pre>
   *
   * @return 客服列表
   * @throws WxErrorException 异常
   */
  WxMaKfList kfList() throws WxErrorException;

  /**
   * 获取所有客服账号（支持按客服子商户 business_id 查询）.
   *
   * @param businessId 客服子商户的 business_id，普通小程序客服传 null
   * @return 客服列表
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_getkflist.html">获取所有客服账号</a>
   */
  default WxMaKfList kfList(String businessId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 kfList(businessId)");
  }

  /**
   * <pre>
   * 添加客服账号
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.addKfAccount.html">添加客服账号</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfaccount/add?access_token=ACCESS_TOKEN
   * </pre>
   *
   * @param request 客服账号信息
   * @return 是否成功
   * @throws WxErrorException 异常
   */
  boolean kfAccountAdd(WxMaKfAccountRequest request) throws WxErrorException;

  /**
   * <pre>
   * 修改客服账号
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.updateKfAccount.html">修改客服账号</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfaccount/update?access_token=ACCESS_TOKEN
   * </pre>
   *
   * @param request 客服账号信息
   * @return 是否成功
   * @throws WxErrorException 异常
   */
  boolean kfAccountUpdate(WxMaKfAccountRequest request) throws WxErrorException;

  /**
   * <pre>
   * 删除客服账号
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.deleteKfAccount.html">删除客服账号</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfaccount/del?access_token=ACCESS_TOKEN&kf_account=KFACCOUNT
   * </pre>
   *
   * @param kfAccount 客服账号
   * @return 是否成功
   * @throws WxErrorException 异常
   */
  boolean kfAccountDel(String kfAccount) throws WxErrorException;

  /**
   * 删除客服账号（POST JSON，支持按客服子商户 business_id 删除）.
   *
   * @param kfAccount 完整客服账号（格式：账号前缀@公众号微信号）
   * @param businessId 客服子商户的 business_id，普通账号可传 null
   * @return 是否成功
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_delkfaccount.html">删除客服账号</a>
   */
  default boolean kfAccountDel(String kfAccount, String businessId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 kfAccountDel(kfAccount, businessId)");
  }

  /**
   * <pre>
   * 创建会话
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.createSession.html">创建会话</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfsession/create?access_token=ACCESS_TOKEN
   * </pre>
   *
   * @param openid 用户openid
   * @param kfAccount 客服账号
   * @return 是否成功
   * @throws WxErrorException 异常
   */
  boolean kfSessionCreate(String openid, String kfAccount) throws WxErrorException;

  /**
   * <pre>
   * 关闭会话
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.closeSession.html">关闭会话</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfsession/close?access_token=ACCESS_TOKEN
   * </pre>
   *
   * @param openid 用户openid
   * @param kfAccount 客服账号
   * @return 是否成功
   * @throws WxErrorException 异常
   */
  boolean kfSessionClose(String openid, String kfAccount) throws WxErrorException;

  /**
   * <pre>
   * 获取客户的会话状态
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.getSession.html">获取客户的会话状态</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfsession/getsession?access_token=ACCESS_TOKEN&openid=OPENID
   * </pre>
   *
   * @param openid 用户openid
   * @return 会话信息
   * @throws WxErrorException 异常
   */
  WxMaKfSession kfSessionGet(String openid) throws WxErrorException;

  /**
   * <pre>
   * 获取客服的会话列表
   * 详情请见：<a href="https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/customer-service/customerServiceMessage.getSessionList.html">获取客服的会话列表</a>
   * 接口url格式：https://api.weixin.qq.com/customservice/kfsession/getsessionlist?access_token=ACCESS_TOKEN&kf_account=KFACCOUNT
   * </pre>
   *
   * @param kfAccount 客服账号
   * @return 会话列表
   * @throws WxErrorException 异常
   */
  WxMaKfSessionList kfSessionList(String kfAccount) throws WxErrorException;

  /**
   * 设置小程序用户看到的客服输入状态。
   *
   * @param request 用户 OpenID、输入命令和可选子商户
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_typing.html">微信官方文档</a>
   */
  default WxMaBaseResponse setTyping(WxMaKfTypingRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setTyping");
  }

  /**
   * 设置客服管理员。
   *
   * @param kfOpenid 客服账号的 OpenID
   * @param businessId 子商户 ID，普通客服账号传 null
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_setkfadmin.html">微信官方文档</a>
   */
  default WxMaBaseResponse setKfAdmin(String kfOpenid, String businessId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 setKfAdmin");
  }

  /**
   * 取消客服管理员。
   *
   * @param kfOpenid 客服账号的 OpenID
   * @param businessId 子商户 ID，普通客服账号传 null
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_cancelkfadmin.html">微信官方文档</a>
   */
  default WxMaBaseResponse cancelKfAdmin(String kfOpenid, String businessId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 cancelKfAdmin");
  }

  /**
   * 创建客服子商户。
   *
   * @param request 账号名、昵称、头像及转发设置
   * @return 分配的商户 ID
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-management/api_registerbusiness.html">微信官方文档</a>
   */
  default WxMaKfRegisterBusinessResponse registerBusiness(WxMaKfRegisterBusinessRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 registerBusiness");
  }

  /**
   * 更新客服子商户的昵称或头像。
   *
   * @param request 子商户 ID 和需要更新的字段
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-management/api_updatebusiness.html">微信官方文档</a>
   */
  default WxMaBaseResponse updateBusiness(WxMaKfUpdateBusinessRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 updateBusiness");
  }

  /**
   * 按商户 ID 或账号名查询客服子商户。
   *
   * @param request 子商户 ID 或账号名
   * @return 子商户资料
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-management/api_getbusiness.html">微信官方文档</a>
   */
  default WxMaKfGetBusinessResponse getBusiness(WxMaKfGetBusinessRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getBusiness");
  }

  /**
   * 分页查询客服子商户。页面实际记录数小于 count 时已到末页。
   *
   * @param offset 分页偏移，从 0 开始
   * @param count 分页大小，最多 200
   * @return 当前页的子商户资料
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-management/api_listbusiness.html">微信官方文档</a>
   */
  default WxMaKfListBusinessResponse listBusiness(int offset, int count) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 listBusiness");
  }

  /**
   * 获取在线客服列表（普通小程序客服）.
   *
   * @return 在线客服列表
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_getonlinekflist.html">微信官方文档</a>
   */
  default WxMaKfOnlineList kfOnlineList() throws WxErrorException {
    return kfOnlineList(null);
  }

  /**
   * 获取在线客服列表（支持按客服子商户 ID 查询）.
   *
   * @param businessId 客服子商户的 business_id，普通小程序客服传 null
   * @return 在线客服列表
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/kf-mgnt/kf-message/api_getonlinekflist.html">微信官方文档</a>
   */
  default WxMaKfOnlineList kfOnlineList(String businessId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 kfOnlineList");
  }
}
