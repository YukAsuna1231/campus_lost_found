package myproject.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import myproject.common.query.Query;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 公告信息查询
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "公告信息查询")
public class NewsQuery extends Query {
	@Schema(description = "主键")
	private Long id;

	@Schema(description = "创建时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date[] addtime;

	@Schema(description = "标题")
	private String title;

	@Schema(description = "简介")
	private String introduction;

	@Schema(description = "图片")
	private String picture;

	@Schema(description = "内容")
	private String content;

	@Schema(description = "发布管理员ID")
	private Long adminid;

	@Schema(description = "发布管理员用户名")
	private String adminusername;
}
