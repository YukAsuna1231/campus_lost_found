<template>
    <div class="PersonalCenter">
        <div class="profile-container">
            <div class="profile-layout">
                <!-- 左侧部分 -->
                <div class="profile-left">
                    <!-- 页面头部 -->
                    <div class="profile-header">
                        <div class="avatar-section">
                            <a-upload class="avatar-upload-wrapper" name="file" :action="`${apiUrl}/api/file/upload`"
                                list-type="picture-card" :show-upload-list="false" :max-count="1"
                                @change="UploadChange">
                                <div class="avatar-container">
                                    <div class="avatar-circle">
                                        <img v-if="imageUrl" :src="imageUrl" alt="avatar" />
                                        <img v-else-if="formData.avatarurl" :src="SetImgUrl(formData.avatarurl)"
                                            alt="avatar" />
                                        <UserOutlined v-else />
                                    </div>
                                    <div class="avatar-overlay">
                                        <CameraOutlined />
                                    </div>
                                </div>
                            </a-upload>
                        </div>
                        <div class="user-info">
                            <h1 class="user-name">{{ formData.name || '用户中心' }}</h1>
                            <p class="user-account">@{{ formData.username || '未设置账号' }}</p>
                        </div>
                        <div class="header-actions">
                            <a-button type="primary" size="large" @click="editBtnFlag ? UpdateConfig(0) : Save()">
                                {{ editBtnFlag ? '编辑模式' : '保存修改' }}
                            </a-button>
                        </div>
                    </div>
                </div>

                <!-- 右侧部分 -->
                <div class="profile-right">
                    <!-- 表单主体 -->
                    <div class="profile-body">
                        <a-form ref="formRef" :model="formData" class="profile-form" :layout="'vertical'">
                            <a-row :gutter="[24, 24]">
                                <!-- 基本信息 -->
                                <a-col :xs="24" :md="12">
                                    <a-card class="form-card" title="基本信息" :bordered="false">
                                        <template #extra>
                                            <UserOutlined />
                                        </template>
                                        <a-form-item label="用户账号" name="username" :rules="formRules.username">
                                            <a-input v-model:value="formData.username" placeholder="请输入用户账号"
                                                :disabled="editBtnFlag" size="large">
                                                <template #prefix>
                                                    <IdcardOutlined />
                                                </template>
                                            </a-input>
                                        </a-form-item>
                                        <a-form-item label="真实姓名" name="name" :rules="formRules.name">
                                            <a-input v-model:value="formData.name" placeholder="请输入真实姓名"
                                                :disabled="editBtnFlag" size="large">
                                                <template #prefix>
                                                    <UserOutlined />
                                                </template>
                                            </a-input>
                                        </a-form-item>
                                    </a-card>
                                </a-col>

                                <!-- 联系方式 -->
                                <a-col :xs="24" :md="12">
                                    <a-card class="form-card" title="联系方式" :bordered="false">
                                        <template #extra>
                                            <MailOutlined />
                                        </template>
                                        <a-form-item label="邮箱地址" name="email" :rules="formRules.email">
                                            <a-input v-model:value="formData.email" placeholder="请输入邮箱地址"
                                                :disabled="editBtnFlag" size="large">
                                                <template #prefix>
                                                    <MailOutlined />
                                                </template>
                                            </a-input>
                                        </a-form-item>
                                        <a-form-item label="手机号码" name="phone" :rules="formRules.phone">
                                            <a-input v-model:value="formData.phone" placeholder="请输入手机号码"
                                                :disabled="editBtnFlag" size="large">
                                                <template #prefix>
                                                    <PhoneOutlined />
                                                </template>
                                            </a-input>
                                        </a-form-item>
                                    </a-card>
                                </a-col>

                                <!-- 基本设置 -->
                                <a-col :xs="24" :md="12">
                                    <a-card class="form-card" title="基本设置" :bordered="false">
                                        <template #extra>
                                            <SettingOutlined />
                                        </template>
                                        <a-form-item label="性别选择" name="gender" :rules="formRules.gender">
                                            <a-radio-group v-model:value="formData.gender" :disabled="editBtnFlag"
                                                size="large" class="gender-radio-group">
                                                <a-radio value="男" class="gender-radio">
                                                    <template #radio>
                                                        <a-avatar
                                                            :style="{ backgroundColor: formData.gender === '男' ? '#1890ff' : '#f0f0f0', color: formData.gender === '男' ? '#fff' : '#666' }">
                                                            <ManOutlined />
                                                        </a-avatar>
                                                    </template>
                                                    男性
                                                </a-radio>
                                                <a-radio value="女" class="gender-radio">
                                                    <template #radio>
                                                        <a-avatar
                                                            :style="{ backgroundColor: formData.gender === '女' ? '#eb2f96' : '#f0f0f0', color: formData.gender === '女' ? '#fff' : '#666' }">
                                                            <WomanOutlined />
                                                        </a-avatar>
                                                    </template>
                                                    女性
                                                </a-radio>
                                            </a-radio-group>
                                        </a-form-item>
                                    </a-card>
                                </a-col>
                            </a-row>
                        </a-form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>
<script setup>
import { message } from 'ant-design-vue';
import { CameraOutlined, ManOutlined, SettingOutlined, IdcardOutlined, WomanOutlined, MailOutlined, PhoneOutlined, UserOutlined } from '@ant-design/icons-vue';
import { GetAppApiUrl, SetImgUrl } from '@/utils/auth/index';
import verify from '@/utils/verify';
import { POST } from '@/utils/axios';
import { useStore } from '@/store';
import { useradminPath } from '@/utils/const/reqUrlPath';

const apiUrl = GetAppApiUrl();
const useState = useStore();
const formRef = ref(null);
const reqUrl = computed(() => useState.GetReqUrl() || useradminPath);

const formData = reactive({});
const formRules = {
    username: [
        {
            required: true,
            message: '请输入用户账号!',
            trigger: 'blur',
        },
    ],
    name: [
        {
            required: true,
            message: '请输入用户姓名!',
            trigger: 'blur',
        },
    ],
    gender: [
        {
            required: true,
            message: '请选择性别!',
            trigger: 'blur',
        },
    ],
    phone: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isPhoneNotNull,
        },
    ],
    email: [
        {
            required: true,
            trigger: 'blur',
            validator: verify.isEmailNotNull,
        },
    ],
};

const imageUrl = ref('');
const editBtnFlag = ref(true);

const GetBase64 = (img, callback) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result));
    reader.readAsDataURL(img);
};

const UploadChange = (info) => {
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        const { file } = info;
        const { url } = file.response.data;
        formData.avatarurl = url;
        GetBase64(info.file.originFileObj, (base64Url) => {
            imageUrl.value = base64Url;
        });
    }
    if (info.file.status === 'error') {
        message.error('上传失败');
    }
};

const GetUserInfo = async () => {
    const { userid } = useState.$state;
    const resultRes = await POST(`/${reqUrl.value}/info`, {
        id: userid,
    });
    const { code } = resultRes;
    if (code == 0) {
        Object.assign(formData, resultRes.data);
    }
};

const UpdateConfig = (flag) => {
    editBtnFlag.value = flag ? true : false;
};

const Save = () => {
    formRef.value
        .validate()
        .then(async () => {
            const { avatarurl, name } = formData;
            const { userid } = useState.$state;
            const resultRes = await POST(
                `/${reqUrl.value}/update`,
                Object.assign(formData, {
                    id: userid,
                    password: undefined,
                }),
            );
            if (resultRes.code == 0) {
                UpdateConfig(1);
                useState.$state.avatarurl = avatarurl;
                useState.$state.name = name;
                message.success('保存成功');
            }
        })
        .catch(() => {
            message.error('表单校验未通过');
        });
};

onMounted(() => {
    GetUserInfo();
    initScrollAnimations();
});

const initScrollAnimations = () => {
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px',
    };

    const observer = new IntersectionObserver((entries) => {
        entries.forEach((entry) => {
            if (entry.isIntersecting) {
                const element = entry.target;
                const delay = element.dataset.delay || '0';

                element.style.animationDelay = `${delay}s`;
                element.classList.add('animate');
                observer.unobserve(element);
            }
        });
    }, observerOptions);

    document.querySelectorAll('[data-animate]').forEach((element) => {
        observer.observe(element);
    });
};

onBeforeUnmount(() => {
    UpdateConfig(1);
});
</script>

<style lang="scss" scoped>
.PersonalCenter {
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    position: relative;
    min-height: 100%;

    &::before {
        content: '';
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: radial-gradient(ellipse at top left, rgba(255, 255, 255, 0.8) 0%, transparent 50%), radial-gradient(ellipse at bottom right, rgba(173, 216, 230, 0.3) 0%, transparent 50%);
        pointer-events: none;
        z-index: -1;
    }
}

.profile-container {
    max-width: 1440px;
    margin: 0 auto;
    position: relative;
    z-index: 1;
    padding-right: 8px;
}

/* ===== 左右布局 ===== */
.profile-layout {
    display: grid;
    grid-template-columns: 380px 1fr;
    gap: 40px;
    align-items: start;
    min-height: calc(100vh - 64px);
}

.profile-left {
    position: relative;
}

.profile-right {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

/* ===== 页面头部 ===== */
.profile-header {
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(20px);
    border-radius: 20px;
    padding: 48px 36px;
    margin-bottom: 0;
    box-shadow:
        0 10px 40px rgba(0, 0, 0, 0.08),
        0 2px 10px rgba(0, 0, 0, 0.04);
    border: 1px solid rgba(255, 255, 255, 0.2);
    height: fit-content;
    position: sticky;
    top: 32px;
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
        transform: translateY(-4px);
        box-shadow:
            0 20px 60px rgba(0, 0, 0, 0.12),
            0 4px 20px rgba(0, 0, 0, 0.08);
    }
}

.avatar-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 32px;
}

.avatar-upload-wrapper {
    :deep(.ant-upload) {
        width: auto !important;
        height: auto !important;
        border: none !important;
        background: none !important;
        padding: 0 !important;
    }
}

.avatar-container {
    position: relative;
    cursor: pointer;
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
    border-radius: 50%;

    &:hover {
        transform: scale(1.08) rotate(5deg);
        box-shadow: 0 16px 40px rgba(25, 103, 210, 0.4);

        .avatar-circle {
            border-color: rgba(255, 255, 255, 1);
        }
    }
}

.avatar-circle {
    width: 90px;
    height: 90px;
    border-radius: 50%;
    background: linear-gradient(135deg, #1967d2 0%, #1557b0 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32px;
    color: #ffffff;
    overflow: hidden;
    border: 4px solid rgba(255, 255, 255, 0.9);
    box-shadow:
        0 8px 32px rgba(25, 103, 210, 0.3),
        0 4px 16px rgba(0, 0, 0, 0.1);
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;

    &::before {
        content: '';
        position: absolute;
        top: -2px;
        left: -2px;
        right: -2px;
        bottom: -2px;
        background: linear-gradient(45deg, #ff6b6b, #4ecdc4, #45b7d1, #96ceb4);
        border-radius: 50%;
        z-index: -1;
        opacity: 0;
        transition: opacity 0.3s ease;
    }

    &:hover::before {
        opacity: 1;
    }

    img {
        width: 100%;
        height: 100%;
        object-fit: cover;
    }

    .anticon {
        color: #999;
        font-size: 36px;
    }
}

.avatar-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.6);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 18px;
    opacity: 0;
    transition: opacity 0.2s ease;
}

.avatar-container:hover .avatar-overlay {
    opacity: 1;
}

.user-info {
    width: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
}

.user-name {
    font-size: 28px;
    font-weight: 700;
    background: linear-gradient(135deg, #1967d2 0%, #1557b0 100%);
    background-clip: text;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin: 0 0 12px 0;
    line-height: 1.2;
    letter-spacing: -0.8px;
    text-align: center;
}

.user-account {
    font-size: 15px;
    color: #64748b;
    margin: 0;
    font-weight: 500;
    letter-spacing: 0.5px;
    background: rgba(100, 116, 139, 0.08);
    padding: 8px 16px;
    border-radius: 20px;
    display: inline-block;
    backdrop-filter: blur(10px);
}

.header-actions {
    width: 100%;
    margin-top: 16px;
    display: flex;
    align-items: center;
    justify-content: center;

    :deep(.ant-btn) {
        height: 48px;
        padding: 0 32px;
        border-radius: 24px;
        font-weight: 600;
        font-size: 16px;
        background: linear-gradient(135deg, #1967d2 0%, #1557b0 100%);
        border: none;
        box-shadow: 0 8px 24px rgba(25, 103, 210, 0.3);
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

        &:hover {
            transform: translateY(-2px);
            box-shadow: 0 12px 32px rgba(25, 103, 210, 0.4);
            background: linear-gradient(135deg, #1967d2 0%, #1557b0 100%);
        }

        &:active {
            transform: translateY(0);
        }
    }
}

/* ===== 表单主体 ===== */
.profile-body {
    display: flex;
    flex-direction: column;
    gap: 24px;
    flex: 1;
}

.profile-form {
    .form-card {
        background: rgba(255, 255, 255, 0.95);
        backdrop-filter: blur(20px);
        border-radius: 16px;
        box-shadow:
            0 8px 32px rgba(0, 0, 0, 0.06),
            0 2px 8px rgba(0, 0, 0, 0.04);
        border: 1px solid rgba(255, 255, 255, 0.3);
        overflow: hidden;
        transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
        position: relative;

        &::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 3px;
            background: linear-gradient(90deg, #1967d2 0%, #1557b0 50%, #2c7cd6 100%);
            opacity: 0;
            transition: opacity 0.3s ease;
        }

        &:hover {
            transform: translateY(-6px);
            box-shadow:
                0 20px 60px rgba(0, 0, 0, 0.1),
                0 8px 24px rgba(0, 0, 0, 0.08);
            border-color: rgba(25, 103, 210, 0.2);

            &::before {
                opacity: 1;
            }
        }

        :deep(.ant-card-head) {
            border-bottom: 1px solid rgba(25, 103, 210, 0.1);
            padding: 24px 28px 20px;
            background: rgba(25, 103, 210, 0.02);

            .ant-card-head-title {
                font-size: 17px;
                font-weight: 700;
                background: linear-gradient(135deg, #1967d2 0%, #1557b0 100%);
                background-clip: text;
                -webkit-background-clip: text;
                -webkit-text-fill-color: transparent;
                display: flex;
                align-items: center;
                gap: 10px;
            }

            .ant-card-extra {
                color: #1967d2;
                font-size: 18px;
                transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

                &:hover {
                    color: #1557b0;
                    transform: scale(1.1);
                }
            }
        }

        :deep(.ant-card-body) {
            padding: 28px;
        }
    }

    :deep(.ant-form-item-label) {
        label {
            font-weight: 500;
            color: #333;
            font-size: 14px;
        }
    }

    :deep(.ant-input-affix-wrapper) {
        min-height: 48px;
        border: 2px solid #e2e8f0;
        border-radius: 10px;
        padding: 0 14px;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        background: rgba(255, 255, 255, 0.8);
        backdrop-filter: blur(10px);
        display: flex;
        align-items: center;

        &:hover {
            border-color: #1967d2;
            background: rgba(255, 255, 255, 0.95);
            transform: translateY(-1px);
        }

        &.ant-input-affix-wrapper-focused,
        &:focus-within {
            border-color: #1967d2;
            box-shadow:
                0 0 0 4px rgba(102, 126, 234, 0.1),
                0 8px 24px rgba(102, 126, 234, 0.15);
            background: rgba(255, 255, 255, 1);
            transform: translateY(-2px);
        }

        &.ant-input-affix-wrapper-disabled {
            background: rgba(248, 250, 252, 0.8);
            border-color: #e2e8f0;
            opacity: 0.7;
        }
    }

    :deep(.ant-input-affix-wrapper .ant-input) {
        border: none;
        box-shadow: none;
        background: transparent;
        font-size: 15px;
        padding: 0 0 0 10px;
        height: auto;

        &:hover,
        &:focus {
            border: none;
            box-shadow: none;
            background: transparent;
            transform: none;
        }

        &:disabled {
            background: transparent;
            color: #94a3b8;
            cursor: not-allowed;
        }

        &::placeholder {
            color: #94a3b8;
            font-weight: 500;
        }
    }

    :deep(.ant-input-prefix) {
        color: #666;
        margin-right: 0;
        font-size: 16px;
        display: flex;
        align-items: center;
    }

    :deep(.ant-form-item) {
        margin-bottom: 16px;
    }
}

/* ===== 性别选择器 ===== */
.gender-radio-group {
    display: flex;
    gap: 16px;
    padding: 4px;

    .gender-radio {
        flex: 1;
        margin: 0;
        min-height: 56px;
        border: 2px solid #e2e8f0;
        border-radius: 12px;
        background: rgba(255, 255, 255, 0.9);
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

        &:hover {
            border-color: #1967d2;
            transform: translateY(-2px);
            box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
        }
    }

    :deep(.ant-radio-wrapper) {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
        width: 100%;
        min-height: 56px;
        margin: 0;
        padding: 0 18px;
    }

    :deep(.ant-radio) {
        top: 0;
    }

    :deep(.ant-radio + span) {
        padding-inline-start: 0;
        font-weight: 600;
        font-size: 15px;
        color: #475569;
    }

    :deep(.ant-radio-wrapper-checked) {
        border-color: #1967d2;
        background: rgba(25, 103, 210, 0.08);
        box-shadow: 0 10px 28px rgba(102, 126, 234, 0.18);
    }
}

/* ===== 响应式设计 ===== */
@media (max-width: 1024px) {
    .profile-right {
        gap: 16px;
    }

    .profile-form {
        .form-card {
            :deep(.ant-card-body) {
                padding: 24px;
            }
        }
    }
}

@media (max-width: 768px) {
    .PersonalCenter {
        padding: 20px 16px;

        &::before {
            background: radial-gradient(ellipse at center, rgba(255, 255, 255, 0.9) 0%, transparent 70%), radial-gradient(ellipse at bottom, rgba(173, 216, 230, 0.2) 0%, transparent 60%);
        }
    }

    .profile-layout {
        grid-template-columns: 1fr;
        gap: 24px;
    }

    .profile-left {
        order: 0;
    }

    .profile-right {
        order: 1;
        gap: 20px;
    }

    .profile-header {
        padding: 36px 28px;
        border-radius: 16px;
        margin-bottom: 0;
        position: static;
        backdrop-filter: blur(16px);

        &:hover {
            transform: translateY(-2px);
        }
    }

    .avatar-section {
        gap: 28px;
    }

    .avatar-circle {
        width: 76px;
        height: 76px;
        font-size: 26px;
        border-width: 3px;

        &:hover {
            transform: scale(1.05) rotate(2deg);
        }
    }

    .user-name {
        font-size: 22px;
        text-align: center;
        margin-bottom: 8px;
    }

    .user-account {
        font-size: 14px;
        text-align: center;
        padding: 6px 14px;
    }

    .profile-body {
        gap: 16px;
    }

    .profile-form {
        .form-card {
            &:hover {
                transform: translateY(-3px);
            }

            :deep(.ant-card-head) {
                padding: 18px 22px 14px;
            }

            :deep(.ant-card-body) {
                padding: 22px;
            }
        }
    }

    .gender-radio-group {
        flex-direction: row;
        gap: 12px;

        .gender-radio {
            padding: 12px 18px;

            &:hover {
                transform: translateY(-2px);
            }
        }
    }
}

@media (max-width: 600px) {
    .profile-form {
        a-col {
            &:nth-child(1),
            &:nth-child(2),
            &:nth-child(3) {
                grid-column: 1 / -1 !important;
            }
        }
    }
}

@media (max-width: 480px) {
    .PersonalCenter {
        padding: 16px 12px;
    }

    .profile-header {
        padding: 28px 20px;
        border-radius: 12px;
        margin-bottom: 0;
        position: static;
        backdrop-filter: blur(12px);
    }

    .avatar-circle {
        width: 68px;
        height: 68px;
        font-size: 22px;
        border-width: 2px;

        &:hover {
            transform: scale(1.03) rotate(1deg);
        }
    }

    .user-name {
        font-size: 20px;
    }

    .user-account {
        font-size: 13px;
        padding: 5px 12px;
    }

    .profile-form {
        .form-card {
            :deep(.ant-card-head) {
                padding: 12px 16px 8px;

                .ant-card-head-title {
                    font-size: 14px;
                }
            }

            :deep(.ant-card-body) {
                padding: 16px;
            }
        }

        :deep(.ant-input) {
            font-size: 13px;
            padding: 6px 10px;
        }
    }

    .gender-radio-group {
        .gender-radio {
            padding: 10px 16px;

            &:hover {
                transform: translateY(-1px);
            }

            :deep(.ant-radio-wrapper) {
                span:last-child {
                    font-size: 13px;
                }
            }
        }
    }
}
</style>
