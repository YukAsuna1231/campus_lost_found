
<template>
    <div class="CreateTemplate">
        <p class="title">{{ formData.id ? '修改' : '录入' }}失物认领</p><a-divider />
        
                <a-form 
                    ref="formRef"    
                    :model="formData"
                    :rules="formRules"
                    
                    v-bind="{ 
                        labelCol: { style: { width: '180px' } } 
                    }"
                
                    @finish="OnSubmit">
                    <a-row :gutter="24">
                        
                                <a-col :span="12" >
                                    <a-form-item label="物品名称"  name="name">
                                        <a-select 
                                            v-model:value="formData.name" 
                                            :options="nameSelectList"
                                            @focus="GetNameClassify"
                                            allowClear
                                            placeholder="请选择物品名称">
                                        </a-select>
                                    </a-form-item>
                                </a-col>
                            
                            <a-col :span="12" >
                                <a-form-item label="认领原因"  name="reasonforclaim">
                                    <a-textarea v-model:value="formData.reasonforclaim" placeholder="请输入认领原因"
                                            :auto-size="{ minRows: 10, maxRows: 10 }" />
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
                    
                });
                
                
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
                            onSuccess(file, res) {},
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
            
const nameSelectList = ref([])                    

                // 提交
                const OnSubmit = async (values) => {
                    const { id } = formData;
                    const data = Object.assign(values, formData, {
                        id,
                        
                                // userid: formData.name,
                                name: values.name ? nameSelectList.value.filter(i => i.value == values.name)[0].label : "",
                            
                    })
                    const { code } = await POST(`/claimtheitem/${id != undefined ? "update" : "save"}`, data);
                    if (code != 0) return message.error('创建失败');
                    
    router.push('/claimtheitemList');
                        
                }
                // 重置表单
                const OnReset = () => {
                    formRef.value.resetFields();
                }
            

                    // 获取物品名称
                    const GetNameClassify = async () => {
                    const { code, data } = await POST('/lostpropertyinformation/list');
                    if (code != 0) return;
                    nameSelectList.value = data.map(i => {
                            return Object.assign(i, {
                                value: i.name,
                                label: i.name
                            })
                        })
                    }
                
onMounted(() => {
    GetNameClassify()
    const { type, editVal } = history.state;
    if (type == 1) {
        nextTick(() => {
            const editObj = JSON.parse(editVal);
             
                Object.assign(formData, editObj, {
                    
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

    :deep(.ant-select),
    :deep(.ant-input-textarea),
    :deep(.ant-input-textarea textarea) {
        width: 100%;
    }

    :deep(.ant-row) {
        margin-left: 0 !important;
        margin-right: 0 !important;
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
        
