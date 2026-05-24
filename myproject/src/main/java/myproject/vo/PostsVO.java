package myproject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import myproject.common.utils.DateUtils;
    import java.util.Date;

/**
* 帖子详情
*
*/
@Data
@Schema(description = "帖子详情")
public class PostsVO implements Serializable {
private static final long serialVersionUID = 1L;

        @Schema(description = "主键")
    private Long id;

        @Schema(description = "话题分类")
    private String categoryId;

        @Schema(description = "发帖地址")
    private String postingAddress;

        @Schema(description = "标题")
    private String title;

        @Schema(description = "内容")
    private String content;

        @Schema(description = "封面")
    private String picture;

        @Schema(description = "帖子标题")
    private String postTitle;

        @Schema(description = "内容")
    private String postContent;

        @Schema(description = "是否发布(Y/N)")
    private String isPublished;

        @Schema(description = "是否审核通过(Y/N)")
    private String isApproved;

        @Schema(description = "状态")
    private String status;

        @Schema(description = "浏览量")
    private Integer viewCount;

        @Schema(description = "点赞数")
    private Integer likeCount;

        @Schema(description = "发帖人")
    private String userid;

        @Schema(description = "创建时间")
        @JsonFormat(pattern = DateUtils.DATE_TIME_PATTERN)
    private Date addtime;

        @Schema(description = "发帖人名称")
    private String username;


}
