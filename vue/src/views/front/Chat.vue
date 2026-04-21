<template>
  <div class="chat-container">
    <div class="chat-box">
      <div class="messages" ref="messagesContainer">
        <div class="message system">
          <div class="message-content">
            <div class="message-text">
              您好，我是AI智能助手，有什么可以帮助您的？
            </div>
          </div>
        </div>
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="message-content">
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
          </div>
        </div>
        <div v-if="loading" class="message ai">
          <div class="message-content">
            <div class="message-text">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="input-area">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="请输入您的问题..."
          @keyup.enter.native="sendMessage"
          :disabled="loading"
        ></el-input>
        <el-button 
          type="primary" 
          icon="el-icon-s-promotion" 
          @click="sendMessage" 
          :loading="loading"
          :disabled="!inputMessage.trim()"
        >发送</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Chat',
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false
    };
  },
  methods: {
    formatMessage(text) {
      // 将换行符转换为HTML换行
      return text.replace(/\n/g, '<br>');
    },
    async sendMessage(event) {
      // 阻止回车键默认行为
      if (event && event.preventDefault) {
        event.preventDefault();
      }
      
      if (!this.inputMessage.trim() || this.loading) return;
      
      const userMessage = this.inputMessage.trim();
      this.messages.push({ role: 'user', content: userMessage });
      this.inputMessage = '';
      this.loading = true;
      
      // 使用setTimeout确保滚动在DOM更新后执行
      setTimeout(this.scrollToBottom, 50);
      
      try {
        // 使用后端ChatController.java中定义的接口
        this.$request.get('/ai/generate', {
          params: { message: userMessage }
        }).then(res => {
          console.log('AI响应:', res);
          // 根据修改后的ChatController.java，处理返回的Result格式
          if (res.code === '200' && res.data && res.data.generation) {
            this.messages.push({ role: 'ai', content: res.data.generation });
          } else {
            // 显示错误消息
            const errorMsg = res.msg || '抱歉，我现在无法回答您的问题。';
            this.messages.push({ role: 'ai', content: errorMsg });
          }
          this.loading = false;
          setTimeout(this.scrollToBottom, 50);
        }).catch(error => {
          console.error('请求出错:', error);
          this.messages.push({ role: 'ai', content: '抱歉，服务暂时不可用，请稍后再试。' });
          this.loading = false;
          setTimeout(this.scrollToBottom, 50);
        });
      } catch (error) {
        console.error('请求处理出错:', error);
        this.messages.push({ role: 'ai', content: '抱歉，系统出现错误，请稍后再试。' });
        this.loading = false;
        setTimeout(this.scrollToBottom, 50);
      }
    },
    scrollToBottom() {
      if (this.$refs.messagesContainer) {
        this.$refs.messagesContainer.scrollTop = this.$refs.messagesContainer.scrollHeight;
      }
    }
  },
  mounted() {
    this.scrollToBottom();
  },
  updated() {
    this.scrollToBottom();
  }
};
</script>

<style scoped>
.chat-container {
  padding: 20px;
  height: calc(100vh - 100px);
  display: flex;
  justify-content: center;
}

.chat-box {
  width: 800px;
  max-width: 100%;
  height: 100%;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

.messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.message {
  margin-bottom: 15px;
  display: flex;
}

.message.user {
  justify-content: flex-end;
}

.message.ai, .message.system {
  justify-content: flex-start;
}

.message-content {
  max-width: 70%;
  padding: 10px 15px;
  border-radius: 10px;
  position: relative;
}

.user .message-content {
  background-color: #409EFF;
  color: white;
  border-top-right-radius: 0;
}

.ai .message-content, .system .message-content {
  background-color: #f0f0f0;
  color: #333;
  border-top-left-radius: 0;
}

.message-text {
  line-height: 1.5;
  word-break: break-word;
}

.input-area {
  padding: 15px;
  border-top: 1px solid #e0e0e0;
  display: flex;
  align-items: flex-start;
}

.input-area .el-input {
  margin-right: 10px;
  flex: 1;
}

.input-area .el-button {
  height: 52px;
  padding: 0 20px;
}

/* 打字指示器动画 */
.typing-indicator {
  display: flex;
  align-items: center;
  height: 20px;
}

.typing-indicator span {
  height: 8px;
  width: 8px;
  margin: 0 2px;
  background-color: #9E9EA1;
  display: block;
  border-radius: 50%;
  opacity: 0.4;
  animation: typing 1s infinite;
}

.typing-indicator span:nth-child(1) {
  animation-delay: 0s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0% {
    transform: translateY(0px);
    opacity: 0.4;
  }
  50% {
    transform: translateY(-5px);
    opacity: 0.8;
  }
  100% {
    transform: translateY(0px);
    opacity: 0.4;
  }
}
</style> 