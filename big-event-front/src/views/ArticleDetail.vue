<template>
  <MainLayout>
    <div class="article-detail-page fade-in">
      <!-- 文章内容卡片 -->
      <div class="detail-container" v-if="article">
        <el-card class="article-main-card">
          <!-- 文章头部 -->
          <div class="article-header">
            <div class="header-tags">
              <span class="tag tag-primary">{{ categoryName }}</span>
              <span 
                class="tag" 
                :class="article.state === '已发布' ? 'tag-success' : 'tag-warning'"
              >
                {{ article.state }}
              </span>
            </div>
            
            <h1 class="article-title">{{ article.title }}</h1>
            
            <div class="article-meta">
              <div class="meta-left">
                <span class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  {{ formatDate(article.createTime) }}
                </span>
                <span class="meta-item">
                  <el-icon><Folder /></el-icon>
                  {{ categoryName }}
                </span>
              </div>
              
              <div class="meta-right">
                <span class="meta-item views">
                  <el-icon><View /></el-icon>
                  阅读
                </span>
              </div>
            </div>
          </div>

          <!-- 封面图 -->
          <div class="article-cover" v-if="article.coverImg">
            <img :src="article.coverImg" :alt="article.title" />
          </div>

          <!-- 文章正文 -->
          <div class="article-content" v-html="article.content"></div>

          <!-- 操作按钮区 -->
          <div class="action-bar">
            <div class="action-left">
              <button 
                class="action-btn like-btn" 
                :class="{ active: isLiked }"
                @click="toggleLike"
              >
                <el-icon><Star /></el-icon>
                <span>{{ isLiked ? '已点赞' : '点赞' }}</span>
                <span class="count">({{ likeCount }})</span>
              </button>
              
              <button 
                class="action-btn collect-btn"
                :class="{ active: isCollected }"
                @click="toggleCollection"
              >
                <el-icon><Collection /></el-icon>
                <span>{{ isCollected ? '已收藏' : '收藏' }}</span>
              </button>
            </div>

            <div class="action-right">
              <el-button type="primary" @click="$router.push(`/article/edit/${article.id}`)">
                <el-icon><Edit /></el-icon>
                编辑文章
              </el-button>
              <el-popconfirm
                title="确认删除该文章？删除后无法恢复"
                confirm-button-text="确定删除"
                cancel-button-text="取消"
                @confirm="handleDelete(article.id)"
              >
                <template #reference>
                  <el-button type="danger">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </el-popconfirm>
              <el-button @click="$router.push('/home')">
                <el-icon><Back /></el-icon>
                返回列表
              </el-button>
            </div>
          </div>
        </el-card>

        <!-- 评论区 -->
        <el-card class="comment-section">
          <template #header>
            <div class="comment-header">
              <h3>💬 评论区</h3>
              <span class="comment-count">{{ comments.length }} 条评论</span>
            </div>
          </template>

          <!-- 评论输入框 -->
          <div class="comment-input-area">
            <el-avatar 
              :size="40" 
              :src="userInfo.userPic || defaultAvatar"
              class="commenter-avatar"
            />
            <div class="input-wrapper">
              <el-input
                v-model="commentContent"
                type="textarea"
                placeholder="写下你的评论..."
                :rows="3"
                maxlength="500"
                show-word-limit
              />
              <el-button 
                type="primary" 
                @click="submitComment"
                :disabled="!commentContent.trim()"
                class="submit-btn"
              >
                发布评论
              </el-button>
            </div>
          </div>

          <!-- 评论列表 -->
          <div class="comment-list" v-if="comments.length > 0">
            <TransitionGroup name="comment-list">
              <div 
                v-for="comment in comments" 
                :key="comment.id" 
                class="comment-item"
              >
                <el-avatar 
                  :size="36" 
                  :src="getCommentAvatar(comment)"
                  class="comment-avatar"
                />
                <div class="comment-body">
                  <div class="comment-info">
                    <span class="comment-username">{{ comment.username }}</span>
                    <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                  </div>
                  <p class="comment-text">{{ comment.content }}</p>
                  
                  <div class="comment-actions" v-if="comment.userId === userInfo.id">
                    <el-popconfirm
                      title="确认删除该评论？"
                      confirm-button-text="确定"
                      cancel-button-text="取消"
                      @confirm="deleteComment(comment.id)"
                    >
                      <template #reference>
                        <el-button type="danger" size="small" text>删除</el-button>
                      </template>
                    </el-popconfirm>
                  </div>
                </div>
              </div>
            </TransitionGroup>
          </div>

          <div v-else class="empty-comments">
            <el-empty description="暂无评论，快来发表第一条评论吧！" :image-size="100" />
          </div>
        </el-card>
      </div>

      <!-- 加载状态 -->
      <div v-else class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Star, Collection, Edit, Delete, Back, Calendar, Folder, View } from '@element-plus/icons-vue';
import MainLayout from '../components/MainLayout.vue';
import { getUserInfo } from '../api/user';
import { getArticleDetail, deleteArticle } from '../api/article';
import { getCategoryList } from '../api/category';
import { addComment, getCommentsByArticleId, deleteComment as deleteCommentApi } from '../api/comment';
import { addCollection, removeCollection, checkCollection } from '../api/collection';
import { addLike, removeLike, checkLike, getLikeCount } from '../api/like';
import type { Article, User, Category, Comment } from '../types';

const router = useRouter();
const route = useRoute();
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';

const userInfo = ref<User>({} as User);
const article = ref<Article | null>(null);
const categories = ref<Category[]>([]);
const comments = ref<Comment[]>([]);
const commentContent = ref('');
const isCollected = ref(false);
const isLiked = ref(false);
const likeCount = ref(0);

const categoryName = computed(() => {
  if (!article.value) return '';
  const c = categories.value.find(c => c.id === article.value!.categoryId);
  return c ? c.categoryName : '未分类';
});

const fetchUserInfo = async () => {
  const res = await getUserInfo();
  if (res.code === 0) userInfo.value = res.data;
};

const fetchCategories = async () => {
  const res = await getCategoryList();
  if (res.code === 0) categories.value = res.data;
};

const fetchArticle = async () => {
  const id = Number(route.params.id);
  const res = await getArticleDetail(id);
  if (res.code === 0) {
    article.value = res.data;
    await Promise.all([
      fetchComments(),
      checkCollectionStatus(),
      checkLikeStatus(),
      fetchLikeCount()
    ]);
  }
};

const checkLikeStatus = async () => {
  if (!article.value) return;
  const res = await checkLike(article.value.id);
  if (res.code === 0) isLiked.value = res.data;
};

const fetchLikeCount = async () => {
  if (!article.value) return;
  const res = await getLikeCount(article.value.id);
  if (res.code === 0) likeCount.value = res.data;
};

const toggleLike = async () => {
  if (!article.value) return;
  const id = article.value.id;
  let res;
  if (isLiked.value) {
    res = await removeLike(id);
  } else {
    res = await addLike(id);
  }
  if (res.code === 0) {
    ElMessage.success(isLiked.value ? '取消点赞成功' : '点赞成功');
    isLiked.value = !isLiked.value;
    await fetchLikeCount();
  }
};

const checkCollectionStatus = async () => {
  if (!article.value) return;
  const res = await checkCollection(article.value.id);
  if (res.code === 0) isCollected.value = res.data;
};

const toggleCollection = async () => {
  if (!article.value) return;
  const id = article.value.id;
  let res;
  if (isCollected.value) {
    res = await removeCollection(id);
  } else {
    res = await addCollection(id);
  }
  if (res.code === 0) {
    ElMessage.success(isCollected.value ? '取消收藏成功' : '收藏成功');
    isCollected.value = !isCollected.value;
  }
};

const fetchComments = async () => {
  if (!article.value) return;
  const res = await getCommentsByArticleId(article.value.id);
  if (res.code === 0) comments.value = res.data;
};

const submitComment = async () => {
  if (!article.value || !commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容');
    return;
  }
  const res = await addComment({
    content: commentContent.value.trim(),
    articleId: article.value.id
  });
  if (res.code === 0) {
    ElMessage.success('评论成功');
    commentContent.value = '';
    await fetchComments();
  }
};

const deleteComment = async (id: number) => {
  const res = await deleteCommentApi(id);
  if (res.code === 0) {
    ElMessage.success('删除成功');
    await fetchComments();
  }
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    '删除后无法恢复，确认要删除这篇文章吗？',
    '警告',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    const res = await deleteArticle(id);
    if (res.code === 0) {
      ElMessage.success('删除成功');
      router.push('/home');
    }
  }).catch(() => {});
};

const getCommentAvatar = (comment: Comment) => {
  return comment.userPic || defaultAvatar;
};

const formatDate = (dateString: string): string => {
  if (!dateString) return '';
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

onMounted(() => {
  fetchUserInfo();
  fetchCategories();
  fetchArticle();
});
</script>

<style scoped>
.article-detail-page {
  max-width: 900px;
  margin: 0 auto;
}

.detail-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 文章主卡片 */
.article-main-card {
  border-radius: var(--radius-lg) !important;
  overflow: hidden;
}

/* 文章头部 */
.article-header {
  padding-bottom: 24px;
  border-bottom: 2px solid var(--border-color-light);
  margin-bottom: 24px;
}

.header-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.article-title {
  font-size: 32px;
  font-weight: 700;
  line-height: 1.4;
  color: var(--text-color);
  margin: 0 0 20px 0;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.meta-left,
.meta-right {
  display: flex;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-color-light);
  font-size: 14px;
}

/* 封面图 */
.article-cover {
  width: 100%;
  max-height: 450px;
  overflow: hidden;
  border-radius: var(--radius-md);
  margin-bottom: 28px;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 文章内容 */
.article-content {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-color-secondary);
  margin-bottom: 32px;
}

.article-content :deep(p) {
  margin-bottom: 16px;
}

.article-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: var(--radius-md);
  margin: 20px 0;
}

.article-content :deep(h2),
.article-content :deep(h3) {
  margin-top: 28px;
  margin-bottom: 14px;
  color: var(--text-color);
}

/* 操作栏 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 2px solid var(--border-color-light);
  flex-wrap: wrap;
  gap: 16px;
}

.action-left,
.action-right {
  display: flex;
  gap: 10px;
  align-items: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 25px;
  background: var(--background-color-dark);
  border: 1px solid var(--border-color);
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: var(--text-color-secondary);
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.like-btn.active {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.1), rgba(255, 77, 79, 0.05));
  border-color: rgba(255, 77, 79, 0.3);
  color: #ff4d4f;
}

.collect-btn.active {
  background: linear-gradient(135deg, rgba(250, 173, 20, 0.1), rgba(250, 173, 20, 0.05));
  border-color: rgba(250, 173, 20, 0.3);
  color: #faad14;
}

.count {
  font-weight: 600;
}

/* 评论区 */
.comment-section {
  border-radius: var(--radius-lg) !important;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-header h3 {
  margin: 0;
  font-size: 18px;
}

.comment-count {
  color: var(--text-color-light);
  font-size: 14px;
}

.comment-input-area {
  display: flex;
  gap: 16px;
  margin-bottom: 28px;
  padding: 20px;
  background: var(--background-color-dark);
  border-radius: var(--radius-md);
}

.commenter-avatar {
  flex-shrink: 0;
}

.input-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.submit-btn {
  align-self: flex-end;
  background: var(--primary-gradient) !important;
  border: none !important;
}

/* 评论列表 */
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 14px;
  padding: 18px;
  background: var(--background-color-dark);
  border-radius: var(--radius-md);
  transition: all 0.3s ease;
}

.comment-item:hover {
  background: white;
  box-shadow: var(--shadow-sm);
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
}

.comment-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-username {
  font-weight: 600;
  color: var(--text-color);
  font-size: 14px;
}

.comment-time {
  color: var(--text-color-light);
  font-size: 13px;
}

.comment-text {
  color: var(--text-color-secondary);
  line-height: 1.6;
  margin: 0;
  font-size: 14px;
}

.comment-actions {
  margin-top: 10px;
}

.empty-comments {
  text-align: center;
  padding: 40px 0;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: 16px;
  color: var(--text-color-light);
}

/* 过渡动画 */
.comment-list-enter-active,
.comment-list-leave-active {
  transition: all 0.4s ease;
}

.comment-list-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.comment-list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

/* 响应式 */
@media (max-width: 768px) {
  .article-title {
    font-size: 24px;
  }
  
  .article-meta {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .action-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .action-left,
  .action-right {
    justify-content: center;
  }
  
  .comment-input-area {
    flex-direction: column;
  }
}
</style>
