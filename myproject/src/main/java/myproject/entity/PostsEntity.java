package myproject.entity;

import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;
    import java.util.Date;

/**
* 帖子详情
*
*/

@Data
@TableName("posts")
public class PostsEntity {
        /**
        * 主键
        */
        @TableId
        private Long id;

        /**
        * 话题分类
        */
        private String categoryId;

        /**
        * 发帖地址
        */
        @TableField("posting_address")
        private String postingAddress;

        /**
        * 标题
        */
        private String title;

        /**
        * 内容
        */
        private String content;

        /**
        * 封面
        */
        private String picture;

        /**
        * 帖子标题
        */
        private String postTitle;

        /**
        * 内容
        */
        private String postContent;

        /**
        * 是否发布(Y/N)
        */
        private String isPublished;

        /**
        * 是否审核通过(Y/N)
        */
        private String isApproved;

        /**
        * 状态
        */
        private String status;

        /**
        * 浏览量
        */
        private Integer viewCount;

        /**
        * 点赞数
        */
        private Integer likeCount;

        /**
        * 发帖人
        */
        private String userid;

        /**
        * 创建时间
        */
        @TableField(fill = FieldFill.INSERT)
        private Date addtime;

        /**
        * 发帖人名称
        */
        private String username;

}
