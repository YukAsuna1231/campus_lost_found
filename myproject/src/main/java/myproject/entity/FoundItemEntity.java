package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("found_item")
public class FoundItemEntity {
    @TableId
    private Long id;

    private String title;

    @TableField("item_name")
    private String itemName;

    @TableField("item_category")
    private String itemCategory;

    @TableField("pickup_location")
    private String pickupLocation;

    @TableField("pickup_time")
    private Date pickupTime;

    @TableField("claim_location")
    private String claimLocation;

    @TableField("contact_information")
    private String contactInformation;

    @TableField("detail_description")
    private String detailDescription;

    @TableField("claim_requirement")
    private String claimRequirement;

    private String photo;
    private String photos;
    private String status;

    @TableField("review_reply")
    private String reviewReply;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("reviewer_name")
    private String reviewerName;

    private Long userid;
    private String username;

    @TableField("claimed_by_userid")
    private Long claimedByUserid;

    @TableField("claimed_by_username")
    private String claimedByUsername;

    @TableField("claimed_time")
    private Date claimedTime;

    @TableField(fill = FieldFill.INSERT)
    private Date addtime;

    private Date updatetime;
    private String details;

    @TableField("is_top")
    private Integer isTop;
}
