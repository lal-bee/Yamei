<template>
  <div class="comments-container">
    <div class="component-header">
      <div class="title">项目评论</div>
    </div>
    
<!--    <div class="comment-input">-->
<!--      <el-input-->
<!--        type="textarea"-->
<!--        :rows="3"-->
<!--        placeholder="请输入您对项目的评论或建议..."-->
<!--        v-model="commentText"-->
<!--        maxlength="1000"-->
<!--        show-word-limit-->
<!--      ></el-input>-->
<!--      <div class="comment-buttons">-->
<!--        <el-button type="primary" @click="submitComment" :loading="submitLoading">发表评论</el-button>-->
<!--      </div>-->
<!--    </div>-->
    
    <div class="comments-list" v-loading="loading">
      <div v-if="commentsList.length === 0" class="empty-comments">
        <i class="el-icon-chat-dot-square"></i>
        <p>暂无评论，快来发表第一条评论吧</p>
      </div>
      
      <div v-else class="comments-tree">
        <div v-for="(comment, index) in commentsList" :key="index" class="comment-item">
          <div class="comment-avatar">
            <el-avatar :size="40" :src="comment.userAvatar || defaultAvatar">{{ comment.userName ? comment.userName.substr(0, 1) : 'U' }}</el-avatar>
          </div>
          <div class="comment-content">
            <div class="comment-header">
              <span class="comment-user">{{ comment.userName }}</span>
              <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
            </div>
            <div class="comment-text">{{ comment.content }}</div>
            
            <div class="comment-actions">
              <span class="action-item" @click="replyTo(comment)">回复</span>
              <span class="action-item" v-if="canDelete(comment)" @click="deleteComment(comment.id)">删除</span>
            </div>
            
            <!-- 回复输入框 -->
            <div class="reply-input" v-if="replyState.showReply && replyState.commentId === comment.id">
              <el-input
                type="textarea"
                :rows="2"
                :placeholder="'回复 ' + comment.userName + '...'"
                v-model="replyState.replyText"
                maxlength="500"
                show-word-limit
              ></el-input>
              <div class="reply-buttons">
                <el-button size="small" @click="cancelReply">取消</el-button>
                <el-button size="small" type="primary" @click="submitReply(comment)" :loading="replyState.submitting">提交回复</el-button>
              </div>
            </div>
            
            <!-- 子评论 -->
            <div class="sub-comments" v-if="comment.children && comment.children.length > 0">
              <div v-for="(reply, replyIndex) in comment.children" :key="replyIndex" class="sub-comment-item">
                <div class="comment-avatar">
                  <el-avatar :size="30" :src="reply.userAvatar || defaultAvatar">{{ reply.userName ? reply.userName.substr(0, 1) : 'U' }}</el-avatar>
                </div>
                <div class="comment-content">
                  <div class="comment-header">
                    <span class="comment-user">{{ reply.userName }}</span>
                    <span class="comment-time">{{ formatDate(reply.createTime) }}</span>
                  </div>
                  <div class="comment-text">{{ reply.content }}</div>
                  
                  <div class="comment-actions">
                    <span class="action-item" @click="replyTo(comment)">回复</span>
                    <span class="action-item" v-if="canDelete(reply)" @click="deleteComment(reply.id)">删除</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "ProjectComments",
  props: {
    projectId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      commentsList: [],
      commentText: "",
      submitLoading: false,
      loading: false,
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      // 当前用户信息
      currentUser: JSON.parse(localStorage.getItem("xm-user") || "{}"),
      // 回复状态
      replyState: {
        showReply: false,
        commentId: null,
        replyText: "",
        submitting: false
      }
    };
  },
  created() {
    this.loadComments();
  },
  watch: {
    projectId: {
      handler(newVal) {
        if (newVal) {
          this.loadComments();
        }
      },
      immediate: true
    }
  },
  methods: {
    // 加载评论
    loadComments() {
      if (!this.projectId) return;
      
      this.loading = true;
      this.$request.get(`/project/comment/commentTree/${this.projectId}`).then(res => {
        this.loading = false;
        if (res.code === '200') {
          this.commentsList = res.data || [];
        }
      }).catch(() => {
        this.loading = false;
        this.$message.error("加载评论失败");
      });
    },
    
    // 提交评论
    submitComment() {
      if (!this.commentText.trim()) {
        this.$message.warning("评论内容不能为空");
        return;
      }
      
      if (!this.currentUser.id) {
        this.$message.warning("请先登录");
        return;
      }
      
      this.submitLoading = true;
      
      const data = {
        projectId: this.projectId,
        userId: this.currentUser.id,
        content: this.commentText,
        type: this.currentUser.role === 'TEACHER' ? 1 : 2, // 1:导师评论, 2:学生回复
        parentId: 0
      };
      
      this.$request.post("/project/comment/add", data).then(res => {
        this.submitLoading = false;
        if (res.code === '200') {
          this.$message.success("评论发表成功");
          this.commentText = "";
          this.loadComments();
        } else {
          this.$message.error(res.msg || "评论发表失败");
        }
      }).catch(() => {
        this.submitLoading = false;
        this.$message.error("评论发表失败");
      });
    },
    
    // 准备回复
    replyTo(comment) {
      this.replyState = {
        showReply: true,
        commentId: comment.id,
        replyText: "",
        submitting: false
      };
    },
    
    // 取消回复
    cancelReply() {
      this.replyState = {
        showReply: false,
        commentId: null,
        replyText: "",
        submitting: false
      };
    },
    
    // 提交回复
    submitReply(parentComment) {
      if (!this.replyState.replyText.trim()) {
        this.$message.warning("回复内容不能为空");
        return;
      }
      
      if (!this.currentUser.id) {
        this.$message.warning("请先登录");
        return;
      }
      
      this.replyState.submitting = true;
      
      const data = {
        projectId: this.projectId,
        userId: this.currentUser.id,
        content: this.replyState.replyText,
        type: this.currentUser.role === 'TEACHER' ? 1 : 2, // 1:导师评论, 2:学生回复
        parentId: parentComment.id
      };
      
      this.$request.post("/project/comment/add", data).then(res => {
        this.replyState.submitting = false;
        if (res.code === '200') {
          this.$message.success("回复发表成功");
          this.cancelReply();
          this.loadComments();
        } else {
          this.$message.error(res.msg || "回复发表失败");
        }
      }).catch(() => {
        this.replyState.submitting = false;
        this.$message.error("回复发表失败");
      });
    },
    
    // 删除评论
    deleteComment(commentId) {
      this.$confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$request.delete(`/project/comment/delete/${commentId}`).then(res => {
          if (res.code === '200') {
            this.$message.success("评论删除成功");
            this.loadComments();
          } else {
            this.$message.error(res.msg || "删除失败");
          }
        }).catch(() => {
          this.$message.error("删除失败");
        });
      }).catch(() => {});
    },
    
    // 判断是否可以删除评论
    canDelete(comment) {
      return this.currentUser.id && 
        (comment.userId === this.currentUser.id || 
         this.currentUser.role === 'ADMIN');
    },
    
    // 格式化日期
    formatDate(dateStr) {
      if (!dateStr) return '';
      return dateStr.substring(0, 19).replace('T', ' ');
    }
  }
};
</script>

<style scoped>
.comments-container {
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

.comment-input {
  margin-bottom: 30px;
}

.comment-buttons {
  margin-top: 10px;
  text-align: right;
}

.empty-comments {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.empty-comments i {
  font-size: 40px;
  margin-bottom: 10px;
}

.comment-item {
  display: flex;
  margin-bottom: 25px;
}

.comment-avatar {
  margin-right: 15px;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  margin-bottom: 8px;
}

.comment-user {
  font-weight: bold;
  font-size: 15px;
  color: #303133;
  margin-right: 10px;
}

.comment-time {
  font-size: 13px;
  color: #909399;
}

.comment-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
  word-break: break-all;
}

.comment-actions {
  margin-bottom: 10px;
}

.action-item {
  font-size: 13px;
  color: #909399;
  cursor: pointer;
  margin-right: 15px;
}

.action-item:hover {
  color: #409EFF;
}

.reply-input {
  margin: 10px 0 15px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.reply-buttons {
  margin-top: 10px;
  text-align: right;
}

.sub-comments {
  margin-left: 20px;
  margin-top: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  padding: 15px;
}

.sub-comment-item {
  display: flex;
  margin-bottom: 15px;
}

.sub-comment-item:last-child {
  margin-bottom: 0;
}
</style> 