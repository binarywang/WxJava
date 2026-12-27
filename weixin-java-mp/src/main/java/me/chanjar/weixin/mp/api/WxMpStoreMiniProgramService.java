package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.storemini.*;

/** 公众号门店小程序管理，独立于旧版 POI 门店服务。 */
public interface WxMpStoreMiniProgramService {

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_getwxastorecatelist.html">拉取门店小程序类目</a>。
   *
   * @return 拉取门店小程序类目响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreCategoryResult getMerchantCategory() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_applywxastore.html">创建门店小程序</a>。
   *
   * @param request 创建门店小程序参数
   * @return 创建门店小程序响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreMiniResult applyMerchant(WxMpStoreApplyMerchantRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_getwxastoreauditinfo.html">获取门店小程序审核结果</a>。
   *
   * @param auditId 审核单 ID，传 null 时按官方示例省略该参数
   * @return 获取门店小程序审核结果响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreMerchantAuditResult getMerchantAuditInfo(Long auditId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_modifywxastore.html">修改门店小程序信息</a>。
   *
   * @param request 修改门店小程序信息参数
   * @return 修改门店小程序信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreMiniResult modifyMerchant(WxMpStoreModifyMerchantRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_getdistrictlist.html">获取省市区信息</a>。
   *
   * @return 获取省市区信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreDistrictResult getDistrict() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_poilistsearch.html">搜索门店地图信息</a>。
   *
   * @param request 搜索门店地图信息参数
   * @return 搜索门店地图信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreSearchMapResult searchMapPoi(WxMpStoreSearchMapRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_createnewpoid.html">在地图中创建门店</a>。
   *
   * @param request 在地图中创建门店参数
   * @return 在地图中创建门店响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreCreateMapResult createMapPoi(WxMpStoreCreateMapRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_addentityshop.html">新增门店</a>。
   *
   * @param request 新增门店参数
   * @return 新增门店响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreChangeResult addStore(WxMpStoreAddRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_newgetpoi.html">获取门店详情</a>。
   *
   * @param poiId 门店 ID
   * @return 获取门店详情响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreInfoResult getStoreInfo(String poiId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_newgetpoilist.html">获取门店列表</a>。
   *
   * @param offset 从 0 开始的偏移量
   * @param limit 查询数量
   * @return 获取门店列表响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStorePageResult getStoreList(int offset, int limit) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_newdelpoi.html">删除门店</a>。
   *
   * @param poiId 门店 ID
   * @return 删除门店响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreMiniResult deleteStore(String poiId) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/service/api/stores/miniapp/api_newupdatepoi.html">更新门店信息</a>。
   *
   * @param request 更新门店信息参数
   * @return 更新门店信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  WxMpStoreChangeResult updateStore(WxMpStoreUpdateRequest request) throws WxErrorException;
}
