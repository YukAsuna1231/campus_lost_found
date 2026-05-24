package myproject.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import myproject.common.utils.DateUtils;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "lost item")
@JsonIgnoreProperties(ignoreUnknown = true)
public class LostItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelIgnore
    private Long id;

    @ExcelProperty("失物标题")
    private String title;

    @ExcelProperty("物品名称")
    private String itemName;

    @ExcelProperty("物品分类")
    private String itemCategory;

    @ExcelProperty("丢失地点")
    private String lostLocation;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("丢失时间")
    private Date lostTime;

    @ExcelProperty("联系方式")
    private String contactInformation;

    @ExcelProperty("关键特征")
    private String featureDescription;

    @ExcelProperty("详细说明")
    private String detailDescription;

    @ExcelProperty("酬谢说明")
    private String rewardDescription;

    @ExcelProperty("封面图")
    private String photo;

    @ExcelProperty("图集")
    private String photos;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("审核回复")
    private String reviewReply;

    @ExcelProperty("审核人ID")
    private Long reviewerId;

    @ExcelProperty("审核人")
    private String reviewerName;

    @ExcelProperty("发布人ID")
    private Long userid;

    @ExcelProperty("发布人")
    private String username;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("更新时间")
    private Date updatetime;
}
