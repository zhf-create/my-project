<template>
  <div class="user-profile-container">
    <el-header>
      <div class="header-content">
        <h1>大事件</h1>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="user-avatar">
              <img :src="userInfo.userPic || defaultAvatar" />
              <span>{{ userInfo.nickname || userInfo.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px">
        <el-menu :default-active="$route.path" router>
          <el-menu-item index="/home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/article/edit">
            <el-icon><Edit /></el-icon>
            <span>发布文章</span>
          </el-menu-item>
          <el-menu-item index="/category">
            <el-icon><Collection /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="/category/add">
            <el-icon><Plus /></el-icon>
            <span>添加分类</span>
          </el-menu-item>
          <el-menu-item index="/user/profile">
            <el-icon><UserIcon /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
          <el-menu-item index="/ai/chat">
            <el-icon><ChatDotRound /></el-icon>
            <span>AI聊天</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main>
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h2>个人中心</h2>
            </div>
          </template>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="数据统计" name="stats">
              <div class="stats-container">
                <div style="margin-bottom: 20px;">
                  <el-button type="primary" @click="exportArticles">导出文章</el-button>
                  <el-button type="success" @click="exportComments">导出评论</el-button>
                  <el-button type="warning" @click="exportCollections">导出收藏</el-button>
                </div>
                <el-row :gutter="20">
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <div class="stat-content">
                        <div class="stat-icon" style="background-color: #409eff;">
                          <el-icon><Document /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-number">{{ userArticles.length }}</div>
                          <div class="stat-label">文章数量</div>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <div class="stat-content">
                        <div class="stat-icon" style="background-color: #67c23a;">
                          <el-icon><ChatDotRound /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-number">{{ userComments.length }}</div>
                          <div class="stat-label">评论数量</div>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <div class="stat-content">
                        <div class="stat-icon" style="background-color: #e6a23c;">
                          <el-icon><Star /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-number">{{ userCollections.length }}</div>
                          <div class="stat-label">收藏数量</div>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                  <el-col :span="6">
                    <el-card class="stat-card">
                      <div class="stat-content">
                        <div class="stat-icon" style="background-color: #f56c6c;">
                          <el-icon><Picture /></el-icon>
                        </div>
                        <div class="stat-info">
                          <div class="stat-number">{{ avatarList.length }}</div>
                          <div class="stat-label">头像数量</div>
                        </div>
                      </div>
                    </el-card>
                  </el-col>
                </el-row>
              </div>
            </el-tab-pane>
            <el-tab-pane label="个人信息" name="info">
              <el-form :model="userForm" :rules="infoRules" ref="infoFormRef" label-width="100px">
                <el-form-item label="用户名">
                  <el-input v-model="userForm.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="userForm.nickname" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="userForm.email" />
                </el-form-item>
                <el-form-item label="头像">
                  <div class="current-avatar">
                    <img v-if="userForm.userPic" :src="userForm.userPic" class="avatar" />
                    <img v-else :src="defaultAvatar" class="avatar" />
                    <el-button type="primary" size="small" @click="activeTab = 'avatars'">
                      管理头像
                    </el-button>
                  </div>
                </el-form-item>
                <el-form-item style="text-align: center;">
                  <el-button type="primary" @click="updateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="修改密码" name="password">
              <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px">
                <el-form-item label="原密码" prop="oldPwd">
                  <el-input v-model="pwdForm.oldPwd" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPwd">
                  <el-input v-model="pwdForm.newPwd" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="rePwd">
                  <el-input v-model="pwdForm.rePwd" type="password" show-password />
                </el-form-item>
                <el-form-item style="text-align: center;">
                  <el-button type="primary" @click="updatePwd">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            <el-tab-pane label="我的文章" name="articles">
              <div style="margin-bottom: 15px;">
                <el-button type="danger" size="small" :disabled="selectedArticleIds.length === 0" @click="batchDeleteArticles">
                  批量删除
                </el-button>
                <span style="margin-left: 10px; color: #909399;">
                  已选择 {{ selectedArticleIds.length }} 项
                </span>
              </div>
              <el-table :data="userArticles" stripe @selection-change="handleArticleSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="title" label="标题" width="400" />
                <el-table-column label="分类">
                  <template #default="scope">
                    {{ getCategoryName(scope.row.categoryId) }}
                  </template>
                </el-table-column>
                <el-table-column prop="state" label="状态" />
                <el-table-column prop="createTime" label="创建时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" align="center" header-align="center">
                  <template #default="scope">
                    <div class="action-buttons">
                      <el-button type="primary" size="small" @click="editArticle(scope.row.id)">编辑</el-button>
                      <el-button type="danger" size="small" @click="deleteUserArticle(scope.row.id)">删除</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
              <el-pagination
                v-model:current-page="articlePageNum"
                v-model:page-size="articlePageSize"
                :page-sizes="[10, 20, 50]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="articleTotal"
                @size-change="handleArticleSizeChange"
                @current-change="handleArticleCurrentChange"
                style="margin-top: 20px;"
              />
            </el-tab-pane>
            <el-tab-pane label="我的评论" name="comments">
              <div style="margin-bottom: 15px;">
                <el-button type="danger" size="small" :disabled="selectedCommentIds.length === 0" @click="batchDeleteComments">
                  批量删除
                </el-button>
                <span style="margin-left: 10px; color: #909399;">
                  已选择 {{ selectedCommentIds.length }} 项
                </span>
              </div>
              <el-table :data="userComments" stripe @selection-change="handleCommentSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="content" label="评论内容" width="300" />
                <el-table-column prop="articleTitle" label="文章标题" width="250" />
                <el-table-column label="分类" width="120">
                  <template #default="scope">
                    {{ getCategoryName(scope.row.categoryId) }}
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="评论时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100" align="center" header-align="center">
                  <template #default="scope">
                    <div class="action-buttons">
                      <el-button type="danger" size="small" @click="deleteUserComment(scope.row.id)">删除</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="我的收藏" name="collections">
              <div style="margin-bottom: 15px;">
                <el-button type="danger" size="small" :disabled="selectedCollectionIds.length === 0" @click="batchCancelCollections">
                  批量取消收藏
                </el-button>
                <span style="margin-left: 10px; color: #909399;">
                  已选择 {{ selectedCollectionIds.length }} 项
                </span>
              </div>
              <el-table :data="userCollections" stripe @selection-change="handleCollectionSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column prop="articleTitle" label="文章标题" width="400" />
                <el-table-column label="分类">
                  <template #default="scope">
                    {{ getCategoryName(scope.row.categoryId) }}
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="收藏时间" width="180">
                  <template #default="scope">
                    {{ formatDate(scope.row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150" align="center" header-align="center">
                  <template #default="scope">
                    <div class="action-buttons">
                      <el-button type="primary" size="small" @click="viewArticle(scope.row.articleId)">查看</el-button>
                      <el-button type="danger" size="small" @click="cancelCollection(scope.row.articleId)">取消收藏</el-button>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="头像管理" name="avatars">
              <div class="avatar-management">
                <div class="avatar-upload-section">
                  <h3>上传新头像</h3>
                  <el-upload
                    class="avatar-uploader"
                    action="http://localhost:8089/upload"
                    :show-file-list="false"
                    :on-success="handleNewAvatarSuccess"
                    :before-upload="beforeUpload"
                    :headers="{ Authorization: token }"
                  >
                    <el-button type="primary">
                      <el-icon><Plus /></el-icon> 上传头像
                    </el-button>
                  </el-upload>
                </div>
                <div class="avatar-list-section">
                  <h3>我的头像库</h3>
                  <div class="avatar-grid" v-if="avatarList.length > 0">
                    <div 
                      v-for="(avatar, index) in avatarList" 
                      :key="index"
                      class="avatar-item"
                    >
                      <img :src="avatar" :alt="`头像${index + 1}`" class="avatar-thumb" />
                      <div class="avatar-actions">
                        <el-button 
                          type="primary" 
                          size="small" 
                          @click="setAsDefault(avatar)"
                          :disabled="avatar === userForm.userPic"
                        >
                          {{ avatar === userForm.userPic ? '当前默认' : '设为默认' }}
                        </el-button>
                        <el-button 
                          type="danger" 
                          size="small" 
                          @click="deleteAvatar(avatar)"
                          :disabled="avatar === userForm.userPic"
                        >
                          删除
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <div v-else class="empty-avatars">
                    <el-empty description="暂无头像，上传一个吧！" />
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, House, Edit, Collection, User as UserIcon, Document, ChatDotRound, Star, Picture } from '@element-plus/icons-vue';
import { getUserInfo, updateUserInfo, updateAvatar, updatePassword } from '../api/user';
import { getArticleDetail, deleteArticle, getUserArticles } from '../api/article';
import { getCommentsByUserId, deleteComment as deleteCommentApi } from '../api/comment';
import { getCollections, removeCollection } from '../api/collection';
import { getCategoryList } from '../api/category';
import type { User, UpdatePasswordRequest, Article, Comment, Category } from '../types';

const router = useRouter();
const token = localStorage.getItem('token') || '';
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png';

const userInfo = ref<User>({} as User);
const userForm = reactive<Partial<User>>({});
const pwdForm = reactive<UpdatePasswordRequest>({
  oldPwd: '',
  newPwd: '',
  rePwd: '',
});
const activeTab = ref('info');
const infoFormRef = ref();
const pwdFormRef = ref();

// 我的文章
const userArticles = ref<Article[]>([]);
const articlePageNum = ref(1);
const articlePageSize = ref(10);
const articleTotal = ref(0);

// 我的评论
const userComments = ref<(Comment & { articleTitle: string })[]>([]);

// 我的收藏
const userCollections = ref<({ articleId: number; createTime: string } & { articleTitle: string; categoryName: string })[]>([]);

// 头像管理
const avatarList = ref<string[]>([]);

// 分类列表
const categories = ref<Category[]>([]);

// 批量操作相关
const selectedArticleIds = ref<number[]>([]);
const selectedCommentIds = ref<number[]>([]);
const selectedCollectionIds = ref<number[]>([]);

// 文章选择变化
const handleArticleSelectionChange = (selection: any[]) => {
  selectedArticleIds.value = selection.map((item: any) => item.id);
};

// 批量删除文章
const batchDeleteArticles = () => {
  ElMessageBox.confirm(`确认删除选中的 ${selectedArticleIds.value.length} 篇文章？`, '提示', {
    type: 'warning',
  }).then(async () => {
    try {
      // 逐个删除，添加延迟避免请求过于频繁
      for (let i = 0; i < selectedArticleIds.value.length; i++) {
        const id = selectedArticleIds.value[i];
        await deleteArticle(id);
        // 每删除一篇文章后添加100ms延迟
        if (i < selectedArticleIds.value.length - 1) {
          await new Promise(resolve => setTimeout(resolve, 100));
        }
      }
      ElMessage.success('批量删除成功');
      selectedArticleIds.value = [];
      fetchUserArticles();
    } catch (error: any) {
      console.error('批量删除失败:', error);
      // 处理后端抛出的异常
      if (error.response?.data?.message) {
        ElMessage.error('批量删除失败: ' + error.response.data.message);
      } else {
        ElMessage.error('批量删除失败');
      }
    }
  }).catch(() => {});
};

// 评论选择变化
const handleCommentSelectionChange = (selection: any[]) => {
  selectedCommentIds.value = selection.map((item: any) => item.id);
};

// 批量删除评论
const batchDeleteComments = () => {
  ElMessageBox.confirm(`确认删除选中的 ${selectedCommentIds.value.length} 条评论？`, '提示', {
    type: 'warning',
  }).then(async () => {
    try {
      // 逐个删除
      for (const id of selectedCommentIds.value) {
        await deleteCommentApi(id);
      }
      ElMessage.success('批量删除成功');
      selectedCommentIds.value = [];
      fetchUserComments();
    } catch (error) {
      ElMessage.error('批量删除失败');
    }
  }).catch(() => {});
};

// 收藏选择变化
const handleCollectionSelectionChange = (selection: any[]) => {
  selectedCollectionIds.value = selection.map((item: any) => item.articleId);
};

// 批量取消收藏
const batchCancelCollections = () => {
  ElMessageBox.confirm(`确认取消选中的 ${selectedCollectionIds.value.length} 个收藏？`, '提示', {
    type: 'warning',
  }).then(async () => {
    try {
      // 逐个取消收藏
      for (const articleId of selectedCollectionIds.value) {
        await removeCollection(articleId);
      }
      ElMessage.success('批量取消收藏成功');
      selectedCollectionIds.value = [];
      fetchUserCollections();
    } catch (error) {
      ElMessage.error('批量取消收藏失败');
    }
  }).catch(() => {});
};

// 导出CSV文件
const exportToCSV = (data: any[], filename: string, headers: string[]) => {
  if (data.length === 0) {
    ElMessage.warning('没有数据可导出');
    return;
  }
  
  // 创建CSV内容
  const csvContent = [
    headers.join(','),
    ...data.map(row => headers.map(header => {
      const value = row[header] || '';
      // 处理包含逗号或引号的字段
      if (typeof value === 'string' && (value.includes(',') || value.includes('"'))) {
        return `"${value.replace(/"/g, '""')}"`;
      }
      return value;
    }).join(','))
  ].join('\n');
  
  // 创建Blob并下载
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  const url = URL.createObjectURL(blob);
  link.setAttribute('href', url);
  link.setAttribute('download', filename);
  link.style.visibility = 'hidden';
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
  ElMessage.success('导出成功');
};

// 导出文章
const exportArticles = () => {
  const headers = ['标题', '分类', '状态', '创建时间'];
  const data = userArticles.value.map(article => ({
    '标题': article.title,
    '分类': getCategoryName(article.categoryId),
    '状态': article.state,
    '创建时间': formatDate(article.createTime)
  }));
  exportToCSV(data, `我的文章_${new Date().toISOString().slice(0, 10)}.csv`, headers);
};

// 导出评论
const exportComments = () => {
  const headers = ['评论内容', '文章标题', '分类', '评论时间'];
  const data = userComments.value.map(comment => ({
    '评论内容': comment.content,
    '文章标题': comment.articleTitle,
    '分类': getCategoryName(comment.categoryId),
    '评论时间': formatDate(comment.createTime)
  }));
  exportToCSV(data, `我的评论_${new Date().toISOString().slice(0, 10)}.csv`, headers);
};

// 导出收藏
const exportCollections = () => {
  const headers = ['文章标题', '分类', '收藏时间'];
  const data = userCollections.value.map(collection => ({
    '文章标题': collection.articleTitle,
    '分类': getCategoryName(collection.categoryId),
    '收藏时间': formatDate(collection.createTime)
  }));
  exportToCSV(data, `我的收藏_${new Date().toISOString().slice(0, 10)}.csv`, headers);
};

// 时间格式化函数
const formatDate = (dateString: string): string => {
  if (!dateString) return '';
  const date = new Date(dateString);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
};

// 获取分类名称
const getCategoryName = (id: number | null): string => {
  // 特殊分类ID映射
  const specialCategories: Record<string, string> = {
    '1001': '技术',
    '1002': '生活',
    '1003': '工作',
    '1004': '学习',
    '1005': '娱乐',
    '1006': '其他'
  };
  
  if (!id) {
    return '其他';
  }
  
  // 先检查特殊分类
  const categoryName = specialCategories[id.toString()];
  if (categoryName) {
    return categoryName;
  }
  
  // 再检查从后端获取的分类列表
  const category = categories.value.find(c => c.id === id);
  if (category) {
    return category.categoryName;
  }
  
  // 都没找到，返回分类ID
  return `分类${id}`;
};

const infoRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 10, message: '昵称长度1-10', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' },
  ],
};

const pwdRules = {
  oldPwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPwd: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 5, max: 16, message: '密码长度5-16', trigger: 'blur' },
  ],
  rePwd: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: string, callback: any) => {
        if (value !== pwdForm.newPwd) callback(new Error('两次密码不一致'));
        else callback();
      },
      trigger: 'blur',
    },
  ],
};

const fetchUserInfo = async () => {
  const res = await getUserInfo();
  if (res.code === 0) {
    userInfo.value = res.data;
    Object.assign(userForm, res.data);
  }
};

const handleAvatarSuccess = (response: any) => {
  if (response.code === 0) {
    userForm.userPic = response.data;
    ElMessage.success('头像上传成功');
  }
};

const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/');
  const isLt2M = file.size / 1024 / 1024 < 2;
  if (!isImage) ElMessage.error('只能上传图片');
  if (!isLt2M) ElMessage.error('图片不能超过2MB');
  return isImage && isLt2M;
};

const updateInfo = async () => {
  await infoFormRef.value.validate();
  const res = await updateUserInfo(userForm);
  if (res.code === 0) {
    ElMessage.success('修改成功');
    fetchUserInfo();
  }
};

const updatePwd = async () => {
  await pwdFormRef.value.validate();
  const res = await updatePassword(pwdForm);
  if (res.code === 0) {
    ElMessage.success('密码修改成功');
    pwdForm.oldPwd = '';
    pwdForm.newPwd = '';
    pwdForm.rePwd = '';
  }
};

// 我的文章相关方法
const fetchUserArticles = async () => {
  try {
    const res = await getUserArticles(articlePageNum.value, articlePageSize.value);
    if (res.code === 0) {
      userArticles.value = res.data.items;
      articleTotal.value = res.data.total;
    } else {
      ElMessage.error('获取文章列表失败: ' + res.message);
    }
  } catch (error) {
    ElMessage.error('获取文章列表失败');
  }
};

const editArticle = (id: number) => {
  router.push(`/article/edit/${id}`);
};

const deleteUserArticle = (id: number) => {
  ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await deleteArticle(id);
      if (res.code === 0) {
        ElMessage.success('删除成功');
        fetchUserArticles();
      } else {
        ElMessage.error('删除失败: ' + res.message);
      }
    } catch (error: any) {
      console.error('删除失败:', error);
      // 处理后端抛出的异常
      if (error.response?.data?.message) {
        ElMessage.error('删除失败: ' + error.response.data.message);
      } else {
        ElMessage.error('删除失败');
      }
    }
  }).catch(() => {});
};

const handleArticleSizeChange = (size: number) => {
  articlePageSize.value = size;
  fetchUserArticles();
};

const handleArticleCurrentChange = (current: number) => {
  articlePageNum.value = current;
  fetchUserArticles();
};

// 我的评论相关方法
const fetchUserComments = async () => {
  const res = await getCommentsByUserId();
  if (res.code === 0) {
    // 获取每个评论对应的文章信息
    const commentsWithArticleInfo = await Promise.all(
      res.data.map(async (comment: any) => {
        try {
          // 获取文章详情
          const articleRes = await getArticleDetail(comment.articleId);
          if (articleRes.code === 0) {
            const article = articleRes.data;
            return {
              ...comment,
              articleTitle: article.title || '文章标题',
              categoryId: article.categoryId || 1006,
              categoryName: getCategoryName(article.categoryId)
            };
          }
        } catch (error) {
          console.error('获取文章详情失败:', error);
        }
        // 失败时使用默认值
        return {
          ...comment,
          articleTitle: '文章标题',
          categoryId: 1006, // 默认为"其他"分类
          categoryName: '其他'
        };
      })
    );
    userComments.value = commentsWithArticleInfo;
  }
};

const deleteUserComment = (id: number) => {
  ElMessageBox.confirm('确认删除评论？', '提示', { type: 'warning' }).then(async () => {
    const res = await deleteCommentApi(id);
    if (res.code === 0) {
      ElMessage.success('删除成功');
      await fetchUserComments();
    }
  }).catch(() => {});
};

// 我的收藏相关方法
// 获取分类列表
const fetchCategories = async () => {
  const res = await getCategoryList();
  if (res.code === 0) {
    categories.value = res.data;
  }
};

const fetchUserCollections = async () => {
  const res = await getCollections();
  if (res.code === 0) {
    // 获取每个收藏对应的文章信息
    const collectionsWithArticleInfo = await Promise.all(
      res.data.map(async (collection: any) => {
        try {
          // 获取文章详情
          const articleRes = await getArticleDetail(collection.articleId);
          if (articleRes.code === 0) {
            const article = articleRes.data;
            return {
              ...collection,
              articleTitle: article.title || '文章标题',
              categoryId: article.categoryId || 1006,
              categoryName: getCategoryName(article.categoryId)
            };
          }
        } catch (error) {
          console.error('获取文章详情失败:', error);
        }
        // 失败时使用默认值
        return {
          ...collection,
          articleTitle: '文章标题',
          categoryId: 1006, // 默认为"其他"分类
          categoryName: '其他'
        };
      })
    );
    userCollections.value = collectionsWithArticleInfo;
  }
};

const viewArticle = (id: number) => {
  router.push(`/article/detail/${id}`);
};

const cancelCollection = (articleId: number) => {
  ElMessageBox.confirm('确认取消收藏？', '提示', { type: 'warning' }).then(async () => {
    const res = await removeCollection(articleId);
    if (res.code === 0) {
      ElMessage.success('取消收藏成功');
      await fetchUserCollections();
    }
  }).catch(() => {});
};

// 头像管理相关方法
const handleNewAvatarSuccess = (response: any) => {
  if (response.code === 0) {
    const newAvatar = response.data;
    avatarList.value.push(newAvatar);
    ElMessage.success('头像上传成功');
  }
};

const setAsDefault = async (avatar: string) => {
  userForm.userPic = avatar;
  const res = await updateUserInfo(userForm);
  if (res.code === 0) {
    ElMessage.success('设置默认头像成功');
    fetchUserInfo();
  }
};

const deleteAvatar = (avatar: string) => {
  ElMessageBox.confirm('确认删除这个头像？', '提示', { type: 'warning' }).then(() => {
    const index = avatarList.value.indexOf(avatar);
    if (index > -1) {
      avatarList.value.splice(index, 1);
      ElMessage.success('头像删除成功');
    }
  }).catch(() => {});
};

const handleCommand = (cmd: string) => {
  if (cmd === 'profile') router.push('/user/profile');
  else if (cmd === 'logout') {
    localStorage.removeItem('token');
    router.push('/login');
  }
};

onMounted(() => {
  fetchUserInfo();
  fetchCategories();
  fetchUserArticles();
  fetchUserComments();
  fetchUserCollections();
});
</script>

<style scoped>
.user-profile-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.stats-container {
  padding: 20px 0;
}

.stat-card {
  margin-bottom: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-icon .el-icon {
  font-size: 28px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  height: 100%;
}

.header-content h1 {
  color: white;
  font-size: 24px;
  font-weight: 600;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.user-avatar {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 25px;
  background: rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.user-avatar:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.user-avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  margin-right: 10px;
  border: 2px solid white;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.user-avatar span {
  color: white;
  font-weight: 500;
}

.el-container {
  flex: 1;
  overflow: hidden;
}

.el-aside {
  background-color: white;
  border-right: 1px solid #e4e7ed;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
}

.el-menu {
  border-right: none;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding-top: 30px;
  background-color: white;
}

.el-menu-item {
  margin: 0 15px !important;
  border-radius: 8px !important;
  margin-bottom: 12px !important;
  height: 50px !important;
  line-height: 50px !important;
  font-size: 15px !important;
  transition: all 0.3s ease !important;
}

.el-menu-item:hover {
  background-color: rgba(102, 126, 234, 0.1) !important;
  color: #667eea !important;
}

.el-menu-item.is-active {
  background-color: rgba(102, 126, 234, 0.2) !important;
  color: #667eea !important;
  font-weight: 600 !important;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.el-main {
  padding: 30px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

.el-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  background: white;
}

.el-card__header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 24px;
  color: white;
}

.el-card__header h2 {
  margin: 0;
  color: white;
  font-size: 20px;
  font-weight: 600;
}

.el-button {
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.el-table {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.el-table th {
  background-color: #f8f9fa !important;
  font-weight: 600 !important;
  color: #303133 !important;
  padding: 16px !important;
}

.el-table td {
  padding: 16px !important;
  border-bottom: 1px solid #f0f2f5 !important;
}

.el-table tr:hover {
  background-color: #f8f9fa !important;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.action-buttons .el-button {
  flex: 1;
  min-width: 70px;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 100px;
  height: 100px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.current-avatar {
  display: flex;
  align-items: center;
  gap: 15px;
}

.current-avatar .avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 3px solid #f0f2f5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.current-avatar .el-button {
  white-space: nowrap;
}

/* 头像管理样式 */
.avatar-management {
  padding: 20px 0;
}

.avatar-upload-section {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.avatar-upload-section h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.avatar-list-section h3 {
  margin-bottom: 15px;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.avatar-item {
  background-color: white;
  border-radius: 12px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  text-align: center;
}

.avatar-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.avatar-thumb {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 15px;
  border: 3px solid #f0f2f5;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.avatar-actions .el-button {
  width: 100%;
}

.empty-avatars {
  padding: 40px 20px;
  text-align: center;
  background-color: #f8f9fa;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.el-form-item {
  margin-bottom: 20px;
}

.el-input {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.el-input:focus-within {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.3);
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 20px;
  }
  
  .header-content h1 {
    font-size: 20px;
  }
  
  .el-main {
    padding: 20px;
  }
  
  .el-card {
    margin: 0;
    border-radius: 0;
  }
  
  .action-buttons {
    flex-direction: column;
    align-items: stretch;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
  
  .avatar-grid {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 15px;
    padding: 15px;
  }
  
  .avatar-thumb {
    width: 80px;
    height: 80px;
  }
}
</style>