package myproject.query;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "found item query")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FoundItemQuery extends Query {
    private Long id;
    private String title;
    private String itemName;
    private String itemCategory;
    private String pickupLocation;

    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] pickupTime;

    private String claimLocation;
    private String contactInformation;
    private String detailDescription;
    private String claimRequirement;
    private String photo;
    private String photos;
    private String status;
    private String reviewReply;
    private Long reviewerId;
    private String reviewerName;
    private Long userid;
    private String username;
    private Long claimedByUserid;
    private String claimedByUsername;

    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] claimedTime;

    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date[] addtime;

    private Integer isTop;
}
