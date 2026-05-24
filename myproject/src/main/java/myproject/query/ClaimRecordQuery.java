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
@Schema(description = "claim record query")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimRecordQuery extends Query {
    private Long id;
    private Long foundItemId;
    private String foundItemTitle;
    private Long userid;
    private String username;
    private String identityCard;
    private String contactInformation;
    private String claimReason;
    private String qualificationNote;
    private String status;
    private String reviewReply;
    private Long reviewerId;
    private String reviewerName;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date[] addtime;
}
