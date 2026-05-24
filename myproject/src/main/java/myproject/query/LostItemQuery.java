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
@Schema(description = "lost item query")
@JsonIgnoreProperties(ignoreUnknown = true)
public class LostItemQuery extends Query {
    private Long id;
    private String title;
    private String itemName;
    private String itemCategory;
    private String lostLocation;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] lostTime;

    private String contactInformation;
    private String featureDescription;
    private String detailDescription;
    private String rewardDescription;
    private String photo;
    private String photos;
    private String status;
    private String reviewReply;
    private Long reviewerId;
    private String reviewerName;
    private Long userid;
    private String username;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] addtime;
}
