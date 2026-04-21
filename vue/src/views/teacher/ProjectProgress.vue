<template>
  <div>
    <div style="margin-bottom: 20px">
      <h2>项目进度审批</h2>
    </div>
    <pending-progress :teacherId="teacherId" />
  </div>
</template>

<script>
import PendingProgress from '@/components/PendingProgress.vue'

export default {
  name: 'ProjectProgress',
  components: {
    PendingProgress
  },
  data() {
    return {
      teacherId: null
    }
  },
  created() {
    // 从本地存储中获取老师ID
    const user = JSON.parse(localStorage.getItem("xm-user") || '{}')
    if (user && user.id) {
      this.teacherId = user.id
    } else {
      this.$message.error('登录信息异常，请重新登录')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
h2 {
  font-weight: 500;
  color: #333;
  margin-bottom: 20px;
}
</style> 