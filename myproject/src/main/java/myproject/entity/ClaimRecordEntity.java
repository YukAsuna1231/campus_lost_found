package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("claim_application")
public class ClaimRecordEntity {
    @TableId
    private Long id;

    @TableField("found_item_id")
    private Long foundItemId;

    @TableField("found_item_title")
    private String foundItemTitle;

    private Long userid;
    private String username;

    @TableField("identity_card")
    private String identityCard;

    @TableField("contact_information")
    private String contactInformation;

    @TableField("claim_reason")
    private String claimReason;

    @TableField("qualification_note")
    private String qualificationNote;

    private String status;

    @TableField("review_reply")
    private String reviewReply;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("reviewer_name")
    private String reviewerName;

    @TableField(fill = FieldFill.INSERT)
    private Date addtime;

    private Date updatetime;
}
