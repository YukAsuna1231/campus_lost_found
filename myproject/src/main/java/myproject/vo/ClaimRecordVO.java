package myproject.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import myproject.common.utils.DateUtils;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "claim record")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelIgnore
    private Long id;

    @ExcelProperty("招领物品ID")
    @JsonAlias("found_item_id")
    private Long foundItemId;

    @ExcelProperty("招领标题")
    @JsonAlias("found_item_title")
    private String foundItemTitle;

    @ExcelProperty("申请人ID")
    private Long userid;

    @ExcelProperty("申请人")
    private String username;

    @ExcelProperty("申请人身份证号")
    @JsonAlias("identity_card")
    private String identityCard;

    @ExcelProperty("联系方式")
    @JsonAlias("contact_information")
    private String contactInformation;

    @ExcelProperty("认领依据")
    @JsonAlias("claim_reason")
    private String claimReason;

    @ExcelProperty("资格补充说明")
    @JsonAlias("qualification_note")
    private String qualificationNote;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("审核回复")
    @JsonAlias("review_reply")
    private String reviewReply;

    @ExcelProperty("审核人ID")
    @JsonAlias("reviewer_id")
    private Long reviewerId;

    @ExcelProperty("审核人")
    @JsonAlias("reviewer_name")
    private String reviewerName;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("更新时间")
    private Date updatetime;
}
