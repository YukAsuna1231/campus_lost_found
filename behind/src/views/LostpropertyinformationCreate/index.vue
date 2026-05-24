<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}失物信息</p><a-divider />

        <a-form ref="formRef" :model="formData" :rules="formRules" v-bind="{
            labelCol: { style: { width: '180px' } },
            labelAlign: 'right'
        }" @finish="OnSubmit">
            <a-row :gutter="24">

                <a-col :span="12">
                    <a-form-item label="名称" name="name">
                        <a-input v-model:value="formData.name" placeholder="请输入名称" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="简介" name="profile">
                        <a-input v-model:value="formData.profile" placeholder="请输入简介" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="详情" name="details">
                        <a-textarea v-model:value="formData.details" placeholder="请输入详情"
                            :auto-size="{ minRows: 10, maxRows: 10 }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="图片" name="photo">
                        <a-upload v-model:file-list="formData.photo" name="file" list-type="picture-card"
                            class="cover-uploader" :show-upload-list="false" :action="`${apiUrl}/api/file/upload`"
                            :maxCount="1" @change="PhotoUploadChange">
                            <a-image v-if="photoImageUrl" :src="photoImageUrl" :preview="false" />
                            <a-image v-else-if="formData.photo" :src="SetImgUrl(formData.photo[0].url)"
                                :preview="false" />
                            <div v-else class="coverDefault">
                                <PlusOutlined />
                                <div class="ant-upload-text">上传图片</div>
                            </div>
                        </a-upload>
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="轮播图" name="photos">
                        <a-upload v-model:file-list="formData.photos" name="file" list-type="picture-card"
                            class="cover-uploader" :action="`${apiUrl}/api/file/upload`">
                            <div class="coverDefault">
                                <PlusOutlined />
                                <div class="ant-upload-text">上传图片</div>
                            </div>
                        </a-upload>
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="认领地点" name="claimplace">
                        <a-input v-model:value="formData.claimplace" placeholder="请输入认领地点" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="联系方式" name="contactinformation">
                        <a-input v-model:value="formData.contactinformation" placeholder="请输入联系方式" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="状态" name="state">
                        <a-radio-group v-model:value="formData.state" placeholder="请选择状态">

                            <a-radio value="已认领">已认领</a-radio>

                            <a-radio value="未认领">未认领</a-radio>

                        </a-radio-group>
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="首页置顶" name="isTop">
                        <a-switch v-model:checked="formData.isTop" :checkedValue="1" :unCheckedValue="0" checked-children="是" un-checked-children="否" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="捡到时间" name="pickupthetime">
                        <a-date-picker v-model:value="formData.pickupthetime" format="YYYY-MM-DD HH:mm:ss"
                            valueFormat="YYYY-MM-DD HH:mm:ss" placeholder="选择时间"
                            :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }" />
                    </a-form-item>
                </a-col>

                <a-col :span="12">
                    <a-form-item label="捡到地点" name="pickuplocation">
                        <a-input v-model:value="formData.pickuplocation" placeholder="请输入捡到地点" />
                    </a-form-item>
                </a-col>


                <a-col :span="24">
                    <a-form-item class="form-actions">
                        <a-button type="primary" html-type="submit">提交</a-button>
                        <a-button style="margin-left: 10px" @click="OnReset">重置</a-button>
                    </a-form-item>
                </a-col>

            </a-row>
        </a-form>

    </div>
</template>
<script setup>
import { message } from "ant-design-vue";
import dayjs from "dayjs";
import { GetAppApiUrl, SetImgUrl } from "@/utils/auth/index";;
const apiUrl = GetAppApiUrl();
import { POST } from "@/utils/axios";
import { useStore } from "@/store";
const useState = useStore();
import { Editor, Toolbar } from "@wangeditor/editor-for-vue";
import "@wangeditor/editor/dist/css/style.css";
const router = useRouter();
const route = useRoute();

// 基础form相关
const formRef = ref(null);
const formData = reactive({});
const formRules = reactive({

    name: [
        {
            required: true,
            message: '请输入名称!',
            trigger: 'blur',
        }
    ],

});
let photoImageUrl = ref();

const PhotoUploadChange = info => {
    if (info.file.status === 'uploading') {
        return;
    }
    if (info.file.status === 'done') {
        // Get this url from response in real world.
        GetBase64(info.file.originFileObj, base64Url => {
            photoImageUrl.value = base64Url;
        });
    }
    if (info.file.status === 'error') {
        message.error('上传失败！');
    }
}

const GetBase64 = (img, callback) => {
    const reader = new FileReader();
    reader.addEventListener('load', () => callback(reader.result));
    reader.readAsDataURL(img);
}

const mode = 'default';
const toolbarConfig = {
    excludeKeys: [
        "group-video", "fullScreen"
    ]
};
const editorConfig = {
    placeholder: '请输入内容...',
    MENU_CONF: {
        uploadImage: {
            server: `${apiUrl}/api/file/upload`,
            fieldName: 'file',
            methods: 'post',
            // 单个文件上传成功之后
            onSuccess(file, res) { },
            // 自定义插入图片
            customInsert(res, insertFn) {
                const { code, data } = res;
                if (code != 0) return;
                const { url, alt, href } = data;
                insertFn(SetImgUrl(url), alt, href);
            },
        },
    },
};



// 提交
const OnSubmit = async (values) => {
    const { id } = formData;
    const data = Object.assign(values, formData, {
        id,

        photo: formData.photo ? formData.photo[0]?.url == undefined ? values.photo[0]?.response?.data?.url : values.photo[0]?.url : undefined,

        photos: formData.photos ? JSON.stringify(formData.photos.map(i => i.url != undefined ? i.url : i.response.data.url)) : undefined,

    })
    const { code } = await POST(`/lostpropertyinformation/${id != undefined ? "update" : "save"}`, data);
    if (code != 0) return message.error('创建失败');

    router.push('/lostpropertyinformationList');

}
// 重置表单
const OnReset = () => {
    formRef.value.resetFields();
}


onMounted(() => {

    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);

            Object.assign(formData, editObj, {

                photo: editObj.photo ? [Object.assign({ url: SetImgUrl(editObj.photo) })] : undefined,

                photos: editObj.photos ? JSON.parse(editObj.photos).map((i) => ({ url: SetImgUrl(i) })) : [],

            })

        })
    }
})
// 组件销毁时，也及时销毁编辑器
onBeforeUnmount(() => {



})
</script>
<style lang="scss" scoped>
.CreateTemplate {
    max-height: calc(100vh - 170px);
    overflow-y: auto;
    min-height: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    padding: 24px 0;

    .title {
        font-size: 24px;
        font-weight: 600;
        color: #1f2937;
        margin-bottom: 8px;
        line-height: 1.4;
        padding: 0 24px;
    }

    :deep(.ant-divider) {
        margin: 16px 0 24px 0;
        border-color: #e5e7eb;
    }

    :deep(.ant-image) {
        width: 100%;
        height: 100px;

        .ant-image-img {
            height: 100%;
        }
    }

    :deep(.ant-form) {
        flex: 1;
        padding: 0 24px;
        box-sizing: border-box;
    }

    :deep(.ant-form-item) {
        align-items: flex-start;
        margin-bottom: 24px;
    }

    :deep(.ant-form-item-label) {
        min-height: 40px;
        display: flex;
        align-items: flex-start;
        justify-content: flex-end;
        padding-top: 6px;
    }

    :deep(.ant-form-item-control) {
        width: 100%;
    }

    :deep(.ant-input),
    :deep(.ant-input-textarea),
    :deep(.ant-input-textarea textarea),
    :deep(.ant-picker),
    :deep(.ant-radio-group) {
        width: 100%;
    }

    :deep(.ant-row) {
        margin-left: 0 !important;
        margin-right: 0 !important;
    }

    .cover-uploader {
        :deep(.ant-upload.ant-upload-select) {
            width: 200px;
            height: 200px;
        }
    }

    .toolbarAndeditor {
        border-radius: 8px;

        :deep(.w-e-toolbar) {
            border-top-left-radius: 8px;
            border-top-right-radius: 8px;
        }
    }

    :deep(.form-actions .ant-form-item-control-input-content) {
        display: flex;
        justify-content: flex-start;
    }
}
</style>
