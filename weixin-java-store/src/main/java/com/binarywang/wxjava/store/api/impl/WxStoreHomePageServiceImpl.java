package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.HomePage.*;


import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreHomePageService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.home.background.BackgroundApplyResponse;
import com.binarywang.wxjava.store.bean.home.background.BackgroundGetResponse;
import com.binarywang.wxjava.store.bean.home.banner.BannerApplyParam;
import com.binarywang.wxjava.store.bean.home.banner.BannerApplyResponse;
import com.binarywang.wxjava.store.bean.home.banner.BannerGetResponse;
import com.binarywang.wxjava.store.bean.home.banner.BannerInfo;
import com.binarywang.wxjava.store.bean.home.tree.TreeProductEditInfo;
import com.binarywang.wxjava.store.bean.home.tree.TreeProductEditParam;
import com.binarywang.wxjava.store.bean.home.tree.TreeProductListInfo;
import com.binarywang.wxjava.store.bean.home.tree.TreeProductListParam;
import com.binarywang.wxjava.store.bean.home.tree.TreeProductListResponse;
import com.binarywang.wxjava.store.bean.home.tree.TreeShowGetResponse;
import com.binarywang.wxjava.store.bean.home.tree.TreeShowInfo;
import com.binarywang.wxjava.store.bean.home.tree.TreeShowParam;
import com.binarywang.wxjava.store.bean.home.tree.TreeShowSetResponse;
import com.binarywang.wxjava.store.bean.home.window.WindowProductIndexParam;
import com.binarywang.wxjava.store.bean.home.window.WindowProductListParam;
import com.binarywang.wxjava.store.bean.home.window.WindowProductSetting;
import com.binarywang.wxjava.store.bean.home.window.WindowProductSettingResponse;
import com.binarywang.wxjava.store.util.ResponseUtils;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店 主页管理相关接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreHomePageServiceImpl implements WxStoreHomePageService {

  /** 微信小店服务 */
  private final BaseWxStoreServiceImpl<?, ?> storeService;

  public WxStoreHomePageServiceImpl(BaseWxStoreServiceImpl<?, ?> storeService) {
    this.storeService = storeService;
  }


  @Override
  public WxStoreBaseResponse addTreeProduct(TreeProductEditInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("info不能为空");
    }
    TreeProductEditParam param = new TreeProductEditParam(info);
    String resJson = storeService.post(ADD_TREE_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse delTreeProduct(TreeProductEditInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("info不能为空");
    }
    TreeProductEditParam param = new TreeProductEditParam(info);
    String resJson = storeService.post(DEL_TREE_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public TreeProductListResponse getTreeProductList(TreeProductListInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("info不能为空");
    }
    TreeProductListParam param = new TreeProductListParam(info);
    String resJson = storeService.post(LIST_TREE_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, TreeProductListResponse.class);
  }

  @Override
  public TreeShowSetResponse setShowTree(TreeShowInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("info不能为空");
    }
    TreeShowParam param = new TreeShowParam(info);
    String resJson = storeService.post(SET_SHOW_TREE_URL, param);
    return ResponseUtils.decode(resJson, TreeShowSetResponse.class);
  }

  @Override
  public TreeShowGetResponse getShowTree() throws WxErrorException {
    String resJson = storeService.post(GET_SHOW_TREE_URL, "{}");
    return ResponseUtils.decode(resJson, TreeShowGetResponse.class);
  }

  @Override
  public WindowProductSettingResponse listWindowProduct(Integer pageSize, String nextKey) throws WxErrorException {
    WindowProductListParam param = new WindowProductListParam(pageSize, nextKey);
    String resJson = storeService.post(LIST_WINDOW_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WindowProductSettingResponse.class);
  }

  @Override
  public WxStoreBaseResponse reorderWindowProduct(String productId, Integer indexNum) throws WxErrorException {
    if (StringUtils.isBlank(productId) || indexNum == null) {
      throw new IllegalArgumentException("productId与indexNum不能为空");
    }
    WindowProductIndexParam param = new WindowProductIndexParam(productId, indexNum);
    String resJson = storeService.post(REORDER_WINDOW_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse hideWindowProduct(String productId, Integer setHide) throws WxErrorException {
    if (StringUtils.isBlank(productId) || setHide == null) {
      throw new IllegalArgumentException("productId与setHide不能为空");
    }
    WindowProductSetting param = new WindowProductSetting();
    param.setProductId(productId);
    param.setSetHide(setHide);
    String resJson = storeService.post(HIDE_WINDOW_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse topWindowProduct(String productId, Integer setTop) throws WxErrorException {
    if (StringUtils.isBlank(productId) || setTop == null) {
      throw new IllegalArgumentException("productId与setTop不能为空");
    }
    WindowProductSetting param = new WindowProductSetting();
    param.setProductId(productId);
    param.setSetTop(setTop);
    String resJson = storeService.post(TOP_WINDOW_PRODUCT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public BackgroundApplyResponse applyBackground(String imgUrl) throws WxErrorException {
    if (StringUtils.isBlank(imgUrl)) {
      throw new IllegalArgumentException("imgUrl不能为空");
    }
    String paramJson = GsonHelper.buildJsonObject("img_url", imgUrl).toString();
    String resJson = storeService.post(APPLY_BACKGROUND_URL, paramJson);
    return ResponseUtils.decode(resJson, BackgroundApplyResponse.class);
  }

  @Override
  public BackgroundGetResponse getBackground() throws WxErrorException {
    String resJson = storeService.post(GET_BACKGROUND_URL, "{}");
    return ResponseUtils.decode(resJson, BackgroundGetResponse.class);
  }

  @Override
  public WxStoreBaseResponse cancelBackground(Integer applyId) throws WxErrorException {
    if (applyId == null) {
      throw new IllegalArgumentException("applyId不能为空");
    }
    JsonObject req = new JsonObject();
    req.addProperty("apply_id", applyId);
    String resJson = storeService.post(CANCEL_BACKGROUND_URL, req.toString());
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse removeBackground() throws WxErrorException {
    String resJson = storeService.post(REMOVE_BACKGROUND_URL, "{}");
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public BannerApplyResponse applyBanner(BannerInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("BannerInfo不能为空");
    }
    BannerApplyParam param = new BannerApplyParam(info);
    String resJson = storeService.post(APPLY_BANNER_URL, param);
    return ResponseUtils.decode(resJson, BannerApplyResponse.class);
  }

  @Override
  public BannerGetResponse getBanner() throws WxErrorException {
    String resJson = storeService.post(GET_BANNER_URL, "{}");
    return ResponseUtils.decode(resJson, BannerGetResponse.class);
  }

  @Override
  public WxStoreBaseResponse cancelBanner(Integer applyId) throws WxErrorException {
    if (applyId == null) {
      throw new IllegalArgumentException("applyId不能为空");
    }
    JsonObject req = new JsonObject();
    req.addProperty("apply_id", applyId);
    String resJson = storeService.post(CANCEL_BANNER_URL, req.toString());
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse removeBanner() throws WxErrorException {
    String resJson = storeService.post(REMOVE_BANNER_URL, "{}");
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }
}
