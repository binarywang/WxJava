package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 二维码规则的校验文件名称及内容
 *
 * @author <a href="https://github.com/hanwei59">hanwei59</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"fileContent"})
public class WxDownlooadQrcodeJumpResult extends WxOpenResult {
    private static final long serialVersionUID = 5163975842094711284L;

    //文件名称
    @SerializedName("file_name")
    private String fileName;

    //文件内容
    @SerializedName("file_content")
    private String fileContent;

}
