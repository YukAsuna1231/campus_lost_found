package myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.common.utils.GloabUtils;
import myproject.convert.PostsConvert;
import myproject.dao.PostsDao;
import myproject.entity.PostsEntity;
import myproject.query.PostsQuery;
import myproject.service.PostsService;
import myproject.vo.PostsVO;

import java.util.Date;
import java.util.List;

/**
 * 帖子详情
 */
@Service
@AllArgsConstructor
public class PostsServiceImpl extends BaseServiceImpl<PostsDao, PostsEntity> implements PostsService {

	@Override
	public PageResult<PostsVO> page(PostsQuery query) {
		IPage<PostsEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
		return new PageResult<>(PostsConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
	}

	@Override
	public List<PostsVO> queryList(PostsQuery query) {
		return PostsConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
	}

	private LambdaQueryWrapper<PostsEntity> getWrapper(PostsQuery query) {
		LambdaQueryWrapper<PostsEntity> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(null != query.getId(), PostsEntity::getId, query.getId());
		wrapper.eq(StringUtils.isNotEmpty(query.getCategoryId()), PostsEntity::getCategoryId, query.getCategoryId());
		wrapper.eq(StringUtils.isNotEmpty(query.getPostingAddress()), PostsEntity::getPostingAddress, query.getPostingAddress());
		wrapper.eq(StringUtils.isNotEmpty(query.getPicture()), PostsEntity::getPicture, query.getPicture());
		wrapper.and(StringUtils.isNotEmpty(query.getPostTitle()) || StringUtils.isNotEmpty(query.getTitle()), i ->
				i.eq(PostsEntity::getPostTitle, StringUtils.defaultIfBlank(query.getPostTitle(), query.getTitle()))
				 .or()
				 .eq(PostsEntity::getTitle, StringUtils.defaultIfBlank(query.getTitle(), query.getPostTitle()))
		);
		wrapper.and(StringUtils.isNotEmpty(query.getPostContent()) || StringUtils.isNotEmpty(query.getContent()), i ->
				i.eq(PostsEntity::getPostContent, StringUtils.defaultIfBlank(query.getPostContent(), query.getContent()))
				 .or()
				 .eq(PostsEntity::getContent, StringUtils.defaultIfBlank(query.getContent(), query.getPostContent()))
		);
		wrapper.eq(StringUtils.isNotEmpty(query.getIsPublished()), PostsEntity::getIsPublished, query.getIsPublished());
		wrapper.eq(StringUtils.isNotEmpty(query.getIsApproved()), PostsEntity::getIsApproved, query.getIsApproved());
		wrapper.eq(StringUtils.isNotEmpty(query.getStatus()), PostsEntity::getStatus, query.getStatus());
		wrapper.eq(StringUtils.isNotEmpty(query.getUserid()), PostsEntity::getUserid, query.getUserid());
		wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), PostsEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
		wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), PostsEntity::getUsername, query.getUsername());
		return wrapper;
	}

	private void normalizePostFields(PostsVO vo) {
		String resolvedTitle = StringUtils.defaultIfBlank(vo.getPostTitle(), vo.getTitle());
		String resolvedContent = StringUtils.defaultIfBlank(vo.getPostContent(), vo.getContent());
		vo.setPostTitle(resolvedTitle);
		vo.setTitle(resolvedTitle);
		vo.setPostContent(resolvedContent);
		vo.setContent(resolvedContent);
		if (StringUtils.isBlank(vo.getStatus())) {
			vo.setStatus("NORMAL");
		}
		if (vo.getViewCount() == null) {
			vo.setViewCount(0);
		}
		if (vo.getLikeCount() == null) {
			vo.setLikeCount(0);
		}
	}

	@Override
	public void save(PostsVO vo) {
		normalizePostFields(vo);
		// The current uniapp forum list only shows approved posts, and there is no
		// separate moderation workflow in place for end users. Auto-approve on save
		// so newly published posts are visible immediately.
		vo.setIsApproved("Y");
		PostsEntity entity = PostsConvert.INSTANCE.convert(vo);
		entity.setUserid(GloabUtils.getUserId().toString());
		entity.setUsername(GloabUtils.getUserInfo().getName());
		baseMapper.insert(entity);
	}

	@Override
	public void update(PostsVO vo) {
		normalizePostFields(vo);
		PostsEntity entity = PostsConvert.INSTANCE.convert(vo);
		updateById(entity);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(List<Long> idList) {
		removeByIds(idList);
	}

	@Override
	@SneakyThrows
	public void export(PostsQuery query) {
		List<PostsVO> list = PostsConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
		// 写到浏览器打开
		ExcelUtils.excelExport(PostsVO.class, "帖子详情" + DateUtils.format(new Date()), null, list);
	}
}
