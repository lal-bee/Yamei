<template>
  <div>
    <h2>待评审项目</h2>
    <!-- 表格 -->
    <el-table :data="tableData" stripe border style="width: 100%">
      <el-table-column prop="id" label="ID" width="50"></el-table-column>
      <el-table-column prop="projectName" label="项目名称"></el-table-column>
      <el-table-column prop="statusName" label="评审状态">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'PENDING'" type="warning">待评审</el-tag>
          <el-tag v-if="scope.row.status === 'COMPLETED'" type="success">已完成</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="评分"></el-table-column>
      <el-table-column prop="createTime" label="分配时间"></el-table-column>
      <el-table-column prop="reviewTime" label="完成时间"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" @click="handleReview(scope.row)" v-if="scope.row.status === 'PENDING'">
            评审
          </el-button>
          <el-button type="info" @click="handleDetail(scope.row)" v-if="scope.row.status === 'COMPLETED'">
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div style="margin: 10px 0; text-align: right">
      <el-pagination
        :current-page="currentPage"
        :page-sizes="[5, 10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      ></el-pagination>
    </div>

    <!-- 评审对话框 -->
    <el-dialog :visible.sync="dialogVisible" title="项目评审" width="40%">
      <div v-if="projectDetail">

        <h3>{{ projectDetail.name }}</h3>
        <div class="info-item">
          <label>项目简介：</label>
          <div>{{ projectDetail.introduction }}</div>
        </div>
        <div class="info-item">
          <label>团队成员：</label>
          <div>{{ projectDetail.teamMembers }}</div>
        </div>
        <div class="info-item">
          <label>创建时间：</label>
          <div>{{ formatDate(projectDetail.createTime) }}</div>
        </div>
      </div>

      <el-form :model="form" label-width="80px">
        <el-form-item label="评分">
          <el-input-number v-model="form.score" :min="0" :max="100" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="评审意见">
          <el-input
            type="textarea"
            v-model="form.comment"
            rows="4"
            placeholder="请输入评审意见"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReview">提交评审</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog :visible.sync="detailDialogVisible" title="评审详情" width="40%">
      <div v-if="projectDetail">
        <h3>{{ projectDetail.name }}</h3>
        <div class="info-item">
          <label>项目简介：</label>
          <div>{{ projectDetail.introduction }}</div>
        </div>
        <div class="info-item">
          <label>团队成员：</label>
          <div>{{ projectDetail.teamMembers }}</div>
        </div>
        <div class="info-item">
          <label>创建时间：</label>
          <div>{{ formatDate(projectDetail.createTime) }}</div>
        </div>
      </div>

      <div class="review-detail">
        <div class="info-item">
          <label>评分：</label>
          <div>{{ currentReview.score }}</div>
        </div>
        <div class="info-item">
          <label>评审意见：</label>
          <div>{{ currentReview.comment }}</div>
        </div>
        <div class="info-item">
          <label>评审时间：</label>
          <div>{{ formatDate(currentReview.reviewTime) }}</div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from "@/utils/request";

export default {
  name: "ProjectReview",
  data() {
    return {
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      dialogVisible: false,
      detailDialogVisible: false,
      form: {
        id: null,
        score: null,
        comment: "",
        status: "COMPLETED",
      },
      currentReview: {},
      projectDetail: null,
    };
  },
  created() {
    this.load();
  },
  methods: {
    // 格式化日期为年月日时分秒
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      const seconds = String(date.getSeconds()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
    },
    // 加载评审数据
    load() {
      // 获取当前登录老师的ID
      const userStr = localStorage.getItem('xm-user');
      if (!userStr) {
        this.$message.error("请先登录");
        return;
      }
      
      const user = JSON.parse(userStr);
      console.log("当前用户信息:", user);
      
      // 确保使用正确的教师ID
      let teacherId = null;
      
      // 尝试不同的字段来获取教师ID
      if (user.role === 'TEACHER') {
        teacherId = user.id;
      } else if (user.teacherId) {
        teacherId = user.teacherId;
      } else if (user.teacher && user.teacher.id) {
        teacherId = user.teacher.id;
      }
      
      if (!teacherId) {
        this.$message.error("无法获取教师信息，请确认您是以教师身份登录");
        return;
      }
      
      console.log("教师ID:", teacherId);
      
      // 使用与ReviewAssignment.vue相同的请求方式
      request.get("/api/review/reviewer/" + teacherId).then((res) => {
        console.log("评审数据响应:", res);
        if (res.code === "200") { // 使用"0"作为成功码
          this.tableData = res.data;
          this.total = res.data.length;
        } else {
          this.$message.error(res.msg || "获取评审数据失败");
        }
      }).catch(err => {
        console.error("获取评审数据出错:", err);
        this.$message.error("获取评审数据出错");
      });
    },

    // 评审项目
    handleReview(row) {
      this.currentReview = row;
      this.form = {
        id: row.id,
        score: null,
        comment: "",
        status: "COMPLETED",
      };
      
      // 获取项目详情
      request.get("/project/selectById/" + row.projectId).then((res) => {
        this.projectDetail = res.data;
        this.dialogVisible = true;
      });
    },

    // 查看详情
    handleDetail(row) {
      this.currentReview = row;
      
      // 获取项目详情
      request.get("/project/selectById/" + row.projectId).then((res) => {
        this.projectDetail = res.data;
        this.detailDialogVisible = true;
      });
    },

    // 提交评审
    submitReview() {
      if (!this.form.score) {
        this.$message.error("请输入评分");
        return;
      }
      if (!this.form.comment) {
        this.$message.error("请输入评审意见");
        return;
      }

      request.put("/api/review", this.form).then((res) => {
        if (res.code === "200") {
          this.$message.success("评审提交成功");
          this.dialogVisible = false;
          this.load();
        } else {
          this.$message.error(res.msg);
        }
      });
    },

    // 分页
    handleCurrentChange(currentPage) {
      this.currentPage = currentPage;
    },

    handleSizeChange(pageSize) {
      this.pageSize = pageSize;
    },
  },
};
</script>

<style scoped>
.info-item {
  margin-bottom: 10px;
}
.info-item label {
  font-weight: bold;
  margin-right: 10px;
}
.review-detail {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}
</style> 