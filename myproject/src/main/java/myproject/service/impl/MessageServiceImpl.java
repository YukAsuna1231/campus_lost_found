package myproject.service.impl;

import myproject.common.entity.Message;
import myproject.common.utils.Result;
import myproject.dao.MessageDao;
import myproject.entity.ImageContentEntity;
import myproject.entity.SysAttachmentEntity;
import myproject.entity.TextContentEntity;
import myproject.service.ImageContentService;
import myproject.service.MessageService;
import myproject.service.SysAttachmentService;
import myproject.service.TextContentService;
import myproject.vo.MessageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class MessageServiceImpl implements MessageService {
	@Resource
	MessageDao messageDao;
	@Resource
	TextContentService textContentService;
	@Resource
	ImageContentService imageContentService;
	@Resource
	SysAttachmentService sysAttachmentService;

	@Override
	public Result loadMessage(Integer type, Date updateTime, Long toId, Integer count, Long userId) {
		List<Message> messages = this.messageDao.listMessage(type, updateTime, userId, toId, count);
		List<Map<String, Object>> collections = new ArrayList<>();
		for (Message message : messages) {
			Map<String, Object> dataMap = new HashMap<>();
			dataMap.put("id", message.getId());
			dataMap.put("fromId", message.getFromId());
			dataMap.put("name", message.getUsername());
			dataMap.put("avatarurl", message.getAvatarurl());
			dataMap.put("updateTime", message.getUpdateTime());
			dataMap.put("contentType", message.getContentType());
			dataMap.put("content", resolveContent(message));
			dataMap.put("url", resolveFileUrl(message));
			collections.add(dataMap);
		}
		return Result.ok(collections);
	}

	@Override
	public Result<List<MessageVO>> historyUserID(Long userId) {
		return Result.ok(messageDao.historyUserID(userId));
	}

	private String resolveContent(Message message) {
		Long contentId = message.getContentId();
		if (contentId == null) {
			return message.getContent();
		}
		if (message.getContentType() == 0) {
			TextContentEntity textContent = textContentService.getById(contentId);
			return textContent != null ? textContent.getContent() : message.getContent();
		}
		if (message.getContentType() == 1) {
			ImageContentEntity imageContent = imageContentService.getById(contentId);
			return imageContent != null ? imageContent.getPath() : message.getContent();
		}
		SysAttachmentEntity attachment = sysAttachmentService.getById(contentId);
		return attachment != null ? attachment.getName() : message.getContent();
	}

	private String resolveFileUrl(Message message) {
		if (message.getContentType() != 2 || message.getContentId() == null) {
			return null;
		}
		SysAttachmentEntity attachment = sysAttachmentService.getById(message.getContentId());
		return attachment != null ? attachment.getUrl() : null;
	}
}
