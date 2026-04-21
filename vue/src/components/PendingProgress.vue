<template>
  <div class="pending-progress-container">
    <el-tabs v-model="activeKey">
      <el-tab-pane label="待审批进度" name="pending">
        <el-card v-if="pendingList.length === 0" class="empty-content">
          <div class="empty-tip">暂无待审批的项目进度</div>
        </el-card>
        <div v-else>
          <el-pagination
              background
              layout="prev, pager, next"
              :total="pendingList.length"
              :page-size="5"
              @current-change="handlePendingChange"
              style="margin-bottom: 15px"
          ></el-pagination>

          <el-card v-for="(item, index) in currentPendingList" :key="index" class="progress-item">
            <div slot="header" class="progress-title">
              <div>
                {{ item.projectName }} - {{ item.progress }}% 完成度
                <el-tag type="warning">待审批</el-tag>
              </div>
            </div>

            <div class="progress-info">
              <div class="info-item">
                <span class="label">提交时间:</span>
                <span>{{ formatDate(item.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">提交人:</span>
                <span>{{ item.creatorName }}</span>
              </div>
            </div>

            <div class="progress-detail">
              <div class="progress-bar">
                <el-progress
                    :percentage="item.progress"
                    :status="getProgressStatus(item.progress)"
                ></el-progress>
              </div>
              <div class="progress-content">
                <p class="content-title">进度内容:</p>
                <p class="content-body">{{ item.description }}</p>
              </div>
            </div>

            <div class="action-area">
              <el-form label-width="80px">
                <el-form-item label="审批反馈">
                  <el-input
                      type="textarea"
                      v-model="item.feedback"
                      placeholder="请输入对此进度的反馈意见（拒绝时必填）"
                      :rows="3"
                  ></el-input>
                </el-form-item>
                <el-form-item>
                  <el-button
                      type="primary"
                      @click="confirmProgress(item)"
                  >确认通过
                  </el-button>
                  <el-button
                      type="danger"
                      @click="rejectProgress(item)"
                  >拒绝
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-card>
        </div>
      </el-tab-pane>

      <el-tab-pane label="已处理进度" name="processed">
        <el-card v-if="processedList.length === 0" class="empty-content">
          <div class="empty-tip">暂无已处理的项目进度</div>
        </el-card>
        <div v-else>
          <el-pagination
              background
              layout="prev, pager, next"
              :total="processedList.length"
              :page-size="5"
              @current-change="handleProcessedChange"
              style="margin-bottom: 15px"
          ></el-pagination>

          <el-card v-for="(item, index) in currentProcessedList" :key="index" class="progress-item">
            <div slot="header" class="progress-title">
              <div>
                {{ item.projectName }} - {{ item.progress }}% 完成度
                <el-tag :type="item.confirmStatus === 1 ? 'success' : 'danger'">
                  {{ item.confirmStatus === 1 ? '已通过' : '已拒绝' }}
                </el-tag>
              </div>
            </div>

            <div class="progress-info">
              <div class="info-item">
                <span class="label">提交时间:</span>
                <span>{{ formatDate(item.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="label">提交人:</span>
                <span>{{ item.creatorName }}</span>
              </div>
              <div class="info-item">
                <span class="label">处理时间:</span>
                <span>{{ formatDate(item.confirmTime) }}</span>
              </div>
            </div>

            <div class="progress-detail">
              <div class="progress-bar">
                <el-progress
                    :percentage="item.progress"
                    :status="getProgressStatus(item.progress)"
                ></el-progress>
              </div>
              <div class="progress-content">
                <p class="content-title">进度内容:</p>
                <p class="content-body">{{ item.description }}</p>
              </div>
              <div class="feedback-content" v-if="item.teacherFeedback">
                <p class="content-title">审批反馈:</p>
                <p class="content-body">{{ item.teacherFeedback }}</p>
              </div>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
        title="操作确认"
        :visible.sync="dialogVisible"
        width="30%">
      <span>{{ dialogMessage }}</span>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="executeAction">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'PendingProgress',
  props: {
    teacherId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      loading: false,
      activeKey: 'pending',
      pendingList: [],
      processedList: [],
      pendingCurrentPage: 1,
      processedCurrentPage: 1,
      dialogVisible: false,
      dialogMessage: '',
      actionType: '',
      currentItem: null
    };
  },
  computed: {
    currentPendingList() {
      const start = (this.pendingCurrentPage - 1) * 5;
      const end = start + 5;
      return this.pendingList.slice(start, end);
    },
    currentProcessedList() {
      const start = (this.processedCurrentPage - 1) * 5;
      const end = start + 5;
      return this.processedList.slice(start, end);
    }
  },
  created() {
    this.loadPendingList();
    this.loadProcessedList();
  },
  methods: {
    handlePendingChange(page) {
      this.pendingCurrentPage = page;
    },
    handleProcessedChange(page) {
      this.processedCurrentPage = page;
    },
    loadPendingList() {
      this.loading = true;
      this.$request.get(`/project/progress/teacher/pending/${this.teacherId}`).then(res => {
        this.loading = false;
        if (res.code === '200') {
          this.pendingList = res.data || [];
          // 为每个项添加反馈字段并确保响应性
          this.pendingList.forEach(item => {
            this.$set(item, 'feedback', '');
          });
        } else {
          this.$message.error(res.msg || '获取待审批进度失败');
        }
      }).catch(error => {
        this.loading = false;
        console.error('获取待审批进度失败:', error);
        this.$message.error('网络错误，请稍后重试');
      });
    },

    loadProcessedList() {
      this.loading = true;
      this.$request.get(`/project/progress/teacher/processed/${this.teacherId}`).then(res => {
        this.loading = false;
        if (res.code === '200') {
          this.processedList = res.data || [];
        } else {
          this.$message.error(res.msg || '获取已处理进度失败');
        }
      }).catch(error => {
        this.loading = false;
        console.error('获取已处理进度失败:', error);
        this.$message.error('网络错误，请稍后重试');
      });
    },

    confirmProgress(item) {
      this.dialogMessage = '确定要通过此项目进度吗？';
      this.actionType = 'confirm';
      this.currentItem = item;
      this.dialogVisible = true;
    },

    rejectProgress(item) {
      if (!item.feedback) {
        this.$message.warning('拒绝时必须填写反馈意见');
        return;
      }

      this.dialogMessage = '确定要拒绝此项目进度吗？';
      this.actionType = 'reject';
      this.currentItem = item;
      this.dialogVisible = true;
    },

    executeAction() {
      this.dialogVisible = false;

      if (!this.currentItem) return;

      const item = this.currentItem;
      const data = {
        teacherId: this.teacherId,
        teacherName: JSON.parse(localStorage.getItem("xm-user") || "{}").name || '老师',
        feedback: item.feedback
      };

      const url = this.actionType === 'confirm'
          ? `/project/progress/teacher/confirm/${item.id}`
          : `/project/progress/teacher/reject/${item.id}`;

      this.$request.post(url, data).then(res => {
        console.log("进度确认了....")
        console.log(res)
        if (res.code === '200') {
          // 如果是确认通过，更新项目进度

          // 调用更新项目进度的接口
          this.$request.put(`/project/updateProgress?projectId=${item.projectId}&progress=${item.progress}`).then(updateRes => {
            if (updateRes.code === '200') {
              this.$message.success('已确认通过该进度，并已更新项目进度');
            } else {
              this.$message.error('进度审批成功，但更新项目进度失败：' + updateRes.msg);
            }
          }).catch(error => {
            console.error('更新项目进度失败:', error);
            this.$message.error('进度审批成功，但更新项目进度失败');
          });


          // 重新加载列表
          this.loadPendingList();
          this.loadProcessedList();
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      }).catch(error => {
        console.error('操作失败:', error);
        this.$message.error('网络错误，请稍后重试');
      });

      this.currentItem = null;
    },

    formatDate(dateStr) {
      if (!dateStr) return '未知时间';
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
    },

    getProgressStatus(percentage) {
      if (percentage >= 100) {
        return 'success';
      } else if (percentage > 50) {
        return 'warning';
      } else {
        return null;
      }
    }
  }
};
</script>

<style scoped>
.pending-progress-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 4px;
}

.progress-item {
  margin-bottom: 20px;
}

.progress-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.progress-info {
  margin-bottom: 15px;
  color: #606266;
}

.info-item {
  margin-bottom: 5px;
}

.label {
  font-weight: bold;
  margin-right: 5px;
}

.empty-content {
  text-align: center;
  padding: 40px 0;
}

.empty-tip {
  color: #909399;
  font-size: 14px;
}

.progress-detail {
  margin: 15px 0;
}

.progress-bar {
  margin-bottom: 15px;
}

.content-title {
  font-weight: bold;
  margin-bottom: 5px;
  color: #303133;
}

.content-body {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #606266;
  white-space: pre-wrap;
  line-height: 1.5;
}

.feedback-content {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #dcdfe6;
}

.action-area {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}
</style> 