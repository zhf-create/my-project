<template>
  <MainLayout>
    <div class="home-page fade-in">
      <!-- 页面标题和操作区 -->
      <div class="page-header">
        <div class="header-left">
          <h2 class="page-title">📝 文章管理</h2>
          <p class="page-subtitle">管理和查看你的所有文章</p>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="$router.push('/article/edit')">
            <el-icon><Plus /></el-icon>
            发布新文章
          </el-button>
        </div>
      </div>

      <!-- 筛选和搜索区域 -->
      <div class="filter-section card">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="分类">
            <el-select 
              v-model="filterForm.categoryId" 
              placeholder="全部分类" 
              clearable 
              style="width: 180px;"
            >
              <el-option 
                v-for="c in categories" 
                :key="c.id" 
                :label="c.categoryName" 
                :value="c.id" 
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="状态">
            <el-select 
              v-model="filterForm.state" 
              placeholder="全部状态" 
              clearable 
              style="width: 140px;"
            >
              <el-option label="已发布" value="已发布" />
              <el-option label="草稿" value="草稿" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="搜索">
            <el-input 
              v-model="filterForm.keyword" 
              placeholder="输入关键词搜索..."
              clearable 
              prefix-icon="Search"
              style="width: 260px;"
              @keyup.enter="fetchArticles"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="fetchArticles" class="search-btn">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="resetFilter">
              <el-icon><RefreshLeft /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 文章列表 - 卡片式布局 -->
      <div v-if="articleList.length > 0" class="article-grid">
        <div 
          v-for="(article, index) in articleList" 
          :key="article.id"
          class="article-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="$router.push(`/article/detail/${article.id}`)"
        >
          <!-- 文章封面图 -->
          <div class="card-cover" v-if="article.coverImg">
            <img :src="article.coverImg" :alt="article.title" />
            <div class="cover-overlay">
              <span class="view-icon">👁️</span>
            </div>
          </div>
          
          <!-- 无封面时的占位 -->
          <div class="card-cover-placeholder" v-else>
            <el-icon><Document /></el-icon>
          </div>
          
          <!-- 卡片内容 -->
          <div class="card-content">
            <!-- 分类标签 -->
            <div class="card-tags">
              <span class="tag tag-primary">{{ getCategoryName(article.categoryId) }}</span>
              <span 
                class="tag" 
                :class="article.state === '已发布' ? 'tag-success' : 'tag-warning'"
              >
                {{ article.state }}
              </span>
            </div>
            
            <!-- 标题 -->
            <h3 class="card-title">{{ article.title }}</h3>
            
            <!-- 元信息 -->
            <div class="card-meta">
              <span class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ formatDate(article.createTime) }}
              </span>
            </div>
            
            <!-- 操作按钮 -->
            <div class="card-actions" @click.stop>
              <el-button 
                type="primary" 
                size="small" 
                text 
                @click="$router.push(`/article/detail/${article.id}`)"
              >
                查看
              </el-button>
              <el-button 
                type="warning" 
                size="small" 
                text 
                @click="$router.push(`/article/edit/${article.id}`)"
              >
                编辑
              </el-button>
              <el-popconfirm
                title="确认删除该文章？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="handleDelete(article.id)"
              >
                <template #reference>
                  <el-button type="danger" size="small" text>删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-state-icon">📭</div>
        <div class="empty-state-text">暂无文章</div>
        <el-button type="primary" @click="$router.push('/article/edit')">
          发布第一篇文章
        </el-button>
      </div>

      <!-- 分页器 -->
      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[9, 18, 27]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchArticles"
          @current-change="fetchArticles"
        />
      </div>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Plus, Search, RefreshLeft, Document, Calendar } from '@element-plus/icons-vue';
import MainLayout from '../components/MainLayout.vue';
import { getArticleList, deleteArticle, searchArticle } from '../api/article';
import { getCategoryList } from '../api/category';
import type { Article, Category } from '../types';

const router = useRouter();
const categories = ref<Category[]>([]);
const articleList = ref<Article[]>([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(9);
const filterForm = reactive({
  categoryId: undefined as number | undefined,
  state: undefined as string | undefined,
  keyword: '',
});

const fetchCategories = async () => {
  const res = await getCategoryList();
  if (res.code === 0) {
    categories.value = res.data;
  }
};

const fetchArticles = async () => {
  let res;
  if (filterForm.keyword) {
    res = await searchArticle({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: filterForm.keyword,
    });
  } else {
    res = await getArticleList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      categoryId: filterForm.categoryId,
      state: filterForm.state,
    });
  }
  if (res.code === 0) {
    articleList.value = res.data.items;
    total.value = res.data.total;
  }
};

const resetFilter = () => {
  filterForm.categoryId = undefined;
  filterForm.state = undefined;
  filterForm.keyword = '';
  pageNum.value = 1;
  fetchArticles();
};

const getCategoryName = (id: number) => {
  const specialCategories: Record<string, string> = {
    '1001': '技术',
    '1002': '生活',
    '1003': '工作',
    '1004': '学习',
    '1005': '娱乐',
    '1006': '其他'
  };
  
  const categoryName = specialCategories[id.toString()];
  if (categoryName) return categoryName;
  
  const c = categories.value.find(c => c.id === id);
  return c ? c.categoryName : '未分类';
};

const formatDate = (dateString: string): string => {
  if (!dateString) return '';
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const handleDelete = async (id: number) => {
  const res = await deleteArticle(id);
  if (res.code === 0) {
    ElMessage.success('删除成功');
    fetchArticles();
  }
};

onMounted(() => {
  fetchCategories();
  fetchArticles();
});
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px 28px;
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.page-title {
  font-size: 28px;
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

/* 筛选区域 */
.filter-section {
  margin-bottom: 24px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 0;
}

.search-btn {
  background: var(--primary-gradient) !important;
  border: none !important;
}

/* 文章卡片网格 */
.article-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

/* 单个文章卡片 */
.article-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color-light);
  animation: fadeInUp 0.5s ease-out both;
}

.article-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

/* 封面图 */
.card-cover {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.article-card:hover .card-cover img {
  transform: scale(1.08);
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.article-card:hover .cover-overlay {
  opacity: 1;
}

.view-icon {
  font-size: 40px;
}

/* 无封面占位 */
.card-cover-placeholder {
  width: 100%;
  height: 200px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
  color: var(--primary-color);
  opacity: 0.4;
}

/* 卡片内容区 */
.card-content {
  padding: 20px;
}

.card-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.card-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-color);
  line-height: 1.5;
  margin: 0 0 14px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.3s ease;
}

.article-card:hover .card-title {
  color: var(--primary-color);
}

.card-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  color: var(--text-color-light);
  font-size: 13px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions {
  display: flex;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color-light);
}

/* 分页器 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px 0 40px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .article-grid {
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
  }
  
  .article-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-form :deep(.el-form-item) {
    width: 100%;
  }
  
  .filter-form :deep(.el-input),
  .filter-form :deep(.el-select) {
    width: 100% !important;
  }
}
</style>
