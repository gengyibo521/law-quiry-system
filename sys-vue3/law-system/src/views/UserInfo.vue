<template>
  <div class="user-info-container">
    <!-- 顶部个人信息卡片 -->
    <div class="user-profile-section">
      <div class="profile-card" v-loading="loading">
        <div class="profile-header">
          <div class="avatar-section">
            <el-avatar
              :src="userInfo.avatar || ''"
              :icon="userInfo.avatar ? undefined : User"
              size="150"
              style="background: #409eff"
            />
            <div class="user-name">{{ userInfo.name }}</div>
            <div class="user-level">{{ isLawyerUser ? '执业律师' : '普通会员' }}</div>
          </div>
          <div class="profile-stats">
            <div class="stat-item">
              <div class="stat-value">{{ userInfo.totalConsultations }}</div>
              <div class="stat-label">咨询次数</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-value">{{ userInfo.successRate }}%</div>
              <div class="stat-label">解决率</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-value">{{ userInfo.followingLawyers }}</div>
              <div class="stat-label">关注律师</div>
            </div>
          </div>
        </div>

        <div class="profile-info">
          <div class="info-row">
            <el-icon class="info-icon"><Phone /></el-icon>
            <span class="info-label">手机号码：</span>
            <span class="info-content">{{ userInfo.phone }}</span>
          </div>
          <div class="info-row">
            <el-icon class="info-icon"><Message /></el-icon>
            <span class="info-label">邮箱：</span>
            <span class="info-content">{{ userInfo.email }}</span>
          </div>
          <div class="info-row">
            <el-icon class="info-icon"><Location /></el-icon>
            <span class="info-label">所在地区：</span>
            <span class="info-content">{{ userInfo.location }}</span>
          </div>
          <div class="info-row">
            <el-icon class="info-icon"><Calendar /></el-icon>
            <span class="info-label">注册时间：</span>
            <span class="info-content">{{ userInfo.registerDate }}</span>
          </div>
        </div>

        <div class="edit-action">
          <el-button type="primary" @click="showEditDialog">
            <el-icon><Edit /></el-icon>
            修改信息
          </el-button>
        </div>
      </div>
    </div>
    <!-- 底部内容区域 -->
    <div class="content-section">
      <el-tabs v-model="activeTab" class="content-tabs">
        <!-- 申请的律师列表 - 仅普通用户显示 -->
        <el-tab-pane v-if="!isLawyerUser" label="我的律师" name="lawyers">
          <div class="lawyer-list" v-loading="loadingLawyers">
            <div v-for="lawyer in lawyerList" :key="lawyer.id" class="lawyer-card">
              <div class="lawyer-left">
                <el-avatar :src="lawyer.avatarUrl" size="60" />
              </div>
              <div class="lawyer-middle">
                <div class="lawyer-name">{{ lawyer.lawyerName }}</div>
                <div class="lawyer-firm">{{ lawyer.lawFirm }}</div>
                <div class="lawyer-expertise">
                  <el-tag
                    v-for="tag in lawyer.expertise.slice(0, 2)"
                    :key="tag"
                    size="small"
                    type="info"
                    style="margin-right: 4px"
                    >{{ tag }}</el-tag
                  >
                </div>
              </div>
              <div class="lawyer-right">
                <div class="apply-date">申请时间：{{ lawyer.applyDate }}</div>
                <div class="apply-status">
                  <el-tag :type="getStatusType(lawyer.status)">{{ lawyer.statusText }}</el-tag>
                </div>
                <div class="contact-actions">
                  <el-button size="small" @click="viewLawyerDetail(lawyer)">
                    <el-icon><View /></el-icon>
                    详情
                  </el-button>
                  <el-button
                    size="small"
                    type="primary"
                    @click="contactLawyer(lawyer)"
                    :disabled="lawyer.status !== 'accepted'"
                  >
                    <el-icon><ChatDotRound /></el-icon>
                    联系
                  </el-button>
                </div>
              </div>
            </div>

            <!-- 空数据提示 -->
            <el-empty v-if="lawyerList.length === 0" description="还没有申请律师" :image-size="80">
              <el-button type="primary" @click="goToFindLawyer">去找律师</el-button>
            </el-empty>
          </div>
        </el-tab-pane>

        <!-- 问题历史记录 -->
        <el-tab-pane label="咨询记录" name="history">
          <!-- 查询选项 -->
          <div class="search-options">
            <el-form :inline="true" :model="searchForm" class="search-form">
              <el-form-item label="申请状态">
                <el-select
                  v-model="searchForm.applyStatus"
                  placeholder="请选择申请状态"
                  style="width: 120px"
                >
                  <el-option label="已接受" :value="1" />
                  <el-option label="已拒绝" :value="2" />
                  <!-- 律师身份不显示待接单状态 -->
                  <template v-if="!isLawyerUser">
                    <el-option label="待接单" :value="3" />
                  </template>
                  <el-option label="已取消" :value="4" />
                </el-select>
              </el-form-item>
              <el-form-item label="解决状态">
                <el-select
                  v-model="searchForm.isResolved"
                  placeholder="请选择解决状态"
                  style="width: 120px"
                >
                  <el-option label="未解决" :value="0" />
                  <el-option label="已解决" :value="1" />
                </el-select>
              </el-form-item>
              <el-form-item v-if="!isLawyerUser" label="是否公共查询">
                <el-select
                  v-model="searchForm.isPublicHelp"
                  placeholder="请选择"
                  style="width: 120px"
                >
                  <el-option label="是" :value="true" />
                  <el-option label="否" :value="false" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch">查询</el-button>
                <el-button @click="resetSearch">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="history-list" v-loading="loadingHistory">
            <div v-for="item in consultationHistory" :key="item.id" class="history-item">
              <div class="history-header">
                <div class="history-title">
                  <el-tag :type="getQuestionTypeTag(item.type)" size="small">{{
                    item.type
                  }}</el-tag>
                  <span class="title-text">{{ item.title }}</span>
                </div>
                <div class="history-date">{{ item.createDate }}</div>
              </div>

              <div class="history-content">
                <div class="question-desc">{{ item.description }}</div>

                <!-- 图片显示 -->
                <div v-if="item.images && item.images.length > 0" class="history-images">
                  <el-image
                    v-for="(img, index) in item.images.slice(0, 3)"
                    :key="img.id || index"
                    :src="img.imageUrl"
                    :preview-src-list="item.images.map((i) => i.imageUrl)"
                    class="history-image-item"
                    fit="cover"
                  />
                  <div v-if="item.images.length > 3" class="image-count">
                    +{{ item.images.length - 3 }}
                  </div>
                </div>

                <!-- 如果有律师回复 -->
                <div v-if="item.response" class="lawyer-response">
                  <div class="response-header">
                    <el-avatar
                      :src="item.lawyerAvatar || ''"
                      :icon="item.lawyerAvatar ? undefined : UserFilled"
                      size="30"
                      style="background: #67c23a; margin-right: 8px"
                    />
                    <span class="response-lawyer">{{ item.responseLawyer }}</span>
                    <el-tag size="small" effect="plain">{{ item.responseDate }}</el-tag>
                  </div>
                  <div class="response-content">
                    {{ item.response }}
                  </div>
                </div>
              </div>

              <div class="history-footer">
                <div class="history-status">
                  <el-tag v-if="item.applyStatus === 2 || item.applyStatus === 4" type="danger">
                    {{ item.applyStatus === 2 ? '已拒绝' : '已取消' }}
                  </el-tag>
                  <el-tag v-else :type="item.isResolved ? 'success' : 'warning'">
                    {{ item.isResolved ? '已解决' : '待解决' }}
                  </el-tag>
                </div>
                <div class="history-actions">
                  <!-- 已拒绝或已取消的情况，只显示查看详情按钮 -->
                  <template v-if="item.applyStatus === 2 || item.applyStatus === 4">
                    <el-button size="small" @click="viewDetail(item)">
                      <el-icon><Document /></el-icon>
                      查看详情
                    </el-button>
                  </template>
                  <!-- 律师身份显示查看详情、回复和联系用户按钮 -->
                  <template v-else-if="isLawyerUser">
                    <el-button size="small" @click="viewDetail(item)">
                      <el-icon><Document /></el-icon>
                      查看详情
                    </el-button>
                    <el-button size="small" type="primary" @click="showResponseDialog(item)">
                      <el-icon><Edit /></el-icon>
                      {{ item.response ? '修改回复' : '回复' }}
                    </el-button>
                    <el-button
                      v-if="item.lawyerId"
                      size="small"
                      type="success"
                      @click="contactUserFromHistory(item)"
                    >
                      <el-icon><ChatDotRound /></el-icon>
                      联系用户
                    </el-button>
                  </template>
                  <!-- 普通用户显示查看详情、继续咨询和标记已解决按钮 -->
                  <template v-else>
                    <el-button size="small" @click="viewDetail(item)">
                      <el-icon><Document /></el-icon>
                      查看详情
                    </el-button>
                    <el-button
                      v-if="!item.isResolved && item.lawyerId"
                      size="small"
                      type="primary"
                      @click="continueConsult(item)"
                    >
                      <el-icon><Refresh /></el-icon>
                      继续咨询
                    </el-button>
                    <el-button
                      v-if="!item.isResolved"
                      size="small"
                      type="success"
                      @click="markAsResolved(item)"
                    >
                      <el-icon><CircleCheck /></el-icon>
                      标记已解决
                    </el-button>
                  </template>
                </div>
              </div>
            </div>

            <!-- 空数据提示 -->
            <el-empty
              v-if="consultationHistory.length === 0"
              description="还没有咨询记录"
              :image-size="80"
            >
              <el-button type="primary" @click="goToConsult">去咨询</el-button>
            </el-empty>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <!-- 修改信息弹窗 -->
    <el-dialog v-model="editDialogVisible" title="修改个人信息" width="600px" append-to-body>
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editFormRules"
        label-width="100px"
        label-position="left"
      >
        <el-form-item label="用户名" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="editForm.password"
            type="password"
            placeholder="留空则不修改密码"
            show-password
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" maxlength="11" />
          <div class="form-tip">
            <el-icon><WarningFilled /></el-icon>
            修改手机号后，登录账号将同步更新为新手机号
          </div>
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>

        <el-form-item label="头像" prop="avatar">
          <div class="avatar-upload-section">
            <el-upload
              class="avatar-uploader"
              :action="''"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarChange"
            >
              <div class="avatar-preview">
                <el-avatar
                  v-if="editForm.avatar"
                  :src="editForm.avatar"
                  size="120"
                  style="background: #409eff"
                />
                <div v-else class="avatar-placeholder">
                  <el-icon class="avatar-icon"><User /></el-icon>
                  <span>点击上传</span>
                </div>
              </div>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="所在地区" prop="location">
          <el-input v-model="editForm.location" placeholder="请输入所在地区" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleUpdate" :loading="updateLoading">
            确定修改
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 律师详情弹窗 -->
    <el-dialog v-model="lawyerDialogVisible" title="律师详情" width="700px" append-to-body>
      <div v-if="currentLawyer" class="lawyer-detail-dialog">
        <div class="dialog-header">
          <el-avatar
            :src="currentLawyer.avatarUrl || ''"
            :icon="currentLawyer.avatarUrl ? undefined : User"
            size="80"
            style="background: #409eff"
          />
          <div class="header-info">
            <h3>{{ currentLawyer.lawyerName }}</h3>
            <div class="firm">{{ currentLawyer.lawFirm }}</div>
            <div class="rating">
              <el-rate v-model="currentLawyer.rating" disabled />
              <span style="margin-left: 8px; color: #999">{{ currentLawyer.rating }}分</span>
            </div>
          </div>
        </div>
        <div class="dialog-content">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="执业地区">{{ currentLawyer.area }}</el-descriptions-item>
            <el-descriptions-item label="执业年限"
              >{{ currentLawyer.practiceYear }}年</el-descriptions-item
            >
            <el-descriptions-item label="擅长领域">
              <el-tag
                v-for="tag in currentLawyer.expertise"
                :key="tag"
                size="small"
                style="margin-right: 4px; margin-bottom: 4px"
                >{{ tag }}</el-tag
              >
            </el-descriptions-item>
            <el-descriptions-item label="个人简介">
              <div style="line-height: 1.6">{{ currentLawyer.introduction }}</div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </el-dialog>
    <!-- 咨询详情弹窗（根据身份显示不同内容） -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="isLawyerUser ? '咨询用户详情' : '咨询律师详情'"
      width="750px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div v-loading="detailLoading" class="detail-dialog-content">
        <template v-if="currentDetail && !detailLoading">
          <!-- 咨询基本信息（两者都显示） -->
          <div class="consult-basic-info">
            <div class="section-title">
              <el-icon><Document /></el-icon>
              <span>咨询基本信息</span>
            </div>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="咨询类型">
                <el-tag size="small">{{ currentDetail.consultData.consultType }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="咨询标题">
                {{ currentDetail.consultData.title }}
              </el-descriptions-item>
              <el-descriptions-item label="申请时间" :span="2">
                {{ formatDateTime(currentDetail.consultData.applyTime) }}
              </el-descriptions-item>
              <el-descriptions-item label="问题描述" :span="2">
                <div class="description-content">{{ currentDetail.consultData.description }}</div>
              </el-descriptions-item>
              <!-- 图片显示 -->
              <el-descriptions-item
                v-if="
                  currentDetail.consultData.images && currentDetail.consultData.images.length > 0
                "
                label="相关图片"
                :span="2"
              >
                <div class="consult-images">
                  <el-image
                    v-for="(img, index) in currentDetail.consultData.images"
                    :key="img.id || index"
                    :src="img.imageUrl"
                    :preview-src-list="currentDetail.consultData.images.map((i) => i.imageUrl)"
                    class="consult-image-item"
                    fit="cover"
                  />
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="当前状态">
                <el-tag :type="getStatusTypeTag(currentDetail.consultData.applyStatus)">
                  {{ currentDetail.consultData.applyStatusText }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="解决状态">
                <el-tag :type="currentDetail.consultData.isResolved === 1 ? 'success' : 'warning'">
                  {{ currentDetail.consultData.isResolved === 1 ? '已解决' : '未解决' }}
                </el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 律师信息显示（普通用户查看） -->
          <div
            v-if="currentDetail.type === 'lawyer' && currentDetail.lawyerData"
            class="lawyer-info-section"
          >
            <div class="section-title">
              <el-icon><User /></el-icon>
              <span>律师信息</span>
            </div>
            <div class="lawyer-info-card">
              <div class="info-header">
                <el-avatar
                  :src="currentDetail.lawyerData.avatarUrl || ''"
                  :icon="currentDetail.lawyerData.avatarUrl ? undefined : User"
                  size="60"
                  style="background: #409eff"
                />
                <div class="info-content">
                  <div class="name">{{ currentDetail.lawyerData.lawyerName }}</div>
                  <div class="firm">{{ currentDetail.lawyerData.lawFirm }}</div>
                </div>
              </div>
              <div class="info-details">
                <div class="detail-row">
                  <span class="label">执业地区：</span>
                  <span class="value">{{ currentDetail.lawyerData.area }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">执业年限：</span>
                  <span class="value">{{ currentDetail.lawyerData.practiceYear }} 年</span>
                </div>
                <div class="detail-row">
                  <span class="label">评分：</span>
                  <span class="value">{{ currentDetail.lawyerData.rating }} 分</span>
                </div>
                <div class="detail-row">
                  <span class="label">擅长领域：</span>
                  <div class="expertise-tags">
                    <el-tag
                      v-for="tag in (currentDetail.lawyerData.expertise || '').split(',')"
                      :key="tag"
                      size="small"
                      style="margin-right: 4px; margin-bottom: 4px"
                      >{{ tag }}</el-tag
                    >
                  </div>
                </div>
                <div class="detail-row">
                  <span class="label">个人简介：</span>
                </div>
                <div class="introduction">{{ currentDetail.lawyerData.introduction }}</div>
              </div>
              <div class="lawyer-actions">
                <el-button
                  v-if="
                    currentDetail.consultData.applyStatus !== 2 &&
                    currentDetail.consultData.applyStatus !== 4 &&
                    currentDetail.consultData.isPublicHelp === 1
                  "
                  type="danger"
                  size="small"
                  @click="rejectLawyer(currentDetail.consultData)"
                >
                  <el-icon><CircleClose /></el-icon>
                  拒绝此律师
                </el-button>
              </div>
            </div>
          </div>

          <!-- 用户信息显示（律师查看） -->
          <div
            v-if="currentDetail.type === 'user' && currentDetail.userData"
            class="user-info-section"
          >
            <div class="section-title">
              <el-icon><UserFilled /></el-icon>
              <span>咨询用户信息</span>
            </div>
            <div class="user-info-card">
              <div class="info-header">
                <el-avatar
                  :src="currentDetail.userData.avatar || ''"
                  :icon="currentDetail.userData.avatar ? undefined : User"
                  size="60"
                  style="background: #409eff"
                />
                <div class="info-content">
                  <div class="name">{{ currentDetail.userData.name }}</div>
                  <div class="account">账号：{{ currentDetail.userData.account }}</div>
                </div>
              </div>
              <div class="info-details">
                <div class="detail-row">
                  <span class="label">手机号码：</span>
                  <span class="value">{{ currentDetail.userData.phone || '-' }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">邮箱：</span>
                  <span class="value">{{ currentDetail.userData.email || '-' }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">所在地区：</span>
                  <span class="value">{{ currentDetail.userData.location || '-' }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">注册时间：</span>
                  <span class="value">{{
                    formatDateTime(currentDetail.userData.registerDate)
                  }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 律师回复信息（如果有） -->
          <div v-if="currentDetail.consultData.responseContent" class="response-section">
            <div class="section-title">
              <el-icon><ChatDotSquare /></el-icon>
              <span>律师回复</span>
            </div>
            <div class="response-content">
              {{ currentDetail.consultData.responseContent }}
            </div>
            <div class="response-time" v-if="currentDetail.consultData.responseTime">
              回复时间：{{ formatDateTime(currentDetail.consultData.responseTime) }}
            </div>
          </div>
        </template>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <!-- 律师身份显示回复和联系用户按钮 -->
          <el-button
            v-if="
              isLawyerUser &&
              currentDetail &&
              currentDetail.type === 'user' &&
              currentDetail.userData
            "
            type="success"
            @click="contactUserFromDetail"
          >
            <el-icon><ChatDotRound /></el-icon>
            联系用户
          </el-button>
          <el-button
            v-if="
              isLawyerUser &&
              currentDetail &&
              currentDetail.type === 'user' &&
              currentDetail.consultData.applyStatus !== 2 &&
              currentDetail.consultData.applyStatus !== 4
            "
            type="primary"
            @click="handleResponseFromDetail"
            :loading="responseLoading"
          >
            <el-icon><Edit /></el-icon>
            {{ currentDetail?.consultData?.responseContent ? '修改回复' : '回复' }}
          </el-button>
          <!-- 普通用户显示联系律师按钮 -->
          <el-button
            v-if="
              !isLawyerUser &&
              currentDetail &&
              currentDetail.type === 'lawyer' &&
              currentDetail.lawyerData
            "
            type="primary"
            @click="contactLawyerFromDetail"
          >
            <el-icon><ChatDotRound /></el-icon>
            联系律师
          </el-button>
          <!-- 普通用户显示删除按钮 -->
          <el-button
            v-if="
              !isLawyerUser &&
              currentDetail &&
              currentDetail.consultData &&
              currentDetail.consultData.isPublicHelp === 1 &&
              currentDetail.consultData.isResolved === 0 &&
              currentDetail.consultData.applyStatus === 3 &&
              currentDetail.consultData.applyStatus !== 4
            "
            type="danger"
            @click="handleDeleteConsultApply(currentDetail.consultData.id)"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
          <!-- 普通用户显示取消咨询按钮 -->
          <el-button
            v-if="
              !isLawyerUser &&
              currentDetail &&
              currentDetail.consultData &&
              currentDetail.consultData.applyStatus === 1 &&
              currentDetail.consultData.isResolved === 0 &&
              currentDetail.consultData.isPublicHelp === 0
            "
            type="danger"
            @click="handleCancelConsult(currentDetail.consultData.id)"
          >
            <el-icon><CircleClose /></el-icon>
            取消咨询
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 律师回复弹窗 -->
    <el-dialog
      v-model="responseDialogVisible"
      title="律师回复"
      width="700px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form
        ref="responseFormRef"
        :model="responseForm"
        :rules="responseRules"
        label-width="80px"
      >
        <el-form-item label="回复内容" prop="responseContent">
          <el-input
            v-model="responseForm.responseContent"
            type="textarea"
            :rows="8"
            placeholder="请输入回复内容..."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="responseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitResponse" :loading="responseLoading">
            提交回复
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  getUserInfo,
  updateUserInfo,
  getConsultAppliesByUserId,
  getConsultApplyDetail,
  getConsultAppliesByLawyerId,
  respondConsultApply,
  updateConsultResolvedStatus,
  cancelConsultApply,
  deleteConsultApply,
  cancelConsultById,
  searchConsultByDto,
} from '@/api/user/user'
import { getLawyerDetail } from '@/api/lawyer'
import { uploadAvatar } from '@/api/upload'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()

// Tab 切换 - 根据用户身份设置默认值
const activeTab = ref('lawyers')
const lawyerDialogVisible = ref(false)
const currentLawyer = ref(null)
const userId = computed(() => userStore.userInfo.id)
const isLawyerUser = computed(() => userStore.isLawyer === 1)
const lawyerId = computed(() => userStore.lawyerId)

const loading = ref(false)
const loadingLawyers = ref(false)
const loadingHistory = ref(false)
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const updateLoading = ref(false)
const uploadLoading = ref(false)

// 律师回复相关
const responseDialogVisible = ref(false)
const responseFormRef = ref(null)
const responseLoading = ref(false)
const responseForm = reactive({
  consultId: null,
  responseContent: '',
})

// 律师回复验证规则
const responseRules = {
  responseContent: [
    { required: true, message: '请输入回复内容', trigger: 'blur' },
    { min: 10, max: 2000, message: '回复内容长度应在 10-2000 个字符之间', trigger: 'blur' },
  ],
}

// 详情弹窗相关
const detailDialogVisible = ref(false)
const currentDetail = ref(null)
const detailLoading = ref(false)

/**
 * 从详情页打开回复弹窗
 */
const handleResponseFromDetail = () => {
  if (currentDetail.value && currentDetail.value.consultData) {
    responseForm.consultId = currentDetail.value.consultData.id
    responseForm.responseContent = currentDetail.value.consultData.responseContent || ''
    detailDialogVisible.value = false
    responseDialogVisible.value = true
  }
}

// 编辑表单数据
const editForm = ref({
  id: null,
  name: '',
  password: '',
  avatar: '',
  phone: '',
  email: '',
  location: '',
})

// 表单验证规则
const editFormRules = ref({
  name: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  email: [{ pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: '邮箱格式不正确', trigger: 'blur' }],
})

// 用户信息
const userInfo = ref({
  id: null,
  name: '',
  phone: '',
  email: '',
  location: '',
  registerDate: '',
  totalConsultations: 0,
  successRate: 0,
  followingLawyers: 0,
  avatar: '',
})

// 律师列表
const lawyerList = ref([])

// 咨询历史记录
const consultationHistory = ref([])

// 查询表单
const searchForm = ref({
  applyStatus: null,
  isResolved: null,
  isPublicHelp: null,
})

// 处理查询
const handleSearch = async () => {
  loadingHistory.value = true
  try {
    const params = { ...searchForm.value }

    // 根据用户身份添加不同的参数
    if (isLawyerUser.value) {
      params.lawyerId = lawyerId.value
    } else {
      params.userId = userId.value
    }

    // 移除值为null的参数
    Object.keys(params).forEach((key) => {
      if (params[key] === null || params[key] === undefined) {
        delete params[key]
      }
    })

    const res = await searchConsultByDto(params)

    if (res.code === 200 && res.data && res.data.length > 0) {
      const lawyerIds = [
        ...new Set(res.data.map((item) => item.lawyerId).filter((id) => id != null)),
      ]

      const lawyerInfoMap = new Map()
      const lawyerPromises = lawyerIds.map(async (id) => {
        const info = await fetchLawyerInfoById(id)
        if (info) {
          lawyerInfoMap.set(id, info)
        }
      })
      await Promise.all(lawyerPromises)

      consultationHistory.value = await Promise.all(
        res.data.map(async (item) => {
          let lawyerInfo = null
          if (item.lawyerId) {
            lawyerInfo = lawyerInfoMap.get(item.lawyerId)
            if (!lawyerInfo) {
              lawyerInfo = await fetchLawyerInfoById(item.lawyerId)
              if (lawyerInfo) {
                lawyerInfoMap.set(item.lawyerId, lawyerInfo)
              }
            }
          }

          return {
            id: item.id,
            type: item.consultType || '其他',
            title: item.title || '无标题',
            description: item.description || '',
            createDate: formatDateTime(item.applyTime),
            response: item.responseContent || null,
            responseLawyer: lawyerInfo ? lawyerInfo.lawyerName : '律师',
            lawyerAvatar: lawyerInfo ? lawyerInfo.avatarUrl : '',
            responseDate: item.responseTime ? formatDateTime(item.responseTime) : null,
            isResolved: item.isResolved === 1,
            applyStatus: item.applyStatus,
            applyStatusText: item.applyStatusText,
            lawyerId: item.lawyerId,
            userId: item.userId,
            isPublicHelp: item.isPublicHelp === 1,
            images: item.images || [],
          }
        }),
      )
    } else {
      consultationHistory.value = []
    }
  } catch (error) {
    console.error('查询咨询记录失败:', error)
    ElMessage.error('查询失败，请重试')
    consultationHistory.value = []
  } finally {
    loadingHistory.value = false
  }
}

// 重置查询
const resetSearch = () => {
  searchForm.value = {
    applyStatus: null,
    isResolved: null,
    isPublicHelp: null,
  }
  fetchLawyerListAndHistory()
}

/**
 * 获取用户信息
 */
const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserInfo(userId.value)
    if (res.code === 200 && res.data) {
      userInfo.value = {
        id: res.data.id || null,
        name: res.data.name || '',
        phone: res.data.phone || '',
        email: res.data.email || '',
        location: res.data.location || '',
        registerDate: res.data.registerDate ? res.data.registerDate.split('T')[0] : '',
        totalConsultations: res.data.totalConsultations || 0,
        successRate: res.data.successRate || 0,
        followingLawyers: res.data.followingLawyers || 0,
        avatar: res.data.avatar || '',
      }
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  } finally {
    loading.value = false
  }
}

/**
 * 根据律师 ID 获取律师详情
 */
const fetchLawyerInfoById = async (lawyerIdParam) => {
  try {
    const res = await getLawyerDetail(lawyerIdParam)
    if (res.code === 200 && res.data) {
      return {
        id: res.data.id || lawyerIdParam,
        lawyerName: res.data.lawyerName || '未知律师',
        avatarUrl: res.data.avatarUrl || '',
        lawFirm: res.data.lawFirm || '',
        expertise: Array.isArray(res.data.expertise)
          ? res.data.expertise
          : (res.data.expertise || '')
              .split(',')
              .map((s) => s.trim())
              .filter((s) => s),
        area: res.data.area || '',
        practiceYear: res.data.practiceYear || 0,
        rating: res.data.rating || 0,
        introduction: res.data.introduction || '',
        userId: res.data.userId || null,
      }
    }
    return null
  } catch (error) {
    console.error(`获取律师${lawyerIdParam}详情失败:`, error)
    return null
  }
}

/**
 * 合并申请数据和律师信息
 */
const mergeApplyWithLawyerInfo = (applyData, lawyerInfo) => {
  if (!lawyerInfo) {
    return {
      id: applyData.lawyerId,
      lawyerName: '未知律师',
      avatarUrl: '',
      lawFirm: '',
      expertise: [],
      area: '',
      practiceYear: 0,
      rating: 0,
      introduction: '',
      applyDate: formatDateTime(applyData.applyTime),
      status:
        applyData.applyStatus === 1
          ? 'accepted'
          : applyData.applyStatus === 2
            ? 'rejected'
            : 'pending',
      statusText: applyData.applyStatusText || '待处理',
    }
  }

  return {
    ...lawyerInfo,
    applyDate: formatDateTime(applyData.applyTime),
    status:
      applyData.applyStatus === 1
        ? 'accepted'
        : applyData.applyStatus === 2
          ? 'rejected'
          : 'pending',
    statusText: applyData.applyStatusText || '待处理',
  }
}

/**
 * 获取律师申请列表和咨询历史
 */
const fetchLawyerListAndHistory = async () => {
  loadingHistory.value = true

  if (!isLawyerUser.value) {
    loadingLawyers.value = true
  }

  try {
    let appliesRes

    if (isLawyerUser.value) {
      appliesRes = await getConsultAppliesByLawyerId(lawyerId.value)
    } else {
      appliesRes = await getConsultAppliesByUserId(userId.value)
    }

    if (appliesRes.code === 200 && appliesRes.data && appliesRes.data.length > 0) {
      const lawyerIds = [
        ...new Set(appliesRes.data.map((item) => item.lawyerId).filter((id) => id != null)),
      ]

      const lawyerInfoMap = new Map()
      const lawyerPromises = lawyerIds.map(async (id) => {
        const info = await fetchLawyerInfoById(id)
        if (info) {
          lawyerInfoMap.set(id, info)
        }
      })
      await Promise.all(lawyerPromises)

      if (!isLawyerUser.value) {
        const lawyerMap = new Map()
        appliesRes.data.forEach((apply) => {
          if (apply.lawyerId && !lawyerMap.has(apply.lawyerId)) {
            const lawyerInfo = lawyerInfoMap.get(apply.lawyerId)
            const mergedLawyer = mergeApplyWithLawyerInfo(apply, lawyerInfo)
            // 如果是同一律师，比较申请时间，保留最新的申请时间
            if (lawyerMap.has(apply.lawyerId)) {
              const existingLawyer = lawyerMap.get(apply.lawyerId)
              const newApplyTime = new Date(apply.applyTime).getTime()
              const existingApplyTime = new Date(existingLawyer.applyTime).getTime()
              if (newApplyTime > existingApplyTime) {
                mergedLawyer.applyDate = formatDateTime(apply.applyTime)
                lawyerMap.set(apply.lawyerId, mergedLawyer)
              }
            } else {
              mergedLawyer.applyDate = formatDateTime(apply.applyTime)
              lawyerMap.set(apply.lawyerId, mergedLawyer)
            }
          }
        })
        lawyerList.value = Array.from(lawyerMap.values())
      }

      consultationHistory.value = await Promise.all(
        appliesRes.data.map(async (item) => {
          let lawyerInfo = null
          if (item.lawyerId) {
            lawyerInfo = lawyerInfoMap.get(item.lawyerId)
            if (!lawyerInfo) {
              lawyerInfo = await fetchLawyerInfoById(item.lawyerId)
              if (lawyerInfo) {
                lawyerInfoMap.set(item.lawyerId, lawyerInfo)
              }
            }
          }

          return {
            id: item.id,
            type: item.consultType || '其他',
            title: item.title || '无标题',
            description: item.description || '',
            createDate: formatDateTime(item.applyTime),
            response: item.responseContent || null,
            responseLawyer: lawyerInfo ? lawyerInfo.lawyerName : '律师',
            lawyerAvatar: lawyerInfo ? lawyerInfo.avatarUrl : '',
            responseDate: item.responseTime ? formatDateTime(item.responseTime) : null,
            isResolved: item.isResolved === 1,
            applyStatus: item.applyStatus,
            applyStatusText: item.applyStatusText,
            lawyerId: item.lawyerId,
            userId: item.userId,
            isPublicHelp: item.isPublicHelp === 1,
            images: item.images || [],
          }
        }),
      )
    } else {
      lawyerList.value = []
      consultationHistory.value = []
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('加载数据失败')
    lawyerList.value = []
    consultationHistory.value = []
  } finally {
    loadingLawyers.value = false
    loadingHistory.value = false
  }
}

/**
 * 格式化日期时间
 */
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return ''
  const date = new Date(dateTimeStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/**
 * 显示编辑对话框
 */
const showEditDialog = () => {
  editForm.value = {
    id: userInfo.value.id,
    name: userInfo.value.name,
    password: '',
    avatar: userInfo.value.avatar,
    phone: userInfo.value.phone,
    email: userInfo.value.email,
    location: userInfo.value.location,
  }
  editDialogVisible.value = true
}

/**
 * 处理头像上传
 */
const handleAvatarChange = async (file) => {
  try {
    uploadLoading.value = true

    // 验证文件类型和大小
    const isJPG = file.raw.type === 'image/jpeg' || file.raw.type === 'image/png'
    const isLt2M = file.raw.size / 1024 / 1024 < 2

    if (!isJPG) {
      ElMessage.error('只能上传JPG/PNG图片!')
      return
    }
    if (!isLt2M) {
      ElMessage.error('图片大小不能超过2MB!')
      return
    }

    // 调用上传API
    const res = await uploadAvatar(file.raw)
    if (res.code === 200) {
      // 上传成功，设置头像URL
      editForm.value.avatar = res.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error('头像上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('网络异常，上传失败')
  } finally {
    uploadLoading.value = false
  }
}

/**
 * 处理更新用户信息
 */
const handleUpdate = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      updateLoading.value = true

      const submitData = { ...editForm.value }
      if (!submitData.password) {
        delete submitData.password
      }

      const res = await updateUserInfo(submitData)

      if (res.code === 200) {
        ElMessage.success('修改成功')
        editDialogVisible.value = false
        await fetchUserInfo()
      } else {
        ElMessage.error(res.msg || '修改失败')
      }
    } catch (error) {
      console.error('更新用户信息失败:', error)
      ElMessage.error('修改失败，请重试')
    } finally {
      updateLoading.value = false
    }
  })
}

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = {
    accepted: 'success',
    pending: 'warning',
    rejected: 'danger',
  }
  return types[status] || 'info'
}

const getStatusTypeTag = (status) => {
  if (status === 1) return 'success'
  if (status === 2 || status === 4) return 'danger'
  return 'warning'
}

/**
 * 从详情页联系律师
 */
const contactLawyerFromDetail = () => {
  if (currentDetail.value && currentDetail.value.lawyerData) {
    const userId = currentDetail.value.lawyerData.userId
    router.push({
      path: '/connectLawyer',
      query: { user_id: userId },
    })
    detailDialogVisible.value = false
  }
}
/**
 * 从详情页联系用户（律师专用）
 */
const contactUserFromDetail = () => {
  if (currentDetail.value && currentDetail.value.userData) {
    router.push({
      path: '/connectLawyer',
      query: {
        user_id: currentDetail.value.userData.id, // 律师自己的 ID
      },
    })
    detailDialogVisible.value = false
  }
}
/**
 * 从历史记录联系用户（律师专用）
 */
const contactUserFromHistory = (item) => {
  if (!item.lawyerId) {
    ElMessage.warning('该咨询记录没有关联律师')
    return
  }

  if (item.applyStatus === 2) {
    ElMessage.warning('该咨询已被拒绝，无法联系用户')
    return
  }

  // 获取咨询详情以获取用户 ID
  getConsultApplyDetail(item.id)
    .then((res) => {
      if (res.code === 200 && res.data && res.data.userId) {
        router.push({
          path: '/connectLawyer',
          query: {
            user_id: res.data.userId,
            // target_user_id: res.data.userId, // 目标用户 ID
          },
        })
      } else {
        ElMessage.error('无法获取用户信息')
      }
    })
    .catch(() => {
      ElMessage.error('获取信息失败')
    })
}
/**
 * 获取问题类型标签
 */
const getQuestionTypeTag = (type) => {
  const types = {
    劳动纠纷: '',
    合同纠纷: 'success',
    婚姻家庭: 'warning',
    交通事故: 'danger',
    房产纠纷: 'info',
  }
  return types[type] || ''
}

/**
 * 查看律师详情
 */
const viewLawyerDetail = async (lawyer) => {
  try {
    const res = await getLawyerDetail(lawyer.id)
    if (res.code === 200 && res.data) {
      currentLawyer.value = {
        ...lawyer,
        lawyerName: res.data.name || lawyer.lawyerName,
        avatarUrl: res.data.avatarUrl || '',
        lawFirm: res.data.lawFirm || '',
        expertise: res.data.expertise || [],
        area: res.data.area || '',
        practiceYear: res.data.practiceYear || 0,
        rating: res.data.rating || 0,
        introduction: res.data.introduction || '',
      }
    } else {
      currentLawyer.value = lawyer
    }
    lawyerDialogVisible.value = true
  } catch (error) {
    console.error('获取律师详情失败:', error)
    currentLawyer.value = lawyer
    lawyerDialogVisible.value = true
  }
}

/**
 * 联系律师
 */
const contactLawyer = (lawyer) => {
  if (lawyer.status === 'accepted') {
    router.push({
      path: '/connectLawyer',
      query: { user_id: lawyer.userId },
    })
  } else {
    ElMessage.warning('该律师尚未接受您的申请')
  }
}

/**
 * 去找律师
 */
const goToFindLawyer = () => {
  router.push('/lawyerList')
}

/**
 * 查看详情（根据用户身份显示不同信息）
 */
const viewDetail = async (item) => {
  detailLoading.value = true
  detailDialogVisible.value = true

  // 重置 currentDetail，避免显示之前的信息
  currentDetail.value = null

  try {
    const res = await getConsultApplyDetail(item.id)
    if (res.code !== 200 || !res.data) {
      ElMessage.error('获取咨询详情失败')
      detailDialogVisible.value = false
      return
    }

    const consultData = res.data

    if (isLawyerUser.value) {
      if (consultData.userId) {
        const userRes = await getUserInfo(consultData.userId)
        if (userRes.code === 200 && userRes.data) {
          currentDetail.value = {
            type: 'user',
            consultData: consultData,
            userData: userRes.data,
          }
        } else {
          ElMessage.error('获取用户信息失败')
          // 即使获取用户信息失败，也要显示咨询基本信息
          currentDetail.value = {
            type: 'user',
            consultData: consultData,
            userData: null,
          }
        }
      } else {
        ElMessage.warning('该咨询记录没有关联用户')
        // 没有用户信息时，只显示咨询基本信息
        currentDetail.value = {
          type: 'user',
          consultData: consultData,
          userData: null,
        }
      }
    } else {
      if (consultData.lawyerId) {
        const lawyerRes = await getLawyerDetail(consultData.lawyerId)
        if (lawyerRes.code === 200 && lawyerRes.data) {
          currentDetail.value = {
            type: 'lawyer',
            consultData: consultData,
            lawyerData: lawyerRes.data,
          }
        } else {
          ElMessage.error('获取律师信息失败')
          // 即使获取律师信息失败，也要显示咨询基本信息
          currentDetail.value = {
            type: 'lawyer',
            consultData: consultData,
            lawyerData: null,
          }
        }
      } else {
        ElMessage.warning('该咨询记录没有关联律师')
        // 没有律师信息时，只显示咨询基本信息
        currentDetail.value = {
          type: 'lawyer',
          consultData: consultData,
          lawyerData: null,
        }
      }
    }
  } catch (error) {
    console.error('获取咨询详情失败:', error)
    ElMessage.error('加载详情失败')
    detailDialogVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

/**
 * 继续咨询
 */
const continueConsult = (item) => {
  if (!item.lawyerId) {
    ElMessage.warning('该咨询记录没有关联律师，无法继续咨询')
    return
  }

  if (item.applyStatus === 2) {
    ElMessage.warning('该咨询已被拒绝，无法继续咨询')
    return
  }

  router.push({
    path: '/connectLawyer',
    query: {
      user_id: item.userId,
    },
  })
}

/**
 * 标记为已解决
 */
const markAsResolved = async (item) => {
  if (item.applyStatus === 2) {
    ElMessage.warning('该咨询已被拒绝，无需标记已解决')
    return
  }

  try {
    const res = await updateConsultResolvedStatus(item.id, 1)
    if (res.code === 200) {
      ElMessage.success('标记成功')
      await fetchLawyerListAndHistory()
    } else {
      ElMessage.error(res.msg || '标记失败')
    }
  } catch (error) {
    console.error('标记已解决失败:', error)
    ElMessage.error('网络异常，标记失败')
  }
}

/**
 * 拒绝律师
 */
const rejectLawyer = async (consultData) => {
  try {
    // 构建请求数据
    const requestData = {
      id: consultData.id,
      userId: consultData.userId,
      lawyerId: consultData.lawyerId,
      consultType: consultData.consultType,
      title: consultData.title,
      description: consultData.description,
      applyTime: consultData.applyTime,
      applyStatus: 1, // 0: 待处理, 1: 已接受, 2: 已拒绝
      responseContent: consultData.responseContent,
      responseTime: consultData.responseTime,
      isResolved: consultData.isResolved,
      createTime: consultData.createTime,
      updateTime: consultData.updateTime,
      lawyerUserId: consultData.lawyerUserId,
      isPublicHelp: consultData.isPublicHelp,
      images: consultData.images || [],
    }

    // 调用后端接口
    const res = await cancelConsultApply(requestData)
    if (res.code === 200) {
      ElMessage.success('拒绝成功')
      // 关闭详情对话框
      detailDialogVisible.value = false
      // 刷新数据
      await fetchLawyerListAndHistory()
    } else {
      ElMessage.error(res.msg || '拒绝失败')
    }
  } catch (error) {
    console.error('拒绝律师失败:', error)
    ElMessage.error('网络异常，拒绝失败')
  }
}

/**
 * 删除咨询申请
 */
const handleDeleteConsultApply = async (consultId) => {
  try {
    // 调用后端接口
    const res = await deleteConsultApply(consultId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      // 关闭详情对话框
      detailDialogVisible.value = false
      // 刷新数据
      await fetchLawyerListAndHistory()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除咨询申请失败:', error)
    ElMessage.error('网络异常，删除失败')
  }
}

/**
 * 取消咨询申请
 */
const handleCancelConsult = async (consultId) => {
  try {
    // 调用后端接口
    const res = await cancelConsultById(consultId)
    if (res.code === 200) {
      ElMessage.success('取消咨询成功')
      // 关闭详情对话框
      detailDialogVisible.value = false
      // 刷新数据
      await fetchLawyerListAndHistory()
    } else {
      ElMessage.error(res.msg || '取消咨询失败')
    }
  } catch (error) {
    console.error('取消咨询申请失败:', error)
    ElMessage.error('网络异常，取消咨询失败')
  }
}

/**
 * 去咨询
 */
const goToConsult = () => {
  router.push('/inquiry')
}

/**
 * 打开律师回复弹窗
 */
const showResponseDialog = (item) => {
  if (item.applyStatus === 2) {
    ElMessage.warning('该咨询已被拒绝，无法回复')
    return
  }

  responseForm.consultId = item.id
  responseForm.responseContent = item.response || ''
  responseDialogVisible.value = true
}

/**
 * 提交律师回复
 */
const submitResponse = async () => {
  if (!responseFormRef.value) return

  await responseFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      responseLoading.value = true

      if (!responseForm.consultId) {
        ElMessage.error('咨询 ID 不存在')
        return
      }

      const res = await respondConsultApply(responseForm.consultId, responseForm.responseContent)

      if (res.code === 200) {
        ElMessage.success('回复成功')
        responseDialogVisible.value = false
        await fetchLawyerListAndHistory()
      } else {
        ElMessage.error(res.msg || '回复失败')
      }
    } catch (error) {
      console.error('提交回复异常:', error)
      ElMessage.error('网络异常，回复失败')
    } finally {
      responseLoading.value = false
    }
  })
}

// /**
//  * 标记为已解决（普通用户专用）
//  */
// const markAsResolved = async (item) => {
//   try {
//     const res = await updateConsultResolvedStatus(item.id, 1)
//     if (res.code === 200) {
//       ElMessage.success('已标记为已解决')
//       await fetchLawyerListAndHistory()
//     } else {
//       ElMessage.error(res.msg || '更新状态失败')
//     }
//   } catch (error) {
//     console.error('更新状态异常:', error)
//     ElMessage.error('更新状态失败')
//   }
// }

onMounted(() => {
  if (isLawyerUser.value) {
    activeTab.value = 'history'
  }

  fetchUserInfo()
  fetchLawyerListAndHistory()
})
</script>

<style scoped>
.user-info-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.search-options {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.search-form {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-profile-section {
  margin-bottom: 24px;
}

.profile-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: relative;
}

.edit-action {
  position: absolute;
  top: 24px;
  right: 24px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 40px;
  padding-bottom: 24px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 24px;
}

.avatar-section {
  text-align: center;
}
.avatar-section .el-avatar {
  width: 130px !important;
  height: 130px !important;
  font-size: 50px !important; /* 图标大小也相应调整 */
}
.user-name {
  font-size: 20px;
  font-weight: 600;
  margin: 12px 0 4px;
  color: #333;
}

.user-level {
  font-size: 14px;
  color: #999;
}

.profile-stats {
  display: flex;
  align-items: center;
  flex: 1;
  justify-content: center;
}

.stat-item {
  text-align: center;
  min-width: 100px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: #e4e7ed;
  margin: 0 20px;
}

.profile-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
}

.info-icon {
  margin-right: 8px;
  color: #409eff;
  font-size: 16px;
}

.info-label {
  color: #999;
  margin-right: 4px;
}

.info-content {
  color: #333;
  font-weight: 500;
}

.content-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.content-tabs {
  width: 100%;
}

.lawyer-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.lawyer-card {
  display: flex;
  align-items: center;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  transition: all 0.3s ease;
  gap: 16px;
}

.lawyer-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.lawyer-left {
  flex-shrink: 0;
}

.lawyer-middle {
  flex: 1;
}

.lawyer-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.lawyer-firm {
  font-size: 14px;
  color: #666;
  margin-bottom: 6px;
}

.lawyer-right {
  text-align: right;
  min-width: 180px;
}

.apply-date {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.apply-status {
  margin-bottom: 12px;
}

.contact-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s ease;
}

.history-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px dashed #e4e7ed;
}

.history-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.history-date {
  font-size: 13px;
  color: #999;
}

.history-content {
  margin-bottom: 16px;
}

.question-desc {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  margin-bottom: 16px;
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
}

.history-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
  position: relative;
}

.history-image-item {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.image-count {
  width: 80px;
  height: 80px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  font-size: 16px;
  font-weight: bold;
}

.lawyer-response {
  background: #f0f9ff;
  border-left: 3px solid #409eff;
  padding: 12px;
  border-radius: 6px;
}

.response-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.response-lawyer {
  font-weight: 600;
  color: #333;
  margin-right: 8px;
}

.response-content {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
  white-space: pre-wrap;
}

.history-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px dashed #e4e7ed;
}

.history-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.lawyer-detail-dialog {
  padding: 20px;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.header-info h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
}

.firm {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.rating {
  display: flex;
  align-items: center;
}

.dialog-content {
  max-height: 400px;
  overflow-y: auto;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #e6a23c;
  margin-top: 4px;
  line-height: 1.4;
}

.avatar-upload-section {
  width: 100%;
}

.avatar-uploader {
  width: 100%;
}

.avatar-preview {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px dashed #d9d9d9;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.avatar-preview .el-avatar {
  width: 100% !important;
  height: 100% !important;
  margin: 0 !important;
}

.avatar-preview:hover {
  border-color: #409eff;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background-color: #f0f0f0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

/* .avatar-icon {
  font-size: 480px;
  margin-bottom: 96px;
} */

.avatar-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.avatar-placeholder span {
  font-size: 12px;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.detail-dialog-content {
  max-height: 600px;
  overflow-y: auto;
  padding: 10px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 20px 0 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f0f0;
}

.section-title:first-child {
  margin-top: 0;
}

.section-title .el-icon {
  color: #409eff;
}

.consult-basic-info {
  margin-bottom: 20px;
}

.description-content {
  white-space: pre-wrap;
  line-height: 1.6;
  color: #333;
}

.consult-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.consult-image-item {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  cursor: pointer;
}

.lawyer-info-section,
.user-info-section {
  margin-top: 20px;
}

.lawyer-info-card,
.user-info-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-top: 12px;
}

.lawyer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #e4e7ed;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.info-content .name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.info-content .firm,
.info-content .account {
  font-size: 14px;
  color: #666;
}

.info-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.detail-row .label {
  color: #999;
  min-width: 80px;
  flex-shrink: 0;
}

.detail-row .value {
  color: #333;
  flex: 1;
}

.expertise-tags {
  display: inline-flex;
  flex-wrap: wrap;
}

.introduction {
  background: #fff;
  padding: 12px;
  border-radius: 6px;
  line-height: 1.6;
  color: #333;
  margin-top: 4px;
}

.response-section {
  margin-top: 20px;
}

.response-content {
  background: #f0f9ff;
  border-left: 4px solid #409eff;
  padding: 16px;
  border-radius: 6px;
  line-height: 1.6;
  color: #333;
  white-space: pre-wrap;
  margin-top: 12px;
}

.response-time {
  text-align: right;
  font-size: 13px;
  color: #999;
  margin-top: 8px;
  padding-right: 8px;
}

@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    gap: 20px;
  }

  .profile-stats {
    width: 100%;
  }

  .profile-info {
    grid-template-columns: 1fr;
  }

  .edit-action {
    position: static;
    margin-top: 20px;
    text-align: center;
  }

  .lawyer-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .lawyer-right {
    text-align: left;
    width: 100%;
    margin-top: 12px;
  }

  .contact-actions {
    justify-content: flex-start;
  }

  .history-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .history-footer {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .detail-dialog-content {
    max-height: none;
  }

  .info-header {
    flex-direction: column;
    text-align: center;
  }

  .detail-row {
    flex-direction: column;
    gap: 4px;
  }

  .detail-row .label {
    min-width: auto;
  }
}
</style>
