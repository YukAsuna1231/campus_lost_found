package myproject.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 公告信息
 */
@Data
@TableName("news")
public class NewsEntity {
	/**
	 * 主键
	 */
	@TableId
	private Long id;

	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date addtime;

	/**
	 * 标题
	 */
	private String title;

	/**
	 * 简介
	 */
	private String introduction;

	/**
	 * 图片
	 */
	private String picture;

	/**
	 * 内容
	 */
	private String content;

	/**
	 * 发布管理员ID
	 */
	private Long adminid;

	/**
	 * 发布管理员用户名
	 */
	private String adminusername;
}
