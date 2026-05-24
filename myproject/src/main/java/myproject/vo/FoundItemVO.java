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
@Schema(description = "found item")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FoundItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ExcelIgnore
    private Long id;

    @ExcelProperty("招领标题")
    private String title;

    @ExcelProperty("物品名称")
    private String itemName;

    @ExcelProperty("物品类型")
    private String itemCategory;

    @ExcelProperty("拾取地点")
    private String pickupLocation;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("拾取时间")
    private Date pickupTime;

    @ExcelProperty("认领地点")
    private String claimLocation;

    @ExcelProperty("联系方式")
    private String contactInformation;

    @ExcelProperty("详细说明")
    private String detailDescription;

    @ExcelProperty("认领要求")
    private String claimRequirement;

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

    @ExcelProperty("最终认领人ID")
    private Long claimedByUserid;

    @ExcelProperty("最终认领人")
    private String claimedByUsername;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("认领完成时间")
    private Date claimedTime;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("创建时间")
    private Date addtime;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelProperty("更新时间")
    private Date updatetime;

    @ExcelProperty("招领说明")
    private String details;

    @ExcelProperty("是否置顶")
    private Integer isTop;
    @ExcelIgnore
    private String name;

    @ExcelIgnore
    private String profile;

    @ExcelIgnore
    private String claimplace;

    @ExcelIgnore
    private String contactinformation;

    @ExcelIgnore
    private String state;

    @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    @ExcelIgnore
    private Date pickupthetime;

    @ExcelIgnore
    private String pickuplocation;

    @ExcelIgnore
    private Long adduserid;

    @ExcelIgnore
    private String addusername;

    public String getContactInformation() {
        return contactInformation;
    }

    public void setContactInformation(String contactInformation) {
        this.contactInformation = contactInformation;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getClaimplace() {
        return claimplace;
    }

    public void setClaimplace(String claimplace) {
        this.claimplace = claimplace;
    }

    public String getContactinformation() {
        return contactinformation;
    }

    public void setContactinformation(String contactinformation) {
        this.contactinformation = contactinformation;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Date getPickupthetime() {
        return pickupthetime;
    }

    public void setPickupthetime(Date pickupthetime) {
        this.pickupthetime = pickupthetime;
    }

    public String getPickuplocation() {
        return pickuplocation;
    }

    public void setPickuplocation(String pickuplocation) {
        this.pickuplocation = pickuplocation;
    }

    public Long getAdduserid() {
        return adduserid;
    }

    public void setAdduserid(Long adduserid) {
        this.adduserid = adduserid;
    }

    public String getAddusername() {
        return addusername;
    }

    public void setAddusername(String addusername) {
        this.addusername = addusername;
    }
}
