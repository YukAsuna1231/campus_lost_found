package myproject.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 附件管理
 */
@Data
@TableName("sys_attachment")
public class SysAttachmentEntity {
	@TableId
	private Long id;

	private String name;

	private String url;

	private String type;

	private Long size;

	private Date createTime;
}
