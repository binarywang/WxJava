package com.binarywang.wxjava.store.constant;

import lombok.experimental.UtilityClass;

/**
 * 微信小店接口地址常量
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@UtilityClass
public class WxStoreApiUrlConstants {

  /** 优选联盟商品推广。 */
  public interface LeagueProduct {
    String BATCH_ADD_HEAD_SUPPLIER_ITEMS = "https://api.weixin.qq.com/channels/ec/league/item/headsupplier/batchadd";
    String LIST_PROMOTION_PLANS = "https://api.weixin.qq.com/channels/ec/league/promotion/plan/list";
    String LIST_PROMOTION_TALENTS = "https://api.weixin.qq.com/channels/ec/league/promotion/talent/list";
    /** 获取带货者商品数据列表 */
    String GET_TALENT_PRODUCT_DATA_LIST = "https://api.weixin.qq.com/channels/ec/league/talent/getproductdatalist";
    /** 编辑带货者 */
    String UPDATE_TALENT = "https://api.weixin.qq.com/channels/ec/league/talent/update";
    /** 获取带货者详情信息 */
    String GET_PROMOTER = "https://api.weixin.qq.com/channels/ec/league/promoter/get";
    /** 获取带货者列表 */
    String LIST_PROMOTERS = "https://api.weixin.qq.com/channels/ec/league/promoter/list/get";
    /** 批量新增联盟商品 */
    String BATCH_ADD_LEAGUE_ITEMS = "https://api.weixin.qq.com/channels/ec/league/item/batchadd";
    /** 获取联盟推广计划详情 */
    String GET_LEAGUE_ITEM = "https://api.weixin.qq.com/channels/ec/league/item/get";
    /** 获取联盟商品列表 */
    String LIST_LEAGUE_ITEMS = "https://api.weixin.qq.com/channels/ec/league/item/list/get";
    /** 更新联盟推广计划信息 */
    String UPDATE_LEAGUE_ITEM = "https://api.weixin.qq.com/channels/ec/league/item/upd";
  }

  /** 小店合作送礼。 */
  public interface Present {
    String LIST_ACTIVITIES = "https://api.weixin.qq.com/channels/ec/b2c/activity/list/promoter/get";
    String GET_ACTIVITY = "https://api.weixin.qq.com/channels/ec/b2c/activity/info/promoter/get";
    String SET_RECEIVER = "https://api.weixin.qq.com/channels/ec/order/presentorder/receiver/set";
    String CREATE_ORDER = "https://api.weixin.qq.com/channels/ec/order/presentorder/create";
    String LIST_ORDERS = "https://api.weixin.qq.com/channels/ec/order/presentlist/get";
    String LIST_RECEIVER_ORDERS = "https://api.weixin.qq.com/channels/ec/order/receiverorderlist/get";
    String GET_ORDER = "https://api.weixin.qq.com/channels/ec/order/present/get";
    String SET_WISH_MESSAGE = "https://api.weixin.qq.com/channels/ec/order/presentorder/wishmessage/set";
  }

  /**
   * 获取access_token.
   */
  public static final String GET_ACCESS_TOKEN_URL =
    "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";

  /**
   * 获取Stable access_token.
   */
  public static final String GET_STABLE_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/stable_token";

  /** 基础接口 */
  public interface Basics {
    /** 查询 API 调用额度。 */
    String GET_API_QUOTA = "https://api.weixin.qq.com/cgi-bin/openapi/quota/get";
    /** 查询 rid 信息。 */
    String GET_RID_INFO = "https://api.weixin.qq.com/cgi-bin/openapi/rid/get";
    /** 重置指定接口调用次数。 */
    String CLEAR_API_QUOTA = "https://api.weixin.qq.com/cgi-bin/openapi/quota/clear";
    /** 重置 API 调用次数。 */
    String CLEAR_QUOTA = "https://api.weixin.qq.com/cgi-bin/clear_quota";
    /** 使用 AppSecret 重置 API 调用次数。 */
    String CLEAR_QUOTA_BY_APPSECRET = "https://api.weixin.qq.com/cgi-bin/clear_quota/v2";
    /** 网络通信检测。 */
    String CALLBACK_CHECK = "https://api.weixin.qq.com/cgi-bin/callback/check";
    /** 获取微信 API 服务器 IP。 */
    String GET_API_DOMAIN_IP = "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip";
    /** 获取微信推送服务器 IP。 */
    String GET_CALLBACK_IP = "https://api.weixin.qq.com/cgi-bin/getcallbackip";

    /** 获取店铺基本信息 */
    String GET_SHOP_INFO = "https://api.weixin.qq.com/channels/ec/basics/info/get";
    /** 上传图片 */
    String IMG_UPLOAD_URL = "https://api.weixin.qq.com/shop/ec/basics/img/upload";
    String IMG_UPLOAD_V2_URL = "https://api.weixin.qq.com/shop/ec/basics/img/uploadv2";
    String VIDEO_INIT_UPLOAD = "https://api.weixin.qq.com/shop/ec/basics/video/initupload";
    String VIDEO_UPLOAD_PART = "https://api.weixin.qq.com/shop/ec/basics/video/uploadpart";
    String VIDEO_FINISH_UPLOAD = "https://api.weixin.qq.com/shop/ec/basics/video/finishupload";
    String VIDEO_GET_PLAY_INFO = "https://api.weixin.qq.com/shop/ec/basics/video/getplayinfo";
    /** 上传资质图片 */
    String UPLOAD_QUALIFICATION_FILE = "https://api.weixin.qq.com/shop/ec/basics/qualification/upload";
    /** 下载图片 */
    String GET_IMG_URL = "https://api.weixin.qq.com/channels/ec/basics/media/get";
    /** 获取地址编码 */
    String GET_ADDRESS_CODE = "https://api.weixin.qq.com/channels/ec/basics/addresscode/get";
    /** 获取店铺H5链接 */
    String GET_SHOP_H5URL = "https://api.weixin.qq.com/channels/ec/basics/shop/h5url/get";
    /** 获取店铺二维码 */
    String GET_SHOP_QRCODE = "https://api.weixin.qq.com/channels/ec/basics/shop/qrcode/get";
    /** 获取店铺口令 */
    String GET_SHOP_TAGLINK = "https://api.weixin.qq.com/channels/ec/basics/shop/taglink/get";
  }

  /** 收藏管理相关接口 */
  public interface Favorite {

    /** 获取店铺收藏的人数 */
    String GET_FAVORITE_COUNT = "https://api.weixin.qq.com/channels/ec/favorites/count/get";
  }

  /** 商家客服相关接口 */
  public interface Kf {
    String GET_TICKET_CLASS_CONFIG = "https://api.weixin.qq.com/channels/ec/platformkf/getticketclassconfig";
    String GET_MCH_TICKET_LIST = "https://api.weixin.qq.com/channels/ec/platformkf/getmchticketlist";
    String GET_MCH_TICKET_DETAIL = "https://api.weixin.qq.com/channels/ec/platformkf/getmchticketdetail";
    String OPERATE_MCH_TICKET = "https://api.weixin.qq.com/channels/ec/platformkf/operatemchticket";

    /** 上传客服素材 */
    String COS_UPLOAD_URL = "https://api.weixin.qq.com/channels/ec/commkf/cosupload";
    /** 发送客服消息 */
    String SEND_MSG_URL = "https://api.weixin.qq.com/channels/ec/commkf/sendmsg";
  }

  /** 商品类目相关接口 */
  public interface Category {

    /** 获取所有的类目 */
    String LIST_ALL_CATEGORY_URL = "https://api.weixin.qq.com/shop/ec/category/all";
    /** 获取类目详情 */
    String GET_CATEGORY_DETAIL_URL = "https://api.weixin.qq.com/shop/ec/category/detail";
    /** 获取可用的子类目详情 */
    String AVAILABLE_CATEGORY_URL = "https://api.weixin.qq.com/channels/ec/category/availablesoncategories/get";
    /** 上传类目资质 */
    String ADD_CATEGORY_URL = "https://api.weixin.qq.com/channels/ec/category/add";
    /** 获取类目审核结果 */
    String GET_CATEGORY_AUDIT_URL = "https://api.weixin.qq.com/channels/ec/category/audit/get";
    /** 取消类目提审 */
    String CANCEL_CATEGORY_AUDIT_URL = "https://api.weixin.qq.com/shop/ec/category/audit/cancel";
    /** 获取账号申请通过的类目和资质信息 */
    String LIST_PASS_CATEGORY_URL = "https://api.weixin.qq.com/channels/ec/category/list/get";
    /** 获取店铺的类目权限列表 */
    String LIST_RELATION_CATEGORY_URL = "https://api.weixin.qq.com/shop/ec/category/get_category_relation_list";
    /** 获取店铺的类目审核单列表 */
    String LIST_BIZ_CAT_FLOW_URL = "https://api.weixin.qq.com/shop/ec/category/getbizcatflowlist";
    /** 获取店铺的类目审核单详情 */
    String GET_BIZ_CAT_FLOW_DETAIL_URL = "https://api.weixin.qq.com/shop/ec/category/getbizcatflowdetail";
    /** 获取店铺的类目权限详情 */
    String GET_CATEGORY_RELATION_DETAIL_URL = "https://api.weixin.qq.com/shop/ec/category/get_category_relation_detail";
    /** 获取保证金类目规则 */
    String GET_CATEGORY_RULE_URL = "https://api.weixin.qq.com/shop/ec/category/getcategoryrule?rule_id=1";
    /** 获取类目下商品发布规则 */
    String GET_CATEGORY_PRODUCT_RULE_URL = "https://api.weixin.qq.com/shop/ec/category/getcategoryproductrule";
  }

  /** 主页管理相关接口 */
  public interface HomePage {

    /** 添加分类关联的商品 */
    String ADD_TREE_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/classification/tree/product/add";
    /** 删除分类关联的商品 */
    String DEL_TREE_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/classification/tree/product/del";
    /** 获取分类关联的商品ID列表 */
    String LIST_TREE_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/classification/tree/product/get";
    /** 设置展示在店铺主页的商品分类 */
    String SET_SHOW_TREE_URL = "https://api.weixin.qq.com/channels/ec/store/classification/tree/set";
    /** 获取在店铺主页展示的商品分类 */
    String GET_SHOW_TREE_URL = "https://api.weixin.qq.com/channels/ec/store/classification/tree/get";

    /** 获取主页展示商品列表 */
    String LIST_WINDOW_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/window/product/list/get";
    /** 重新排序主页展示商品 */
    String REORDER_WINDOW_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/window/product/reorder";
    /** 隐藏小店主页商品 */
    String HIDE_WINDOW_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/window/product/hide";
    /** 置顶小店主页商品 */
    String TOP_WINDOW_PRODUCT_URL = "https://api.weixin.qq.com/channels/ec/store/window/product/settop";

    /** 提交主页背景图申请 */
    String APPLY_BACKGROUND_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/background/apply/submit";
    /** 查询主页背景图 */
    String GET_BACKGROUND_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/background/get";
    /** 撤销主页背景图申请 */
    String CANCEL_BACKGROUND_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/background/apply/cancel";
    /** 清空主页背景图并撤销流程中的申请 */
    String REMOVE_BACKGROUND_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/background/remove";

    /** 提交精选展示位申请 */
    String APPLY_BANNER_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/banner/apply/submit";
    /** 查询精选展示位 */
    String GET_BANNER_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/banner/get";
    /** 撤销精选展示位申请 */
    String CANCEL_BANNER_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/banner/apply/cancel";
    /** 清空精选展示位并撤销流程中的申请 */
    String REMOVE_BANNER_URL = "https://api.weixin.qq.com/channels/ec/basics/homepage/banner/remove";
  }

  /** 品牌资质相关接口 */
  public interface Brand {

    /** 获取品牌库列表 */
    String ALL_BRAND_URL = "https://api.weixin.qq.com/shop/ec/brand/all";
    /** 新增品牌资质 */
    String ADD_BRAND_URL = "https://api.weixin.qq.com/shop/ec/brand/add";
    /** 更新品牌资质 */
    String UPDATE_BRAND_URL = "https://api.weixin.qq.com/channels/ec/brand/update";
    /** 撤回品牌资质审核 */
    String CANCEL_BRAND_AUDIT_URL = "https://api.weixin.qq.com/shop/ec/brand/audit/cancel";
    /** 删除品牌资质 */
    String DELETE_BRAND_URL = "https://api.weixin.qq.com/channels/ec/brand/delete";
    /** 获取品牌资质申请详情 */
    String GET_BRAND_URL = "https://api.weixin.qq.com/channels/ec/brand/get";
    /** 获取品牌资质申请列表 */
    String LIST_BRAND_URL = "https://api.weixin.qq.com/channels/ec/brand/list/get";
    /** 获取生效中的品牌资质列表 */
    String LIST_BRAND_VALID_URL = "https://api.weixin.qq.com/channels/ec/brand/valid/list/get";
  }

  /** 商品操作相关接口 */
  public interface Spu {

    /** 添加商品 */
    String SPU_ADD_URL = "https://api.weixin.qq.com/channels/ec/product/add";
    /** 删除商品 */
    String SPU_DEL_URL = "https://api.weixin.qq.com/channels/ec/product/delete";
    /** 获取商品详情 */
    String SPU_GET_URL = "https://api.weixin.qq.com/channels/ec/product/get";
    /** 获取商品列表 */
    String SPU_LIST_URL = "https://api.weixin.qq.com/channels/ec/product/list/get";
    /** 更新商品 */
    String SPU_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/product/update";
    /** 更新商品 */
    String SPU_AUDIT_FREE_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/product/auditfree";
    /** 上架商品 */
    String SPU_LISTING_URL = "https://api.weixin.qq.com/channels/ec/product/listing";
    /** 下架商品 */
    String SPU_DELISTING_URL = "https://api.weixin.qq.com/channels/ec/product/delisting";
    /** 撤回商品审核 */
    String CANCEL_AUDIT_URL = "https://api.weixin.qq.com/channels/ec/product/audit/cancel";
    /** 获取商品H5短链 */
    String SPU_H5URL_URL = "https://api.weixin.qq.com/channels/ec/product/h5url/get";
    /** 获取商品二维码 */
    String SPU_QRCODE_URL = "https://api.weixin.qq.com/channels/ec/product/qrcode/get";
    /** 获取商品移动应用跳转 scheme 码 */
    String SPU_SCHEME_URL = "https://api.weixin.qq.com/channels/ec/product/scheme/get";
    /** 获取商品口令 */
    String SPU_TAGLINK_URL = "https://api.weixin.qq.com/channels/ec/product/taglink/get";
    /** 商品类目推荐 */
    String SPU_CATEGORY_CLASSIFY_URL = "https://api.weixin.qq.com/channels/ec/product/category/classify";
    /** 商品立即开售 */
    String SPU_BEGIN_TIMING_SALE_URL = "https://api.weixin.qq.com/channels/ec/product/begintimingsale";
    /** 取消商品开售 */
    String SPU_CANCEL_TIMING_SALE_URL = "https://api.weixin.qq.com/channels/ec/product/canceltimingsale";
    /** 站内外商品属性映射 */
    String SPU_EXTERNAL_PRODUCT_MAPPING_URL = "https://api.weixin.qq.com/channels/ec/product/externalproductmapping";
    /** 发品前校验 */
    String SPU_CATEGORY_PRE_CHECK_URL = "https://api.weixin.qq.com/channels/ec/product/categoryprecheck";
    /** 获取商品上架策略 */
    String SPU_AUDIT_STRATEGY_GET_URL = "https://api.weixin.qq.com/channels/ec/product/auditstrategy/get";
    /** 设置商品上架策略 */
    String SPU_AUDIT_STRATEGY_SET_URL = "https://api.weixin.qq.com/channels/ec/product/auditstrategy/set";
    /** 获取商品提审限额 */
    String SPU_GET_AUDIT_QUOTA_URL = "https://api.weixin.qq.com/channels/ec/product/getauditquota";
    /** 商品属性映射及推荐 */
    String SPU_EXTERNAL_PRODUCT_MAPPING_NEW_URL = "https://api.weixin.qq.com/channels/ec/product/externalproductmappingnew";
    /** 商品品牌推荐 */
    String SPU_PRODUCT_BRAND_RECOMMEND_URL = "https://api.weixin.qq.com/channels/ec/product/productbrandrecommend";
    /** 新增第三方货源信息 */
    String SPU_ADD_PRODUCT_THIRD_PARTY_SOURCE_URL = "https://api.weixin.qq.com/channels/ec/product/addproductthirdpartysource";
    /** 获取实时库存 */
    String SPU_GET_STOCK_URL = "https://api.weixin.qq.com/channels/ec/product/stock/get";
    /** 获取库存流水 */
    String SPU_GET_STOCK_FLOW_URL = "https://api.weixin.qq.com/channels/ec/product/stock/getflow";
    /** 获取实时库存 */
    String SPU_GET_STOCK_BATCH_URL = "https://api.weixin.qq.com/channels/ec/product/stock/batchget";
    /** 批量获取商品全量库存 */
    String SPU_GET_STOCK_BATCH_V2_URL = "https://api.weixin.qq.com/channels/ec/product/stock/batchgetv2";
    /** 更新商品库存 */
    String SPU_UPDATE_STOCK_URL = "https://api.weixin.qq.com/channels/ec/product/stock/update";
    /** 添加非卖商品 */
    String GIFT_PRODUCT_ADD_URL = "https://api.weixin.qq.com/channels/ec/product/gift/add";
    /** 更新非卖商品 */
    String GIFT_PRODUCT_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/product/gift/update";
    /** 在售商品转赠品 */
    String GIFT_PRODUCT_ON_SALE_SET_URL = "https://api.weixin.qq.com/channels/ec/product/gift/onsale/set";
    /** 获取赠品 */
    String GIFT_PRODUCT_GET_URL = "https://api.weixin.qq.com/channels/ec/product/gift/get";
    /** 获取赠品列表 */
    String GIFT_PRODUCT_LIST_URL = "https://api.weixin.qq.com/channels/ec/product/gift/list/get";
    /** 更新赠品库存 */
    String GIFT_PRODUCT_STOCK_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/product/gift/stock/update";
    /** 创建赠品活动 */
    String GIFT_ACTIVITY_ADD_URL = "https://api.weixin.qq.com/channels/ec/product/activity/add";
    /** 删除赠品活动 */
    String GIFT_ACTIVITY_DELETE_URL = "https://api.weixin.qq.com/channels/ec/product/activity/del";
    /** 停止赠品活动 */
    String GIFT_ACTIVITY_STOP_URL = "https://api.weixin.qq.com/channels/ec/product/activity/stop";
    /** 添加限时抢购任务 */
    String ADD_LIMIT_TASK_URL = "https://api.weixin.qq.com/channels/ec/product/limiteddiscounttask/add";
    /** 拉取限时抢购任务列表 */
    String LIST_LIMIT_TASK_URL = "https://api.weixin.qq.com/channels/ec/product/limiteddiscounttask/list/get";
    /** 停止限时抢购任务 */
    String STOP_LIMIT_TASK_URL = "https://api.weixin.qq.com/channels/ec/product/limiteddiscounttask/stop";
    /** 删除限时抢购任务 */
    String DELETE_LIMIT_TASK_URL = "https://api.weixin.qq.com/channels/ec/product/limiteddiscounttask/delete";
    /** 更新限时抢购任务 */
    String UPDATE_LIMIT_TASK_URL = "https://api.weixin.qq.com/channels/ec/product/limiteddiscounttask/update";
    /** 发品前校验 */
    String CATEGORY_PRE_CHECK_URL = "https://api.weixin.qq.com/channels/ec/product/categoryprecheck";
    /** 商品品牌推荐 */
    String PRODUCT_BRAND_RECOMMEND_URL = "https://api.weixin.qq.com/channels/ec/product/productbrandrecommend";
    /** 站内外商品属性映射 */
    String EXTERNAL_PRODUCT_MAPPING_URL = "https://api.weixin.qq.com/channels/ec/product/externalproductmapping";
    /** 商品属性映射及推荐 */
    String EXTERNAL_PRODUCT_MAPPING_NEW_URL =
      "https://api.weixin.qq.com/channels/ec/product/externalproductmappingnew";
    /** 商品立即开售 */
    String BEGIN_TIMING_SALE_URL = "https://api.weixin.qq.com/channels/ec/product/begintimingsale";
    /** 取消商品开售 */
    String CANCEL_TIMING_SALE_URL = "https://api.weixin.qq.com/channels/ec/product/canceltimingsale";
    /** 获取商品受限场景信息 */
    String GET_PRODUCT_RESTRICTED_INFO_URL = "https://api.weixin.qq.com/channels/ec/product/getproductrestrictedinfo";
  }

  /** 区域仓库 */
  public interface Warehouse {

    /** 添加区域仓库 */
    String ADD_WAREHOUSE_URL = "https://api.weixin.qq.com/channels/ec/warehouse/create";
    /** 获取区域仓库列表 */
    String LIST_WAREHOUSE_URL = "https://api.weixin.qq.com/channels/ec/warehouse/list/get";
    /** 获取区域仓库详情 */
    String GET_WAREHOUSE_URL = "https://api.weixin.qq.com/channels/ec/warehouse/get";
    /** 更新区域仓库详情 */
    String UPDATE_WAREHOUSE_URL = "https://api.weixin.qq.com/channels/ec/warehouse/detail/update";
    /** 批量增加覆盖区域 */
    String ADD_COVER_AREA_URL = "https://api.weixin.qq.com/channels/ec/warehouse/coverlocations/add";
    /** 批量删除覆盖区域 */
    String DELETE_COVER_AREA_URL = "https://api.weixin.qq.com/channels/ec/warehouse/coverlocations/del";
    /** 设置指定地址下的仓的优先级 */
    String SET_WAREHOUSE_PRIORITY_URL = "https://api.weixin.qq.com/channels/ec/warehouse/address/prioritysort/set";
    /** 获取指定地址下的仓的优先级 */
    String GET_WAREHOUSE_PRIORITY_URL = "https://api.weixin.qq.com/channels/ec/warehouse/address/prioritysort/get";
    /** 更新区域仓库存 */
    String UPDATE_WAREHOUSE_STOCK_URL = "https://api.weixin.qq.com/channels/ec/warehouse/stock/update";
    /** 获取区域仓库存 */
    String GET_WAREHOUSE_STOCK_URL = "https://api.weixin.qq.com/channels/ec/warehouse/stock/get";
  }

  /** 订单相关接口 */
  public interface Order {
    String DELIVERY_NEGOTIATION_SUBMIT_URL = "https://api.weixin.qq.com/channels/ec/order/deliverynegotiation/submit";
    String DELIVERY_NEGOTIATION_GET_URL = "https://api.weixin.qq.com/channels/ec/order/deliverynegotiation/result/get";
    String USER_BOOKING_LIST_URL = "https://api.weixin.qq.com/channels/ec/order/userbooking/list";
    String BLIND_BOX_ITEM_SET_URL = "https://api.weixin.qq.com/channels/ec/order/blindboxitem/set";


    /** 获取订单列表 */
    String ORDER_LIST_URL = "https://api.weixin.qq.com/channels/ec/order/list/get";
    /** 获取订单详情 */
    String ORDER_GET_URL = "https://api.weixin.qq.com/channels/ec/order/get";
    /** 更改订单价格 */
    String UPDATE_PRICE_URL = "https://api.weixin.qq.com/channels/ec/order/price/update";
    /** 修改订单备注 */
    String UPDATE_REMARK_URL = "https://api.weixin.qq.com/channels/ec/order/merchantnotes/update";
    /** 更修改订单地址 */
    String UPDATE_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/order/address/update";
    /** 修改物流信息 */
    String UPDATE_EXPRESS_URL = "https://api.weixin.qq.com/channels/ec/order/deliveryinfo/update";
    /** 同意用户修改收货地址申请 */
    String ACCEPT_ADDRESS_MODIFY_URL = "https://api.weixin.qq.com/channels/ec/order/addressmodify/accept";
    /** 拒绝用户修改收货地址申请 */
    String REJECT_ADDRESS_MODIFY_URL = "https://api.weixin.qq.com/channels/ec/order/addressmodify/reject";
    /** 订单搜索 */
    String ORDER_SEARCH_URL = "https://api.weixin.qq.com/channels/ec/order/search";
    /** 上传生鲜质检信息 */
    String UPLOAD_FRESH_INSPECT_URL = "https://api.weixin.qq.com/channels/ec/order/freshinspect/submit";
    /** 兑换虚拟号 */
    String VIRTUAL_TEL_NUMBER_URL = "https://api.weixin.qq.com/channels/ec/order/virtualtelnumber/get";
    /** 解码订单包含的敏感数据 */
    String DECODE_SENSITIVE_INFO_URL = "https://api.weixin.qq.com/channels/ec/order/sensitiveinfo/decode";
    /** 礼物订单新增备注信息 */
    String PRESENT_NOTE_ADD_URL = "https://api.weixin.qq.com/channels/ec/order/presentnote/add";
    /** 获取礼物单的子单列表 */
    String PRESENT_SUB_ORDER_GET_URL = "https://api.weixin.qq.com/channels/ec/order/presentsuborder/get";
    /** 获取待发货前更换sku待处理请求 */
    String PRE_SHIPMENT_CHANGE_SKU_GET_URL = "https://api.weixin.qq.com/channels/ec/order/preshipmentchangesku/get";
    /** 同意待发货前更换sku请求 */
    String PRE_SHIPMENT_CHANGE_SKU_APPROVE_URL = "https://api.weixin.qq.com/channels/ec/order/preshipmentchangesku/approve";
    /** 拒绝待发货前更换sku请求 */
    String PRE_SHIPMENT_CHANGE_SKU_REJECT_URL = "https://api.weixin.qq.com/channels/ec/order/preshipmentchangesku/reject";
    /** 申请查看订单真实号码 */
    String REAL_NUMBER_APPLY_URL = "https://api.weixin.qq.com/channels/ec/order/realnumber/apply";
    /** 查看订单真实号审核状态 */
    String REAL_NUMBER_VIEW_AUDIT_GET_URL = "https://api.weixin.qq.com/channels/ec/order/realnumberviewaudit/get";
    /** 订单再次申请虚拟号 */
    String VIRTUAL_NUMBER_APPLY_AGAIN_URL = "https://api.weixin.qq.com/channels/ec/order/virtualnumber/applyagain";
    /** 订单虚拟号延期 */
    String VIRTUAL_NUMBER_DELAY_URL = "https://api.weixin.qq.com/channels/ec/order/virtualnumber/delay";
    /** 订单补发货 */
    String DELIVERY_COMPENSATION_URL = "https://api.weixin.qq.com/channels/ec/order/delivery/compensation";
  }

  /** 虚拟号管理相关接口 */
  public interface PrivateNumber {

    /** 添加待认证的手机号 */
    String ADD_PHONE_URL = "https://api.weixin.qq.com/channels/ec/merchant/privatenumber/addphone";
    /** 获取短信验证码 */
    String SEND_VERIFY_CODE_URL = "https://api.weixin.qq.com/channels/ec/merchant/privatenumber/sendverifycode";
    /** 获取小店手机号认证状态 */
    String GET_PHONE_URL = "https://api.weixin.qq.com/channels/ec/merchant/privatenumber/getphone";
  }

  /** 售后相关接口 */
  public interface AfterSale {
    String EXCHANGEABLE_SKU_LIST_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getexchangeableskulist";
    String MERCHANT_RESHIP_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantreship";
    String MERCHANT_UPDATE_RESHIP_EXPRESS_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantupdatereshipexpress";
    String AFTER_SALE_REASONS_BY_ORDER_URL = "https://api.weixin.qq.com/channels/ec/aftersale/reason/getbyorder";

    String AFTER_SALE_GEN_AFTER_SALE_ORDER_URL = "https://api.weixin.qq.com/channels/ec/aftersale/genaftersaleorder";
    String AFTER_SALE_REFUND_PRICE_DIFF_URL = "https://api.weixin.qq.com/channels/ec/aftersale/refundpricediff";
    String AFTER_SALE_APPLY_VIRTUAL_TEL_NUM_URL = "https://api.weixin.qq.com/channels/ec/aftersale/applyvirtualtelnum";
    String AFTER_SALE_HANDLE_FAST_EXCHANGE_RECEIPT_URL = "https://api.weixin.qq.com/channels/ec/aftersale/handlefastexchangereceipt";
    String AFTER_SALE_GET_GUARANTEE_ORDER_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getguaranteeorder";
    String AFTER_SALE_MERCHANT_ACCEPT_GUARANTEE_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantacceptguarantee";
    String AFTER_SALE_MERCHANT_MODIFY_GUARANTEE_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantmodifyguarantee";
    String AFTER_SALE_MERCHANT_PROOF_GUARANTEE_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantproofguarantee";
    String AFTER_SALE_SYNC_WORK_ORDER_URL = "https://api.weixin.qq.com/channels/ec/aftersale/syncworkorder";

    /** 获取售后列表 */
    String AFTER_SALE_LIST_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getaftersalelist";
    /** 获取售后单 */
    String AFTER_SALE_GET_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getaftersaleorder";
    /** 同意售后 */
    String AFTER_SALE_ACCEPT_URL = "https://api.weixin.qq.com/channels/ec/aftersale/acceptapply";
    /** 拒绝售后 */
    String AFTER_SALE_REJECT_URL = "https://api.weixin.qq.com/channels/ec/aftersale/rejectapply";
    /** 上传退款凭证 */
    String AFTER_SALE_UPLOAD_URL = "https://api.weixin.qq.com/channels/ec/aftersale/uploadrefundcertificate";
    /** 获取全量售后原因*/
    String AFTER_SALE_REASON_GET_URL = "https://api.weixin.qq.com/channels/ec/aftersale/reason/get";
    /** 获取拒绝售后原因*/
    String AFTER_SALE_REJECT_REASON_GET_URL = "https://api.weixin.qq.com/channels/ec/aftersale/rejectreason/get";
    /** 换货发货*/
    String AFTER_SALE_ACCEPT_EXCHANGE_RESHIP_URL = "https://api.weixin.qq.com/channels/ec/aftersale/acceptexchangereship";
    /** 换货拒绝发货*/
    String AFTER_SALE_REJECT_EXCHANGE_RESHIP_URL = "https://api.weixin.qq.com/channels/ec/aftersale/rejectexchangereship";
    /** 商家协商*/
    String AFTER_SALE_MERCHANT_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantupdateaftersale";
    /** 获取保障单列表 */
    String GUARANTEE_ORDER_LIST_URL = "https://api.weixin.qq.com/channels/ec/aftersale/searchguaranteeorder";
    /** 获取保障单详情 */
    String GUARANTEE_ORDER_GET_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getguaranteeorder";
    /** 同意保障单申请 */
    String GUARANTEE_ORDER_ACCEPT_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantacceptguarantee";
    /** 商家协商保障单 */
    String GUARANTEE_ORDER_MODIFY_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantmodifyguarantee";
    /** 商家举证保障单 */
    String GUARANTEE_ORDER_PROOF_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantproofguarantee";
    /** 拒绝保障单申请 */
    String GUARANTEE_ORDER_REFUSE_URL = "https://api.weixin.qq.com/channels/ec/aftersale/merchantrefuseguarantee";
  }

  /** 纠纷相关接口 */
  public interface Complaint {

    /** 商家补充纠纷单留言 */
    String ADD_COMPLAINT_MATERIAL_URL = "https://api.weixin.qq.com/channels/ec/aftersale/addcomplaintmaterial";
    /** 商家举证 */
    String ADD_COMPLAINT_PROOF_URL = "https://api.weixin.qq.com/channels/ec/aftersale/addcomplaintproof";
    /** 获取纠纷单 */
    String GET_COMPLAINT_ORDER_URL = "https://api.weixin.qq.com/channels/ec/aftersale/getcomplaintorder";
  }

  /** 物流相关接口 */
  public interface Delivery {
    /** 获取快递公司列表 */
    String GET_DELIVERY_COMPANY_NEW_URL = "https://api.weixin.qq.com/channels/ec/order/deliverycompanylist/new/get";
    /** 获取快递公司列表（旧） */
    String GET_DELIVERY_COMPANY_URL = "https://api.weixin.qq.com/channels/ec/order/deliverycompanylist/get";
    /** 订单发货 */
    String DELIVERY_SEND_URL = "https://api.weixin.qq.com/channels/ec/order/delivery/send";
  }

  /** 电子面单相关接口 */
  public interface Ewaybill {
    /** 获取面单标准模板 */
    String GET_TEMPLATE_CONFIG_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/config";
    /** 新增面单模板 */
    String CREATE_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/create";
    /** 删除面单模板 */
    String DELETE_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/delete";
    /** 更新面单模板 */
    String UPDATE_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/update";
    /** 获取面单模板信息 */
    String GET_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/get";
    /** 根据模板ID获取面单模板信息 */
    String GET_TEMPLATE_BY_ID_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/template/getbyid";
    /** 查询开通的电子面单网点/账号信息 */
    String GET_ACCOUNT_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/account/get";
    /** 查询开通的快递公司列表 */
    String GET_DELIVERY_LIST_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/delivery/get";
    /** 电子面单预取号 */
    String PRE_CREATE_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/precreate";
    /** 电子面单取号 */
    String CREATE_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/create";
    /** 电子面单子件追加 */
    String ADD_SUB_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/addsuborder";
    /** 电子面单取消下单 */
    String CANCEL_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/cancel";
    /** 查询面单详情 */
    String GET_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/get";
    /** 获取打印报文 */
    String GET_PRINT_CONTENT_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/print/get";
    /** 打印成功通知 */
    String PRINT_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/print";
    /** 批量打印通知 */
    String BATCH_PRINT_ORDER_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/biz/order/batchprint";
    /** 查询电子面单使用的物流服务 */
    String GET_SERVICE_RESULT_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/service/get";
    /** 修改当面激活服务核验码 */
    String UPDATE_COLLECTION_INFO_URL = "https://api.weixin.qq.com/channels/ec/logistics/ewaybill/collection/update";
  }

  /** 运费模板相关接口 */
  public interface FreightTemplate {

    /** 获取运费模板列表 */
    String LIST_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/merchant/getfreighttemplatelist";
    /** 查询运费模版 */
    String GET_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/merchant/getfreighttemplatedetail";
    /** 增加运费模版 */
    String ADD_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/merchant/addfreighttemplate";
    /** 更新运费模版 */
    String UPDATE_TEMPLATE_URL = "https://api.weixin.qq.com/channels/ec/merchant/updatefreighttemplate";
  }

  /** 地址管理相关接口 */
  public interface Address {

    /** 增加地址 */
    String ADD_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/merchant/address/add";
    /** 获取地址列表 */
    String LIST_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/merchant/address/list";
    /** 获取地址详情 */
    String GET_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/merchant/address/get";
    /** 更新地址 */
    String UPDATE_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/merchant/address/update";
    /** 删除地址 */
    String DELETE_ADDRESS_URL = "https://api.weixin.qq.com/channels/ec/merchant/address/delete";
  }

  /** 优惠券相关接口 */
  public interface Coupon {

    /** 创建优惠券 */
    String CREATE_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/create";
    /** 更新优惠券 */
    String UPDATE_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/update";
    /** 更新优惠券状态 */
    String UPDATE_COUPON_STATUS_URL = "https://api.weixin.qq.com/channels/ec/coupon/update_status";
    /** 获取优惠券详情 */
    String GET_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/get";
    /** 获取优惠券ID列表 */
    String LIST_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/get_list";
    /** 获取用户优惠券ID列表 */
    String LIST_USER_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/get_user_coupon_list";
    /** 获取用户优惠券详情 */
    String GET_USER_COUPON_URL = "https://api.weixin.qq.com/channels/ec/coupon/get_user_coupon";
  }

  /** 分享员相关接口 */
  public interface Share {

    /** 邀请分享员 */
    String BIND_SHARER_URL = "https://api.weixin.qq.com/channels/ec/sharer/bind";
    /** 获取绑定的分享员 */
    String SEARCH_SHARER_URL = "https://api.weixin.qq.com/channels/ec/sharer/search_sharer";
    /** 获取绑定的分享员列表 */
    String LIST_SHARER_URL = "https://api.weixin.qq.com/channels/ec/sharer/get_sharer_list";
    /** 获取分享员订单列表 */
    String LIST_SHARER_ORDER_URL = "https://api.weixin.qq.com/channels/ec/sharer/get_sharer_order_list";
    /** 解绑分享员 */
    String UNBIND_SHARER_URL = "https://api.weixin.qq.com/channels/ec/sharer/unbind";
  }

  /** 合作账号相关接口 */
  public interface Cooperation {
    /** 获取合作账号列表 */
    String LIST_COOPERATION_URL = "https://api.weixin.qq.com/channels/ec/cooperation/list";
    /** 查看合作账号邀请状态 */
    String GET_COOPERATION_STATUS_URL = "https://api.weixin.qq.com/channels/ec/cooperation/invitation/get";
    /** 邀请合作账号 */
    String GENERATE_QRCODE_COOPERATION_URL = "https://api.weixin.qq.com/channels/ec/cooperation/invitation/qrcode/generate";
    /** 取消合作账号邀请 */
    String CANCEL_COOPERATION_URL = "https://api.weixin.qq.com/channels/ec/cooperation/invitation/cancel";
    /** 解绑合作账号 */
    String UNBIND_COOPERATION_URL = "https://api.weixin.qq.com/channels/ec/cooperation/unbind";
  }

  /** 资金相关接口 */
  public interface Fund {

    /** 获取账户余额 */
    String GET_BALANCE_URL = "https://api.weixin.qq.com/channels/ec/funds/getbalance";
    /** 获取结算账户 */
    String GET_BANK_ACCOUNT_URL = "https://api.weixin.qq.com/channels/ec/funds/getbankacct";
    /** 获取资金流水详情 */
    String GET_BALANCE_FLOW_DETAIL_URL = "https://api.weixin.qq.com/channels/ec/funds/getfundsflowdetail";
    /** 获取资金流水列表 */
    String GET_BALANCE_FLOW_LIST_URL = "https://api.weixin.qq.com/channels/ec/funds/getfundsflowlist";
    /** 获取提现记录 */
    String GET_WITHDRAW_DETAIL_URL = "https://api.weixin.qq.com/channels/ec/funds/getwithdrawdetail";
    /** 获取提现记录列表 */
    String GET_WITHDRAW_LIST_URL = "https://api.weixin.qq.com/channels/ec/funds/getwithdrawlist";
    /** 修改结算账户 */
    String SET_BANK_ACCOUNT_URL = "https://api.weixin.qq.com/channels/ec/funds/setbankacct";
    /** 商户提现 */
    String WITHDRAW_URL = "https://api.weixin.qq.com/channels/ec/funds/submitwithdraw";
    /** 根据卡号查银行信息 */
    String GET_BANK_BY_NUM_URL = "https://api.weixin.qq.com/shop/funds/getbankbynum";
    /** 搜索银行列表 */
    String GET_BANK_LIST_URL = "https://api.weixin.qq.com/shop/funds/getbanklist";
    /** 查询城市列表 */
    String GET_CITY_URL = "https://api.weixin.qq.com/shop/funds/getcity";
    /** 查询大陆银行省份列表 */
    String GET_PROVINCE_URL = "https://api.weixin.qq.com/shop/funds/getprovince";
    /** 查询支行列表 */
    String GET_SUB_BANK_URL = "https://api.weixin.qq.com/shop/funds/getsubbranch";
    /** 获取二维码 */
    String GET_QRCODE_URL = "https://api.weixin.qq.com/shop/funds/qrcode/get";
    /** 查询扫码状态 */
    String CHECK_QRCODE_URL = "https://api.weixin.qq.com/shop/funds/qrcode/check";
    /** 查询订单流水列表 */
    String LIST_ORDER_FLOW_URL = "https://api.weixin.qq.com/channels/ec/funds/listorderflow";
  }

  /** 代发管理相关接口 */
  public interface Supplier {
    /** 获取供货商列表 */
    String GET_SUPPLIER_LIST_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/get_supplier_list";
    /** 申请关联供货商 */
    String INVITE_SUPPLIER_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/invite_supplier";
    /** 获取分配方式 */
    String GET_DISTRIBUTE_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/get_distribute";
    /** 设置全店订单手动分配 */
    String SET_MANUALLY_DISTRIBUTE_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/set_manually_distribute";
    /** 设置全店订单自动分配 */
    String SET_ALL_DISTRIBUTION_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/set_all_distribution";
    /** 设置按商品自动分配 */
    String SET_PRODUCT_DISTRIBUTE_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/set_product_distribute";
    /** 获取商品对应的自动分配供货商 */
    String GET_PRODUCT_DEFAULT_DISTRIBUTE_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/get_product_default_distribute";
    /** 获取按商品自动分配的商品列表 */
    String GET_PRODUCT_LIST_URL = "https://api.weixin.qq.com/channels/ec/supplier/relation/get_product_list";
    /** 分配订单代发 */
    String ASSIGN_DROPSHIP_URL = "https://api.weixin.qq.com/channels/ec/order/dropship/assign";
    /** 取消分配代发单 */
    String CANCEL_DROPSHIP_URL = "https://api.weixin.qq.com/channels/ec/order/dropship/cancel";
    /** 查询代发单详情 */
    String GET_DROPSHIP_URL = "https://api.weixin.qq.com/channels/ec/order/dropship/get";
    /** 拉取代发单列表 */
    String GET_DROPSHIP_LIST_URL = "https://api.weixin.qq.com/channels/ec/order/dropship/list";
    /** 搜索代发单 */
    String SEARCH_DROPSHIP_URL = "https://api.weixin.qq.com/channels/ec/order/dropship/search";
    /** 获取供货单列表 */
    String LIST_SUPPLY_ORDER_URL = "https://api.weixin.qq.com/channels/ec/order/supplyorder/list";
    /** 查询供货单详情 */
    String GET_SUPPLY_ORDER_URL = "https://api.weixin.qq.com/channels/ec/order/supplyorder/get";
    /** 搜索供货单 */
    String SEARCH_SUPPLY_ORDER_URL = "https://api.weixin.qq.com/channels/ec/order/supplyorder/search";
  }

  /** 会员功能接口 */
  public interface Vip {
    String MINIAPP_VIP_ADD_URL = "https://api.weixin.qq.com/wxa/vip/user/info/add";
    String MINIAPP_VIP_UPDATE_URL = "https://api.weixin.qq.com/wxa/vip/user/info/update";
    String MINIAPP_VIP_GET_URL = "https://api.weixin.qq.com/wxa/vip/user/info/get";
    String MINIAPP_VIP_LIST_URL = "https://api.weixin.qq.com/wxa/vip/user/list/get";
    String MINIAPP_VIP_DELETE_URL = "https://api.weixin.qq.com/wxa/vip/user/info/delete";
    String MINIAPP_VIP_SHOP_LIST_URL = "https://api.weixin.qq.com/wxa/vip/shop/list/get";

    /** 拉取用户详情 */
    String VIP_USER_INFO_URL = "https://api.weixin.qq.com/channels/ec/vip/user/info/get";
    /** 拉取用户列表 */
    String VIP_USER_LIST_URL = "https://api.weixin.qq.com/channels/ec/vip/user/list/get";

    /** 获取用户积分 */
    String VIP_SCORE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/get";
    /** 获取用户积分流水 */
    String VIP_SCORE_FLOW_RECORD_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/flowrecord/get";
    /** 增加用户积分 */
    String SCORE_INCREASE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/increase";
    /** 减少用户积分 */
    String SCORE_DECREASE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/score/decrease";

    /** 更新用户等级 */
    String GRADE_UPDATE_URL = "https://api.weixin.qq.com/channels/ec/vip/user/grade/update";
    /** 小店获取关联小程序信息 */
    String VIP_V3_WXA_INFO_GET_URL = "https://api.weixin.qq.com/channels/ec/vip/v3/wxa/info/get";
  }

  /** 质检管理相关接口 */
  public interface Qic {
    /** 查询质检仓配置 */
    String GET_INSPECT_CONFIG_URL = "https://api.weixin.qq.com/channels/ec/qic/inspect/config/get";
    /** 查询送检配置模板信息 */
    String GET_SUBMIT_CONFIG_URL = "https://api.weixin.qq.com/channels/ec/qic/inspect/submitconfig/get";
    /** 打印质检码 */
    String PRINT_INSPECT_CODE_URL = "https://api.weixin.qq.com/channels/ec/qic/inspect/code/print";
    /** 绑定送检信息 */
    String SUBMIT_INSPECT_INFO_URL = "https://api.weixin.qq.com/channels/ec/qic/inspect/submit";
    /** 自寄快递送检 */
    String REGISTER_LOGISTICS_URL = "https://api.weixin.qq.com/channels/ec/qic/inspect/register_logistics";
  }

  /**
   * 带货助手API
   */
  public interface Talent {

    /**
     * <a href="https://developers.weixin.qq.com/doc/store/talent/openapi/order/api_get_order_list.html">获取佣金单列表</a>
     */
    String GET_ORDER_LIST_URL = "https://api.weixin.qq.com/channels/ec/talent/get_order_list";

    /**
     * <a href="https://developers.weixin.qq.com/doc/store/talent/openapi/order/api_get_order_detail.html">获取佣金单详情</a>
     */
    String GET_ORDER_DETAIL_URL = "https://api.weixin.qq.com/channels/ec/talent/get_order_detail";

    /**
     * <a href="https://developers.weixin.qq.com/doc/store/talent/openapi/window/api_get_product_list.html">获取达人橱窗商品列表</a>
     */
    String GET_WINDOW_PRODUCT_LIST_URL = "https://api.weixin.qq.com/channels/ec/talent/window/product/list/get";

    /**
     * <a href="https://developers.weixin.qq.com/doc/store/talent/openapi/window/api_get_product_detail.html">获取达人橱窗商品详情</a>
     */
    String GET_WINDOW_PRODUCT_DETAIL_URL = "https://api.weixin.qq.com/channels/ec/talent/window/product/get";
  }

  /**
   * 罗盘商家版API
   */
  public interface CompassShop {

    /** 洞察类目列表 */
    String INSIGHT_CATEGORY_LIST_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/market/insight/category/list";
    /** 商家推荐 */
    String MARKET_MERCHANT_RECOMMEND_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/market/merchant/recommend";
    /** 商品推荐 */
    String MARKET_PRODUCT_RECOMMEND_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/market/product/recommend";
    /** 搜索词 */
    String MARKET_SEARCH_WORD_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/market/search/word";

    /** 商品分析 */
    String PRODUCT_ANALYSIS_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/analysis";
    /** 小店与卡包推荐数据 */
    String PRODUCT_CARD_RECOMMEND_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/card/recommend";
    /** 商品卡搜索 */
    String PRODUCT_CARD_SEARCH_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/card/search";
    /** 商品详情 */
    String PRODUCT_DETAIL_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/detail";

    /** 直播分析 */
    String LIVE_ANALYSIS_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/live/analysis/get_v2";
    /** 直播明细 */
    String LIVE_DETAIL_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/live/detail";
    /** 直播洞察 */
    String LIVE_INSIGHT_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/live/insight";
    /** 短视频分析 */
    String VIDEO_ANALYSIS_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/video/analysis";
    /** 短视频明细 */
    String VIDEO_DETAIL_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/video/detail";
    /** 短视频洞察 */
    String VIDEO_INSIGHT_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/video/insight";

    /** 成交分析 */
    String TRANSACTION_ANALYSIS_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/transaction/analysis";
    /** 获取店铺人群数据 */
    String SALE_PROFILE_V2_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/sale/profile";

    /** 获取电商数据概览 */
    String GET_SHOP_OVERALL_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/overall/get";
    /** 获取授权视频号列表 */
    String FINDER_AUTH_LIST_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/finder/authorization/list/get";
    /** 获取带货达人列表 */
    String FINDER_LIST_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/finder/list/get";
    /** 获取带货数据概览 */
    String GET_FINDER_OVERALL_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/finder/overall/get";
    /** 获取带货达人商品列表 */
    String GET_FINDER_PRODUCT_LIST_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/finder/product/list/get";
    /** 获取带货达人商品数据 */
    String GET_FINDER_PRODUCT_OVERALL_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/finder/product/overall/get";
    /** 获取店铺开播列表 */
    String GET_LIVE_LIST_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/live/list/get";
    /** 获取商品详细信息 */
    String GET_SHOP_PRODUCT_DATA_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/data/get";
    /** 获取商品列表 */
    String GET_SHOP_PRODUCT_LIST_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/product/list/get";
    /** 获取店铺人群数据 */
    String GET_SHOP_SALE_PROFILE_DATA_URL = "https://api.weixin.qq.com/channels/ec/compass/shop/sale/profile/data/get";
  }

  /** 企业微信关联相关接口 */
  public interface Wecom {
    /** 获取关联账号企微 id */
    String GET_WECOM_ID_URL = "https://api.weixin.qq.com/channels/ec/wecom/get_wecom_id";
  }

  /** 连接小程序相关接口 */
  public interface Open {
    /** 获取文件下载链接 */
    String GET_DOWNLOAD_URL = "https://api.weixin.qq.com/channels/ec/open/get_download_url";
    /** 上传资料 */
    String UPLOAD_URL = "https://api.weixin.qq.com/channels/ec/open/upload";
  }

  /** 国补管理发票相关接口 */
  public interface Subsidy {
    /** 获取国补订单开票信息 */
    String QUERY_INVOICING_INFO_URL = "https://api.weixin.qq.com/channels/ec/subsidy/query_invoicing_info";
    /** 上传国补订单发票信息 */
    String UPLOAD_INVOICE_INFO_URL = "https://api.weixin.qq.com/channels/ec/subsidy/upload_invoice_info";
    /** 上传国补订单发票文件 */
    String UPLOAD_INVOICE_FILE_URL = "https://api.weixin.qq.com/channels/ec/subsidy/upload_invoice_file";
  }
}
