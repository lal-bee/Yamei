<template>
  <div class="customer-service">
    <div class="user-list">
      <div class="list-header">用户列表</div>
      <div class="user-item" v-for="item in userList" :key="item.user_id" 
           :class="{ active: currentUserId === item.user_id }" @click="selectUser(item)">
        <el-avatar :src="item.user_avatar" :size="40">{{ item.user_name?.charAt(0) }}</el-avatar>
        <div class="user-info">
          <div class="user-name">{{ item.user_name }}</div>
          <div class="last-message">{{ item.last_message }}</div>
        </div>
        <el-badge v-if="item.unread_count > 0" :value="item.unread_count" class="unread-badge"></el-badge>
      </div>
      <div v-if="!userList.length" class="empty-tip">暂无用户咨询</div>
    </div>

    <div class="chat-area">
      <div v-if="currentUserId" class="chat-container">
        <div class="chat-header">
          <span>与 {{ currentUserName }} 的对话</span>
        </div>
        <div class="chat-messages" ref="messagesRef">
          <div v-for="msg in messages" :key="msg.id" 
               :class="['message-item', msg.senderType === 'admin' ? 'admin' : 'user']">
            <div class="message-content">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.createTime) }}</div>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="inputMessage" type="textarea" :rows="3" placeholder="请输入消息..."
                    @keyup.enter.native="sendMessage"></el-input>
          <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">发送</el-button>
        </div>
      </div>
      <div v-else class="no-chat">
        <i class="el-icon-chat-dot-round" style="font-size: 60px; color: #ddd"></i>
        <p>请选择一个用户开始对话</p>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "CustomerService",
  data() {
    return {
      userList: [],
      currentUserId: null,
      currentUserName: '',
      messages: [],
      inputMessage: '',
      polling: null,
      lastMessageId: 0,
      user: JSON.parse(localStorage.getItem('xm-user') || '{}')
    }
  },
  created() {
    this.loadUserList()
  },
  beforeDestroy() {
    this.stopPolling()
  },
  methods: {
    loadUserList() {
      this.$request.get('/chat/userList').then(res => {
        this.userList = res.data || []
      })
    },
    selectUser(item) {
      this.currentUserId = item.user_id
      this.currentUserName = item.user_name
      this.loadMessages()
      this.markAsRead()
      this.startPolling()
    },
    loadMessages() {
      this.$request.get('/chat/history', { params: { userId: this.currentUserId } }).then(res => {
        this.messages = res.data || []
        if (this.messages.length > 0) {
          this.lastMessageId = this.messages[this.messages.length - 1].id
        }
        this.$nextTick(() => this.scrollToBottom())
      })
    },
    startPolling() {
      this.stopPolling()
      this.polling = setInterval(() => {
        this.$request.get('/chat/poll', {
          params: { userId: this.currentUserId, lastId: this.lastMessageId, timeout: 5 }
        }).then(res => {
          if (res.data && res.data.length > 0) {
            this.messages.push(...res.data)
            this.lastMessageId = res.data[res.data.length - 1].id
            this.$nextTick(() => this.scrollToBottom())
            this.loadUserList() // 刷新用户列表
          }
        })
      }, 5000)
    },
    stopPolling() {
      if (this.polling) {
        clearInterval(this.polling)
        this.polling = null
      }
    },
    sendMessage() {
      if (!this.inputMessage.trim()) return
      this.$request.post('/chat/sendAdmin', {
        userId: this.currentUserId,
        adminId: this.user.id,
        content: this.inputMessage
      }).then(res => {
        if (res.code === '200') {
          this.messages.push({
            id: Date.now(),
            content: this.inputMessage,
            senderType: 'admin',
            createTime: new Date().toISOString()
          })
          this.inputMessage = ''
          this.$nextTick(() => this.scrollToBottom())
        }
      })
    },
    markAsRead() {
      this.$request.put('/chat/readByAdmin', null, { params: { userId: this.currentUserId } })
      const user = this.userList.find(u => u.user_id === this.currentUserId)
      if (user) user.unread_count = 0
    },
    scrollToBottom() {
      const container = this.$refs.messagesRef
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped>
.customer-service {
  display: flex;
  height: calc(100vh - 150px);
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}
.user-list {
  width: 280px;
  border-right: 1px solid #e5e5e5;
  overflow-y: auto;
}
.list-header {
  padding: 15px;
  font-weight: bold;
  border-bottom: 1px solid #e5e5e5;
  background: #fafafa;
}
.user-item {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  cursor: pointer;
  border-bottom: 1px solid #f5f5f5;
  position: relative;
}
.user-item:hover {
  background: #f5f5f5;
}
.user-item.active {
  background: #FDF8F0;
}
.user-info {
  flex: 1;
  margin-left: 10px;
  overflow: hidden;
}
.user-name {
  font-weight: 500;
  color: #333;
}
.last-message {
  font-size: 12px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.unread-badge {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
}
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}
.chat-header {
  padding: 15px;
  font-weight: bold;
  border-bottom: 1px solid #e5e5e5;
  background: #fafafa;
}
.chat-messages {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  background: #f5f5f5;
}
.chat-messages::after {
  content: '';
  display: table;
  clear: both;
}
.message-item {
  margin-bottom: 15px;
  max-width: 60%;
  display: inline-block;
  clear: both;
}
.message-item.user {
  float: left;
}
.message-item.admin {
  float: right;
}
.message-content {
  padding: 10px 15px;
  border-radius: 8px;
  word-break: break-word;
  display: inline-block;
}
.message-item.user .message-content {
  background: #fff;
}
.message-item.admin .message-content {
  background: #B8860B;
  color: #fff;
}
.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 5px;
}
.message-item.admin .message-time {
  text-align: right;
}
.chat-input {
  padding: 15px;
  border-top: 1px solid #e5e5e5;
  display: flex;
  gap: 10px;
}
.chat-input .el-textarea {
  flex: 1;
}
.no-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
}
.empty-tip {
  padding: 20px;
  text-align: center;
  color: #999;
}
</style>
