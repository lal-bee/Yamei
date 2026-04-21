<template>
  <div class="progress-container">
    <div class="component-header">
      <div class="title">项目进度</div>
      <el-button type="primary" size="small" @click="showUpdateDialog" v-if="isCreator">更新进度</el-button>
    </div>
    
    <div class="progress-section">
      <el-progress :percentage="currentProgress" :format="progressFormat" :status="progressStatus"></el-progress>
      <div class="progress-info" v-if="currentProgress > 0">
        <div class="info-item">
          <span class="label">进度状态：</span>
          <span class="value progress-status-tag">
            <el-tag :type="getStatusTagType(currentProgress)">{{ getStatusText(currentProgress) }}</el-tag>
          </span>
        </div>
        <div class="info-item">
          <span class="label">最新进度：</span>
          <span class="value">{{ currentProgressDescription || '无进度描述' }}</span>
        </div>
        <div class="info-item">
          <span class="label">更新时间：</span>
          <span class="value">{{ formatDate(project.progressUpdateTime) }}</span>
        </div>
      </div>
      <div class="progress-empty" v-else>
        <i class="el-icon-warning-outline"></i>
        <span>暂无进度信息</span>
      </div>
    </div>
    
    <div class="history-section" v-if="progressList.length > 0">
      <div class="section-title">进度历史</div>
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in progressList"
          :key="index"
          :timestamp="formatDate(item.createTime)"
          :type="getTimelineItemType(item.progress)"
          placement="top"
        >
          <el-card>
            <div class="timeline-header">
              <span class="progress-percent">{{ item.progress }}%</span>
              <el-tag size="mini" :type="getStatusTagType(item.progress)">{{ getStatusText(item.progress) }}</el-tag>
              <span class="creator">由 {{ item.creatorName }} 更新</span>
            </div>
            <div class="progress-description">{{ getCleanDescription(item.description) }}</div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </div>
    
    <!-- 更新进度对话框 -->
    <el-dialog title="更新项目进度" :visible.sync="dialogVisible" width="550px">
      <el-form :model="progressForm" :rules="rules" ref="progressForm" label-width="80px">
        <el-form-item label="进度" prop="progress">
          <el-slider
            v-model="progressForm.progress"
            :step="5"
            show-stops
            :min="0"
            :max="100"
            show-input
            input-size="mini"
          ></el-slider>
          <div class="progress-status-preview">
            当前选择的进度状态：<el-tag size="mini" :type="getStatusTagType(progressForm.progress)">{{ getStatusText(progressForm.progress) }}</el-tag>
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            type="textarea"
            v-model="progressForm.description"
            :rows="4"
            placeholder="请详细描述当前项目进度的具体情况..."
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitProgress" :loading="submitLoading">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "ProjectProgress",
  props: {
    project: {
      type: Object,
      required: true
    },
    isCreator: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      progressList: [],
      dialogVisible: false,
      submitLoading: false,
      progressForm: {
        progress: 0,
        description: ""
      },
      rules: {
        progress: [{ required: true, message: "请选择项目进度", trigger: "change" }],
        description: [
          { required: true, message: "请输入进度描述", trigger: "blur" },
          { min: 5, max: 500, message: "描述长度应在5到500个字符之间", trigger: "blur" }
        ]
      }
    };
  },
  computed: {
    // 当前进度
    currentProgress() {
      return this.project.progress || 0;
    },
    // 当前进度描述
    currentProgressDescription() {
      return this.getCleanDescription(this.project.progressDescription) || '';
    },
    // 进度状态
    progressStatus() {
      const progress = this.currentProgress;
      if (progress >= 100) return 'success';
      if (progress > 80) return 'success';
      if (progress > 50) return 'warning';
      return '';
    }
  },
  created() {
    this.loadProgressHistory();
  },
  watch: {
    // 当项目ID变更时重新加载进度历史
    'project.id': function(newVal) {
      if (newVal) {
        this.loadProgressHistory();
      }
    }
  },
  methods: {
    // 加载进度历史
    loadProgressHistory() {
      if (!this.project.id) return;
      
      this.$request.get(`/project/progress/selectByProjectId/${this.project.id}`).then(res => {
        if (res.code === '200') {
          this.progressList = res.data || [];
        }
      });
    },
    
    // 显示更新进度对话框
    showUpdateDialog() {
      this.progressForm.progress = this.currentProgress || 0;
      this.progressForm.description = "";
      this.dialogVisible = true;
    },
    
    // 提交进度更新
    submitProgress() {
      this.$refs.progressForm.validate(valid => {
        if (valid) {
          this.submitLoading = true;
          
          const data = {
            projectId: this.project.id,
            projectName: this.project.name,
            progress: this.progressForm.progress,
            description: this.progressForm.description,
            creatorId: JSON.parse(localStorage.getItem("xm-user") || "{}").id,
            creatorName: JSON.parse(localStorage.getItem("xm-user") || "{}").name
          };
          
          this.$request.post("/project/progress/updateProgress", data).then(res => {
            this.submitLoading = false;
            if (res.code === '200') {
              this.$message.success("进度更新成功");
              this.dialogVisible = false;
              // 通知父组件更新项目信息
              this.$emit('progress-updated');
              // 重新加载进度历史
              this.loadProgressHistory();
            } else {
              this.$message.error(res.msg || "进度更新失败");
            }
          }).catch(() => {
            this.submitLoading = false;
            this.$message.error("进度更新失败");
          });
        }
      });
    },
    
    // 格式化进度显示
    progressFormat(percentage) {
      return percentage + '%';
    },
    
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return '';
      return dateStr.substring(0, 19).replace('T', ' ');
    },
    
    // 获取时间线项的类型
    getTimelineItemType(progress) {
      if (progress >= 100) return 'success';
      if (progress >= 50) return 'warning';
      return 'primary';
    },
    
    // 获取进度状态文本
    getStatusText(progress) {
      if (progress === 0) {
        return '未开始';
      } else if (progress < 30) {
        return '已启动';
      } else if (progress < 70) {
        return '进行中';
      } else if (progress < 100) {
        return '接近完成';
      } else {
        return '已完成';
      }
    },
    
    // 获取状态标签类型
    getStatusTagType(progress) {
      if (progress === 0) {
        return 'info';
      } else if (progress < 30) {
        return 'primary';
      } else if (progress < 70) {
        return 'warning';
      } else if (progress < 100) {
        return 'warning';
      } else {
        return 'success';
      }
    },
    
    // 从描述中清除状态信息，只获取用户填写的描述
    getCleanDescription(description) {
      if (!description) return '';
      
      // 尝试移除"当前项目状态：xxx - "部分
      const statusPattern = /当前项目状态：[^-]+ - /;
      return description.replace(statusPattern, '');
    }
  }
};
</script>

<style scoped>
.progress-container {
  margin-bottom: 30px;
}

.component-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.progress-section {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.progress-info {
  margin-top: 15px;
  color: #606266;
}

.info-item {
  margin-bottom: 5px;
  display: flex;
  align-items: center;
}

.label {
  font-weight: bold;
  color: #909399;
  margin-right: 10px;
}

.progress-status-tag {
  margin-right: 10px;
}

.progress-empty {
  margin-top: 15px;
  color: #909399;
  text-align: center;
}

.progress-empty i {
  margin-right: 5px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
}

.timeline-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.progress-percent {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
  margin-right: 10px;
}

.creator {
  color: #909399;
  font-size: 13px;
  margin-left: auto;
}

.progress-description {
  color: #606266;
  line-height: 1.6;
}

.progress-status-preview {
  margin-top: 5px;
  color: #606266;
  font-size: 12px;
}
</style> 