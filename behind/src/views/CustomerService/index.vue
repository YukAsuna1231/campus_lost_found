<template>
    <div class="OnlineService">
        <div class="OnlineService-userList">
            <template v-for="(i, idx) in userList" :key="idx">
                <div class="OnlineService-userList-item" :class="{ 'OnlineService-userList-active': i.activeFlag }"
                    @click="UserClick(i, idx)">
                    <a-avatar shape="square" :size="50">
                        <template #icon>
                            <img  v-if="i.avatarurl != undefined" :src="SetImgUrl(i.avatarurl)" class="item-touxiang"  />
                            <UserOutlined v-else/>
                        </template>
                    </a-avatar>
                    <p class="item-username">{{ i.name }}</p>
                </div>
            </template>
            <a-empty v-if="userList.length == 0" :image="simpleImage" description="暂无用户" />
        </div>
        <div class="OnlineService-service" v-if="userTitle != ''">
            <div class="OnlineService-service-title">
                <p class="titleName ellipsis">{{ userTitle }}</p>
            </div>
            <div class="OnlineService-service-content" ref="onlineServiceRef">
                <template v-for="(i, idx) in useState.$state.messagesObj['user' + userId]" :key="idx">   
                    <div class="message-left" v-if="i.fromId != useState.$state.userid">
                        <p class="message-left-date">{{ formatMessageTime(i.updateTime) }}</p>
                        <div class="message-left-content">
                            <a-avatar :src="SetImgUrl(i.avatarurl)" size="large"></a-avatar>
                            <div class="left-content-message">
                                <p class="content-name">{{ i.name }}</p>
                                <p class="content-message" v-if="i.contentType == '0'">{{ i.content }}</p>
                                <div class="content-message" v-else-if="i.contentType == '1'">
                                    <a-image  :width="200" :src="SetImgUrl(i.content)" />
                                </div>
                                <div class="content-message" v-else-if="i.contentType == '2'">
                                    <component :is="GetFileExtension(i.url)" />
                                    <a :href="SetImgUrl(i.avatarurl)" style="color: #fff;">{{ i.content }}</a>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="message-right" v-else>
                        <p class="message-right-date">{{ formatMessageTime(i.updateTime) }}</p>
                        <div class="message-right-content">
                            <div class="right-content-message">
                                <p class="content-message" v-if="i.contentType == '0'">{{ i.content }}</p>
                                <div class="content-message" v-else-if="i.contentType == '1'">
                                    <a-image  :width="200" :src="SetImgUrl(i.content)" />
                                </div>
                            
                                <div class="content-message" v-else-if="i.contentType == '2'">
                                    <component :is="GetFileExtension(i.url)" />
                                    <a :href="SetImgUrl(i.avatarurl)" style="color: #fff;">{{ i.content }}</a>
                                </div>
                            </div>
                            <a-avatar :src="SetImgUrl(i.avatarurl)" size="large"></a-avatar>
                        </div>
                    </div>
                </template>
            </div>
            <div class="OnlineService-service-textinput">
                <div class="richtext">
                    <div class="emoji-chunk">
                        <SmileOutlined @click="EmojiClick" />
                        <EmojiPicker v-if="emojiShow" @select="OnSelectEmoji"></EmojiPicker>
                    </div>
                    <a-upload name="file" class="form-uploader" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`" style="margin-left: 10px" @change="PhotoUploadChange">
                        <PictureOutlined style="font-size: 16px;" />
                    </a-upload>
                    <a-upload name="file" class="form-uploader" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`" style="margin-left: 10px" @change="FileUploadChange">
                        <PaperClipOutlined style="font-size: 16px;"/>
                    </a-upload>
                </div>
                <a-textarea class="OnlineService-input" v-model:value="textareaVal" :autoSize="{
                    minRows: 2, maxRows: 2
                }" placeholder="按 Ctrl + Enter 发送" @keyup.ctrl.enter="SendMessage(0)" />
                <div class="OnlineService-send">
                    <a-button type="primary" size="small" :loading="false" @click="SendMessage(0)">发送</a-button>
                </div>
            </div>
        </div>
    </div>
</template>
<script setup>
import { message, Empty } from 'ant-design-vue';
import EmojiPicker from 'vue3-emoji-picker';
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
import dayjs from 'dayjs';
const apiUrl = GetAppApiUrl();
import { onMounted, reactive, watch, watchEffect } from 'vue';
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
const useState = useStore();
const simpleImage = Empty.PRESENTED_IMAGE_SIMPLE;
let textareaVal = ref(''); // 聊天输入框
let onlineServiceRef = ref(null);
let userTitle = ref('');
let userList = ref([]);
let tarUserObj = reactive({});
let userId = ref([]);
let emojiShow = ref(false);

const formatMessageTime = (value) => {
    if (!value) return '';
    if (value instanceof Date) {
        return dayjs(value).format('YYYY-MM-DD HH:mm:ss');
    }

    const rawValue = String(value).trim();
    if (/^\d{4}-\d{1,2}-\d{1,2}\s+\d{1,2}:\d{1,2}:\d{1,2}$/.test(rawValue)) {
        return rawValue;
    }

    const parsed = dayjs(rawValue.replace(/-/g, '/'));
    return parsed.isValid() ? parsed.format('YYYY-MM-DD HH:mm:ss') : rawValue;
};

// 获取用户列表
const GetUserList = async () => {
    const { role } = useState.$state
    let { code, data } = role == 0 ? await POST(`/user/list`, { role: 10 }) : await POST(`/message/historyUserID`, { role: 10 });
    if (code != 0) return message.error('获取用户列表失败');
    userList.value = role == 0 ? data.map((res, idx) => {
        const { id } = res;
        useState.$state.messagesObj['user' + id] = [];
        useState.GetHistoryMessageList(0, 50, id, onlineServiceRef);
        return { ...res, activeFlag: idx == 0 ? true : false };
    }) : data.map((res, idx) => {
        const { fromId } = res;
        useState.$state.messagesObj['user' + fromId] = [];
        useState.GetHistoryMessageList(0, 50, fromId, onlineServiceRef);
        return { ...res, activeFlag: idx == 0 ? true : false };
    });
    userTitle.value = data[0].name;
    userId.value = role == 0 ? data[0].id : data[0].fromId;
    tarUserObj = data[0];
};
// 上传图片
const PhotoUploadChange = (info) => {
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        const { role,  userid, name, avatarurl } = useState.$state;
        const id =  role == 0 ? tarUserObj.id : tarUserObj.fromId;
        useState.SendSocket(userid, id, avatarurl, name, 1, info.file.response.data.url, 5);
    }
    if (info.file.status === 'error') {
        message.error('upload error');
    }
};
// 文件上传
const FileUploadChange = (info) => {
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        const { role,  userid, name, avatarurl } = useState.$state;
        const id =  role == 0 ? tarUserObj.id : tarUserObj.fromId;
        useState.SendSocket(userid, id, avatarurl, name, 2, '附件', 7, info.file.response.data.url, info.file.size);
    }
    if (info.file.status === 'error') {
        message.error('upload error');
    }
};
const GetFileExtension = (fileName) => {
    let str = '';
    switch (fileName.split('.').pop()) {
        case 'docx':
            str = 'FileWordOutlined';
            break;
        case 'xlsx':
            str = 'FileExcelOutlined';
            break;
        case 'ppt':
            str = 'FilePptOutlined';
            break;
        case 'pdf':
            str = 'FilePdfOutlined';
            break;
        case 'txt':
            str = 'FileTextOutlined';
            break;
        case 'zip':
            str = 'FileZipOutlined';
            break;
        case 'jpg':
            str = 'FileJpgOutlined';
            break;
        case 'mp4':
            str = 'VideoCameraOutlined';
            break;
        case 'webp':
        case 'png':
        case 'jpeg':
            str = 'FileImageOutlined';
            break;
        case 'gif':
            str = 'FileGifOutlined';
            break;
        default:
            break;
    }
    return str;
};
// 用户点击
const UserClick = (tarVal, tarIdx) => {
    const { role } = useState.$state
    userTitle.value = tarVal.name;
    tarUserObj = tarVal;
    const id =  role == 0 ? tarVal.id : tarVal.fromId;
    userId.value = id;
    userList.value = userList.value.map((res, idx) => {
        return { ...res, activeFlag: tarIdx == idx ? true : false };
    });
    useState.GetHistoryMessageList(0, 50, id, onlineServiceRef);
};
const SendMessage = async (contentType) => {
    const { role } = useState.$state
    if (contentType == 0 && textareaVal.value.trim().length <= 0) {
        message.error('发送信息不能为空');
        return;
    }
    const { userid, name, avatarurl } = useState.$state;
    const id =  role == 0 ? tarUserObj.id : tarUserObj.fromId;
    useState.SendSocket(userid, id, avatarurl, name, contentType, textareaVal.value.trim());
    textareaVal.value = '';
    setTimeout(() => {
        onlineServiceRef.value.scrollTop = onlineServiceRef.value.scrollHeight;
    }, 0);
};
// 表情
const EmojiClick = () => {
    emojiShow.value = !emojiShow.value;
};
// 选中表情
const OnSelectEmoji = (emoji) => {
    textareaVal.value = `${textareaVal.value} ${emoji.i}`;
    emojiShow.value = false;
};
onMounted(() => {
    GetUserList();
});
</script>
<style lang="scss" scoped>
.OnlineService {
    width: 100%;
    height: 100%;
    display: flex;


    &-userList {
        width: 280px;
        height: 100%;
        overflow-y: auto;
        background: #fff;
        display: flex;
        flex-direction: column;
        border-right: 1px solid #e2e8f0;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

        &-item {
            display: flex;
            align-items: center;
            padding: 16px;
            cursor: pointer;
            border-bottom: 1px solid #f1f5f9;
            transition: all 0.2s ease;

            &:hover {
                background: #f8fafc;
            }

            .item-touxiang {
                width: 44px;
                height: 44px;
                border-radius: 10px;
                object-fit: cover;
            }

            .item-username {
                font-size: 14px;
                font-weight: 500;
                color: #334155;
                margin-left: 12px;
            }
        }

        &-active {
            background: #f1f5f9;
            border-left: 3px solid #3b82f6;
        }
    }

    &-service {
        flex: 1;
        min-height: 800px;
        display: flex;
        flex-direction: column;
        margin-left: 24px;
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

        &-title {
            width: 100%;
            height: 60px;
            font-size: 18px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            border-bottom: 1px solid #f1f5f9;
            padding: 0 24px;
            box-sizing: border-box;
            background: #fafbfc;
            border-radius: 12px 12px 0 0;

            .titleName {
                font-weight: 600;
                color: #1e293b;
            }
        }

        &-content {
            flex: 1;
            overflow-y: auto;
            display: flex;
            flex-direction: column;
            padding: 16px 24px;
            box-sizing: border-box;
            background: #fafbfc;

            .message-left {
                width: 100%;
                margin: 12px 0;

                &-date {
                    text-align: center;
                    font-size: 12px;
                    color: #64748b;
                    margin-bottom: 8px;
                }

                &-content {
                    width: 100%;
                    display: flex;
                    justify-content: flex-start;
                    align-items: flex-start;

                    .left-content-message {
                        max-width: 70%;
                        margin-left: 12px;

                        .content-name {
                            font-size: 13px;
                            color: #64748b;
                            margin-bottom: 4px;
                        }

                        .content-message {
                            padding: 12px 16px;
                            border-radius: 16px;
                            border-top-left-radius: 4px;
                            background: #fff;
                            position: relative;
                            word-break: break-word;
                            line-height: 1.4;
                            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

                            &::before {
                                content: "";
                                position: absolute;
                                right: 100%;
                                top: 12px;
                                border-top: 6px solid transparent;
                                border-right: 6px solid #fff;
                                border-bottom: 6px solid transparent;
                            }
                            .anticon{
                                margin-right: 10px;
                            }
                        }
                    }
                }
            }

            .message-right {
                width: 100%;
                margin: 12px 0;

                &-date {
                    text-align: center;
                    font-size: 12px;
                    color: #64748b;
                    margin-bottom: 8px;
                }

                &-content {
                    display: flex;
                    align-items: flex-start;
                    justify-content: flex-end;

                    .right-content-message {
                        max-width: 70%;
                        margin-right: 12px;

                        .content-message {
                            padding: 12px 16px;
                            border-radius: 16px;
                            border-top-right-radius: 4px;
                            background: #3b82f6;
                            color: white;
                            position: relative;
                            word-break: break-word;
                            line-height: 1.4;
                            box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

                            &::before {
                                content: "";
                                position: absolute;
                                left: 100%;
                                top: 12px;
                                border-top: 6px solid transparent;
                                border-left: 6px solid #3b82f6;
                                border-bottom: 6px solid transparent;
                            }
                            .anticon{
                                margin-right: 10px;
                            }
                        }
                    }
                }
            }
        }

        &-textinput {
            display: flex;
            flex-direction: column;
            width: 100%;
            background-color: #fff;
            border-top: 1px solid #f1f5f9;
            border-radius: 0 0 12px 12px;

            .richtext {
                display: flex;
                align-items: center;
                width: 100%;
                height: 32px;
                padding: 0 16px;
                cursor: pointer;
                border-bottom: 1px solid #f1f5f9;

                .emoji-chunk {
                    position: relative;

                    .v3-emoji-picker {
                        position: absolute;
                        left: 0;
                        top: -320px;
                        z-index: 999;
                    }
                }
            }

            .OnlineService-input {
                width: 100%;
                border: none;
                background-color: #fff;
                padding: 16px;
                resize: none;

                &:focus {
                    box-shadow: none !important;
                    outline: none;
                }
            }

            .OnlineService-send {
                display: flex;
                justify-content: flex-end;
                margin: 12px 16px;
            }
        }

        &-service {
            width: 45px;
            height: 45px;
            background: skyblue;
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            border-radius: 50%;
            box-shadow: 0px 0px 50px 0px rgba(0, 0, 0, 0.1);
            margin: 20px 0 0;
            position: absolute;
            right: 36px;
            bottom: 50px;
            // top: 200px;
        }
    }
}
</style>
