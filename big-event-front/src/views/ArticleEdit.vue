<template>
  <MainLayout>
    <div class="article-edit-page fade-in">
      <div class="page-header card">
        <h2 class="page-title">✏️ {{ isEdit ? '编辑文章' : '发布新文章' }}</h2>
        <p class="page-subtitle">{{ isEdit ? '修改你的文章内容' : '分享你的想法和故事' }}</p>
      </div>

      <el-card class="form-card">
        <el-form 
          :model="form" 
          :rules="rules" 
          ref="formRef" 
          label-position="top"
          class="edit-form"
        >
          <el-row :gutter="24">
            <el-col :span="16">
              <!-- 标题 -->
              <el-form-item label="文章标题" prop="title">
                <el-input 
                  v-model="form.title" 
                  placeholder="请输入一个吸引人的标题..."
                  size="large"
                  class="title-input"
                />
              </el-form-item>

              <!-- 内容编辑区 -->
              <el-form-item label="文章内容" prop="content">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="12"
                  placeholder="在这里写下你的内容...支持Markdown格式"
                  resize="vertical"
                  class="content-textarea"
                />
              </el-form-item>
            </el-col>

            <el-col :span="8">
              <!-- 右侧设置面板 -->
              <div class="settings-panel">
                <!-- 分类选择 -->
                <div class="setting-group">
                  <label class="setting-label">📂 文章分类</label>
                  <el-select 
                    v-model="form.categoryId" 
                    placeholder="选择分类"
                    style="width: 100%"
                    size="large"
                  >
                    <el-option 
                      v-for="c in categories" 
                      :key="c.id" 
                      :label="c.categoryName" 
                      :value="c.id" 
                    />
                  </el-select>
                </div>

                <!-- 发布状态 -->
                <div class="setting-group">
                  <label class="setting-label">📊 发布状态</label>
                  <el-radio-group v-model="form.state" class="status-radio">
                    <el-radio-button value="已发布">
                      <el-icon><Check /></el-icon>
                      已发布
                    </el-radio-button>
                    <el-radio-button value="草稿">
                      <el-icon><Document /></el-icon>
                      草稿
                    </el-radio-button>
                  </el-radio-group>
                </div>

                <!-- 封面上传 -->
                <div class="setting-group">
                  <label class="setting-label">🖼️ 封面图片</label>
                  <div 
                    class="cover-upload-area"
                    @click="triggerFileInput"
                    :class="{ 'has-cover': form.coverImg }"
                  >
                    <img v-if="form.coverImg" :src="form.coverImg" class="cover-preview" />
                    <div v-else class="upload-placeholder">
                      <el-icon class="upload-icon"><Plus /></el-icon>
                      <span>点击上传封面</span>
                      <small>支持 JPG、PNG 格式</small>
                    </div>
                    <input
                      ref="fileInput"
                      type="file"
                      accept="image/*"
                      style="display: none"
                      @change="handleFileChange"
                    />
                  </div>
                </div>

                <!-- 操作按钮 -->
                <div class="action-buttons">
                  <el-button 
                    type="primary" 
                    size="large"
                    @click="handleSubmit"
                    class="submit-btn"
                  >
                    <el-icon><Check /></el-icon>
                    {{ isEdit ? '保存修改' : '发布文章' }}
                  </el-button>
                  <el-button 
                    size="large"
                    @click="$router.push('/home')"
                    class="cancel-btn"
                  >
                    取消返回
                  </el-button>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Check, Document, Plus } from '@element-plus/icons-vue';
import MainLayout from '../components/MainLayout.vue';
import { getCategoryList } from '../api/category';
import { addArticle, getArticleDetail, updateArticle } from '../api/article';
import { uploadFile } from '../api/upload';
import type { Article, Category } from '../types';

const router = useRouter();
const route = useRoute();
const categories = ref<Category[]>([]);
const formRef = ref<any>();
const fileInput = ref<HTMLInputElement | null>(null);

const form = reactive<Article>({
  id: 0,
  title: '',
  content: '',
  coverImg: '',
  state: '草稿',
  categoryId: null,
  createUser: 0,
  createTime: '',
  updateTime: '',
});

const isEdit = computed(() => !!route.params.id);

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 1, max: 30, message: '标题长度1-30', trigger: 'blur' },
  ],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  state: [{ required: true, message: '请选择状态', trigger: 'change' }],
  coverImg: [{ required: true, message: '请上传封面', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
};

const fetchCategories = async () => {
  const res = await getCategoryList();
  if (res.code === 0) {
    categories.value = res.data;
  }
};

const fetchArticle = async () => {
  if (!isEdit.value) return;
  const id = Number(route.params.id);
  const res = await getArticleDetail(id);
  if (res.code === 0) {
    Object.assign(form, res.data);
  }
};

const triggerFileInput = () => {
  fileInput.value?.click();
};

const handleFileChange = async (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;
  
  try {
    const res = await uploadFile(file);
    if (res.code === 0) {
      form.coverImg = res.data;
      ElMessage.success('封面上传成功');
    }
  } catch (error) {
    ElMessage.error('上传失败');
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  
  let res;
  if (isEdit.value) {
    res = await updateArticle(form);
  } else {
    res = await addArticle(form);
  }
  
  if (res.code === 0) {
    ElMessage.success(isEdit.value ? '修改成功' : '发布成功');
    router.push('/home');
  }
};

onMounted(() => {
  fetchCategories();
  fetchArticle();
});
</script>

<style scoped>
.article-edit-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  padding: 28px;
}

.page-title {
  font-size: 26px;
  font-weight: 700;
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 6px 0;
}

.page-subtitle {
  color: var(--text-color-light);
  font-size: 14px;
  margin: 0;
}

.form-card {
  border-radius: var(--radius-lg) !important;
}

.edit-form {
  padding: 20px 0;
}

.title-input :deep(.el-input__inner) {
  font-size: 18px;
  font-weight: 600;
}

.content-textarea :deep(.el-textarea__inner) {
  font-size: 15px;
  line-height: 1.8;
}

/* 右侧设置面板 */
.settings-panel {
  background: var(--background-color-dark);
  border-radius: var(--radius-md);
  padding: 24px;
  position: sticky;
  top: 20px;
}

.setting-group {
  margin-bottom: 24px;
}

.setting-group:last-child {
  margin-bottom: 0;
}

.setting-label {
  display: block;
  font-weight: 600;
  color: var(--text-color);
  margin-bottom: 10px;
  font-size: 14px;
}

.status-radio {
  display: flex;
  width: 100%;
}

.status-radio :deep(.el-radio-button__inner) {
  flex: 1;
}

/* 封面上传区域 */
.cover-upload-area {
  width: 100%;
  height: 180px;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.cover-upload-area:hover {
  border-color: var(--primary-color);
  background: rgba(102, 126, 234, 0.03);
}

.cover-upload-area.has-cover {
  border-style: solid;
  border-color: var(--success-color);
}

.cover-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  text-align: center;
  color: var(--text-color-light);
}

.upload-icon {
  font-size: 36px;
  color: var(--text-color-disabled);
  margin-bottom: 8px;
}

.upload-placeholder span {
  display: block;
  font-size: 14px;
  margin-bottom: 4px;
}

.upload-placeholder small {
  font-size: 12px;
  opacity: 0.7;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid var(--border-color);
}

.submit-btn {
  background: var(--primary-gradient) !important;
  border: none !important;
  height: 46px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
}

.cancel-btn {
  height: 42px !important;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .el-col-8 {
    width: 100%;
    max-width: 100%;
    flex: none;
    margin-top: 24px;
  }
  
  .settings-panel {
    position: static;
  }
}
</style>
