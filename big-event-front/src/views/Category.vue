<template>
  <MainLayout>
    <div class="category-page fade-in">
      <!-- 页面头部 -->
      <div class="page-header card">
        <div class="header-left">
          <h2 class="page-title">📂 分类管理</h2>
          <p class="page-subtitle">管理文章分类，让内容更有条理</p>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="openDialog()">
            <el-icon><Plus /></el-icon>
            添加分类
          </el-button>
        </div>
      </div>

      <!-- 分类列表 -->
      <el-card class="list-card">
        <div v-if="categories.length > 0" class="category-grid">
          <TransitionGroup name="category-list">
            <div 
              v-for="(category, index) in categories" 
              :key="category.id"
              class="category-item"
              :style="{ animationDelay: `${index * 0.08}s` }"
            >
              <div class="category-icon">
                {{ getCategoryEmoji(category.categoryName) }}
              </div>
              
              <div class="category-info">
                <h3 class="category-name">{{ category.categoryName }}</h3>
                <p class="category-alias">{{ category.categoryAlias || '暂无别名' }}</p>
                <span class="category-time">
                  <el-icon><Calendar /></el-icon>
                  {{ formatDate(category.createTime) }}
                </span>
              </div>

              <div class="category-actions">
                <el-button 
                  type="primary" 
                  size="small" 
                  text
                  @click="openDialog(category)"
                >
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-popconfirm
                  title="确认删除该分类？"
                  confirm-button-text="确定"
                  cancel-button-text="取消"
                  @confirm="handleDelete(category.id)"
                >
                  <template #reference>
                    <el-button type="danger" size="small" text>
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
          </TransitionGroup>
        </div>

        <div v-else class="empty-state">
          <div class="empty-state-icon">📂</div>
          <div class="empty-state-text">暂无分类</div>
          <el-button type="primary" @click="openDialog()">
            创建第一个分类
          </el-button>
        </div>
      </el-card>

      <!-- 添加/编辑对话框 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="dialogTitle" 
        width="480px"
        class="category-dialog"
        :close-on-click-modal="false"
      >
        <el-form 
          :model="form" 
          :rules="rules" 
          ref="formRef" 
          label-position="top"
        >
          <el-form-item label="分类名称" prop="categoryName">
            <el-input 
              v-model="form.categoryName" 
              placeholder="例如：技术、生活、学习..."
              size="large"
            />
          </el-form-item>
          
          <el-form-item label="分类别名（可选）" prop="categoryAlias">
            <el-input 
              v-model="form.categoryAlias" 
              placeholder="用于显示的简短名称"
              size="large"
            />
          </el-form-item>
        </el-form>
        
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="dialogVisible = false" size="large">
              取消
            </el-button>
            <el-button 
              type="primary" 
              @click="handleSave" 
              size="large"
              class="submit-btn"
            >
              {{ isEdit ? '保存修改' : '创建分类' }}
            </el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Edit, Delete, Calendar } from '@element-plus/icons-vue';
import MainLayout from '../components/MainLayout.vue';
import { getCategoryList, addCategory, updateCategory, deleteCategory } from '../api/category';
import type { Category } from '../types';

const router = useRouter();
const route = useRoute();
const categories = ref<Category[]>([]);
const dialogVisible = ref(false);
const form = ref<Partial<Category>>({});
const formRef = ref();

const isEdit = computed(() => !!form.value.id);
const dialogTitle = computed(() => (isEdit.value ? '编辑分类' : '添加新分类'));

watch(() => route.path, (newPath) => {
  if (newPath === '/category/add') {
    openDialog();
  }
});

const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  categoryAlias: [{ required: true, message: '请输入分类别名', trigger: 'blur' }],
};

const fetchCategories = async () => {
  const res = await getCategoryList();
  if (res.code === 0) {
    categories.value = res.data;
  }
};

const openDialog = (row?: Category) => {
  if (row) {
    form.value = { ...row };
  } else {
    form.value = { categoryName: '', categoryAlias: '' };
  }
  dialogVisible.value = true;
};

const handleSave = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  
  let res;
  if (isEdit.value) {
    res = await updateCategory(form.value as Category);
  } else {
    res = await addCategory(form.value as Category);
  }
  
  if (res.code === 0) {
    ElMessage.success(isEdit.value ? '修改成功' : '创建成功');
    dialogVisible.value = false;
    fetchCategories();
    
    if (route.path === '/category/add') {
      router.push('/category');
    }
  }
};

const handleDelete = async (id: number) => {
  const res = await deleteCategory(id);
  if (res.code === 0) {
    ElMessage.success('删除成功');
    fetchCategories();
  }
};

const formatDate = (dateString: string): string => {
  if (!dateString) return '';
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const getCategoryEmoji = (name: string): string => {
  const emojiMap: Record<string, string> = {
    '技术': '💻',
    '生活': '🌟',
    '工作': '💼',
    '学习': '📚',
    '娱乐': '🎮',
    '其他': '📌'
  };
  return emojiMap[name] || '📁';
};

onMounted(() => {
  fetchCategories();
});
</script>

<style scoped>
.category-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
  padding: 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  flex: 1;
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

.list-card {
  border-radius: var(--radius-lg) !important;
}

/* 分类网格 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

/* 单个分类项 */
.category-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color-light);
  transition: all 0.3s ease;
  animation: fadeInUp 0.5s ease-out both;
}

.category-item:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-4px);
  border-color: transparent;
}

.category-icon {
  font-size: 42px;
  flex-shrink: 0;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08), rgba(118, 75, 162, 0.08));
  border-radius: var(--radius-md);
}

.category-info {
  flex: 1;
  min-width: 0;
}

.category-name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-color);
  margin: 0 0 6px 0;
}

.category-alias {
  font-size: 13px;
  color: var(--text-color-secondary);
  margin: 0 0 8px 0;
}

.category-time {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-color-light);
}

.category-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* 对话框样式 */
.category-dialog :deep(.el-dialog) {
  border-radius: var(--radius-lg) !important;
}

.category-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.category-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-color);
}

.category-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color-light);
}

.submit-btn {
  background: var(--primary-gradient) !important;
  border: none !important;
  min-width: 120px;
}

/* 过渡动画 */
.category-list-enter-active,
.category-list-leave-active {
  transition: all 0.4s ease;
}

.category-list-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.category-list-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
  }

  .category-grid {
    grid-template-columns: 1fr;
  }

  .category-item {
    flex-wrap: wrap;
  }

  .category-actions {
    width: 100%;
    justify-content: flex-end;
    padding-top: 12px;
    border-top: 1px solid var(--border-color-light);
  }
}
</style>
