package myproject.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import myproject.common.entity.Message;
import myproject.common.websocket.MessageType;
import myproject.common.websocket.ResponseJson;
import myproject.constants.Constants;
import myproject.dao.ImageContentDao;
import myproject.dao.MessageDao;
import myproject.dao.TextContentDao;
import myproject.entity.ImageContentEntity;
import myproject.entity.TextContentEntity;
import myproject.service.ChatService;
import myproject.service.SysAttachmentService;
import myproject.vo.SysAttachmentVO;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Iterator;
import java.util.Map.Entry;

@Slf4j
@Service
@AllArgsConstructor
public class ChatServiceImpl implements ChatService {

	private final MessageDao messageDao;
	private final TextContentDao textContentDao;
	private final ImageContentDao imageContentDao;
	private final SysAttachmentService sysAttachmentService;

	@Override
	public void online(JSONObject param, ChannelHandlerContext ctx) {
		String id = param.get("id").toString();
		Constants.onlineUserMap.put(id, ctx);
		log.info(MessageFormat.format("id={0} 的用户登录到在线用户表，当前在线人数为：{1}", id, Constants.onlineUserMap.size()));
	}

	@Override
	public void offline(ChannelHandlerContext ctx) {
		Iterator<Entry<String, ChannelHandlerContext>> iterator = Constants.onlineUserMap.entrySet().iterator();
		while (iterator.hasNext()) {
			Entry<String, ChannelHandlerContext> entry = iterator.next();
			if (entry.getValue() == ctx) {
				iterator.remove();
				log.info(MessageFormat.format("userId={0} 的用户已退出聊天，当前在线人数为：{1}", entry.getKey(), Constants.onlineUserMap.size()));
				break;
			}
		}
	}

	@Override
	public void send(JSONObject jm, ChannelHandlerContext ctx, Integer type, Integer contentType) {
		Long fromId = Long.parseLong(jm.get("fromId").toString());
		if (jm.get("toId") != null) {
			Long toId = Long.parseLong(jm.get("toId").toString());
			storeMessage(jm, fromId, toId, type, contentType);
		}

		if (type == 0) {
			long toId = Long.parseLong(jm.get("toId").toString());
			ChannelHandlerContext toUserCtx = Constants.onlineUserMap.get(Long.toString(toId));
			if (toUserCtx != null) {
				sendMessage(toUserCtx, jm.toJSONString());
			}
		} else if (type == 1) {
			if (jm.get("toId") != null && StrUtil.isNotBlank(jm.get("toId").toString())) {
				ChannelHandlerContext toUserCtx = Constants.onlineUserMap.get(jm.get("toId").toString());
				if (toUserCtx != null) {
					sendMessage(toUserCtx, jm.toJSONString());
				}
			} else {
				for (Entry<String, ChannelHandlerContext> entry : Constants.onlineUserMap.entrySet()) {
					ChannelHandlerContext toUserCtx = entry.getValue();
					if (toUserCtx != null) {
						sendMessage(toUserCtx, jm.toJSONString());
					}
				}
			}
		}
	}

	@Override
	public void typeError(ChannelHandlerContext ctx) {
		String responseJson = new ResponseJson().error("该类型不存在").toString();
		sendMessage(ctx, responseJson);
	}

	private void storeMessage(JSONObject jm, Long fromId, Long toId, Integer type, Integer contentType) {
		String content = jm.get("content").toString();

		Message message = new Message(fromId, toId, type, contentType);
		message.setContent(content);
		if (contentType == MessageType.TEXT.getId()) {
			TextContentEntity textContent = new TextContentEntity();
			textContent.setContent(content);
			textContentDao.insert(textContent);
			message.setContentId(textContent.getId());
		} else if (contentType == MessageType.IMAGE.getId()) {
			ImageContentEntity imageContent = new ImageContentEntity();
			imageContent.setPath(content);
			imageContentDao.insert(imageContent);
			message.setContentId(imageContent.getId());
		} else if (contentType == MessageType.FILE.getId()) {
			SysAttachmentVO vo = new SysAttachmentVO();
			vo.setUrl(jm.get("url").toString());
			vo.setSize(Long.parseLong(jm.get("size") == null ? "1000" : jm.get("size").toString()));
			vo.setName("附件");
			vo.setType("local");
			sysAttachmentService.save(vo);
			message.setContentId(vo.getId());
			message.setContent(vo.getName());
		}
		message.setAvatarurl(jm.getString("avatarurl"));
		message.setUsername(jm.getString("name"));
		messageDao.insert(message);
		jm.put("id", message.getId());
	}

	private void sendMessage(ChannelHandlerContext ctx, String message) {
		ctx.channel().writeAndFlush(new TextWebSocketFrame(message));
	}
}
