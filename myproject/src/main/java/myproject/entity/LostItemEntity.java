package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("lost_item")
public class LostItemEntity {
    @TableId
    private Long id;

    private String title;

    @TableField("item_name")
    private String itemName;

    @TableField("item_category")
    private String itemCategory;

    @TableField("lost_location")
    private String lostLocation;

    @TableField("lost_time")
    private Date lostTime;

    @TableField("contact_information")
    private String contactInformation;

    @TableField("feature_description")
    private String featureDescription;

    @TableField("detail_description")
    private String detailDescription;

    @TableField("reward_description")
    private String rewardDescription;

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

    @TableField(fill = FieldFill.INSERT)
    private Date addtime;

    private Date updatetime;
}
