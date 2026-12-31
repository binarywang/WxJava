package me.chanjar.weixin.cp.bean.oa.doc;

import java.io.Serializable;
import java.util.List;

import com.google.gson.annotations.SerializedName;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSheetProperties.Properties;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 更新操作(UpdateRequest])对应的响应结构体类型
 * 
 * @author zhongying
 * @since 2026-01-08
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString(exclude = {"addSheetResponse", "deleteSheetResponse", "updateRangeResponse", "deleteDimensionResponse", "data"})
public class WxCpDocSheetBatchUpdateResponse extends WxCpBaseResp implements Serializable {
    private static final long serialVersionUID = 781694717017131015L;

    /**
     * 官方新版响应体 data.responses 包装结构
     */
    @SerializedName("data")
    private Data data;

    /**
     * 新增工作表响应
     */
    @SerializedName("add_sheet_response")
    private AddSheetResponse addSheetResponse;

    /**
     * 删除工作表响应
     */
    @SerializedName("delete_sheet_response")
    private DeleteSheetResponse deleteSheetResponse;

    /**
     * 更新范围内单元格内容响应
     */
    @SerializedName("update_range_response")
    private UpdateRangeResponse updateRangeResponse;

    /**
     * 删除表格连续的行或列响应
     */
    @SerializedName("delete_dimension_response")
    private DeleteDimensionResponse deleteDimensionResponse;

    /**
     * 从 JSON 字符串反序列化为 WxCpDocSheetBatchUpdateResponse 对象。
     * 同时兼容官方 {@code data.responses[]} 结构与扁平响应字段。
     *
     * @param json the json
     * @return 反序列化得到的 WxCpDocSheetBatchUpdateResponse 对象
     */
    public static WxCpDocSheetBatchUpdateResponse fromJson(String json) {
        WxCpDocSheetBatchUpdateResponse resp = WxCpGsonBuilder.create().fromJson(
            json, WxCpDocSheetBatchUpdateResponse.class);
        if (resp != null && resp.data != null && resp.data.getResponses() != null) {
            for (UpdateResponse item : resp.data.getResponses()) {
                if (item == null) {
                    continue;
                }
                if (resp.addSheetResponse == null && item.getAddSheetResponse() != null) {
                    resp.addSheetResponse = item.getAddSheetResponse();
                }
                if (resp.deleteSheetResponse == null && item.getDeleteSheetResponse() != null) {
                    resp.deleteSheetResponse = item.getDeleteSheetResponse();
                }
                if (resp.updateRangeResponse == null && item.getUpdateRangeResponse() != null) {
                    resp.updateRangeResponse = item.getUpdateRangeResponse();
                }
                if (resp.deleteDimensionResponse == null && item.getDeleteDimensionResponse() != null) {
                    resp.deleteDimensionResponse = item.getDeleteDimensionResponse();
                }
            }
        }
        return resp;
    }

    /**
     * 获取批量更新结果列表，优先返回 {@code data.responses}。
     *
     * @return 批量更新结果列表（可能为 null）
     */
    public List<UpdateResponse> getEffectiveResponses() {
        return this.data != null ? this.data.getResponses() : null;
    }

    /**
     * To json string.
     *
     * @return the string
     */
    @Override
    public String toJson() {
        return WxCpGsonBuilder.create().toJson(this);
    }

    /**
     * 官方响应 data 包装结构
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString(exclude = "responses")
    public static class Data implements Serializable {
        private static final long serialVersionUID = 581694717017131016L;

        @SerializedName("responses")
        private List<UpdateResponse> responses;
    }

    /**
     * 单项更新操作响应
     */
    @Getter
    @Setter
    @EqualsAndHashCode
    @ToString
    public static class UpdateResponse implements Serializable {
        private static final long serialVersionUID = 581694717017131017L;

        @SerializedName("add_sheet_response")
        private AddSheetResponse addSheetResponse;

        @SerializedName("delete_sheet_response")
        private DeleteSheetResponse deleteSheetResponse;

        @SerializedName("update_range_response")
        private UpdateRangeResponse updateRangeResponse;

        @SerializedName("delete_dimension_response")
        private DeleteDimensionResponse deleteDimensionResponse;
    }

    /**
     * 新增工作表响应
     */
    @Getter
    @Setter
    public static class AddSheetResponse implements Serializable {
        private static final long serialVersionUID = 618814209485621336L;

        /**
         * 新增子表的属性
         */
        @SerializedName("properties")
        private Properties properties;
    }

    /**
     * 删除工作表响应
     */
    @Getter
    @Setter
    public static class DeleteSheetResponse implements Serializable {
        private static final long serialVersionUID = 625927337093938411L;

        /**
         * 被删除的工作表的唯一标识
         */
        @SerializedName("sheet_id")
        private String sheetId;
    }

    /**
     * 更新范围内单元格内容响应
     */
    @Getter
    @Setter
    public static class UpdateRangeResponse implements Serializable {
        private static final long serialVersionUID = 180842641209787414L;

        /**
         * 数据更新的成功的单元格数量
         */
        @SerializedName("updated_cells")
        private int updatedCells;
    }

    /**
     * 删除表格连续的行（或列），请求响应体结构
     */
    @Getter
    @Setter
    public static class DeleteDimensionResponse implements Serializable {
        private static final long serialVersionUID = 107245521502978033L;

        /**
         * 被删除的行数（或列数）
         */
        @SerializedName("deleted")
        private int deleted;
    }

}
