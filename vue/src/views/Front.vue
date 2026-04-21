<template>
  <div class="home-container">
    <div class="main-content">
      <!-- 轮播图区域 -->
      <el-card class="carousel-card" shadow="hover">
        <el-carousel height="350px" indicator-position="outside">
          <el-carousel-item v-for="item in carousel" :key="item">
            <img :src="item" alt="" class="carousel-image">
            <div class="carousel-overlay">
              <h2 class="overlay-title animated fadeInUp">欢迎来到校园社团</h2>
              <p class="overlay-subtitle animated fadeInUp">发现你的兴趣，展示你的才华</p>
              <el-button type="primary" round class="overlay-btn animated fadeInUp">
                <i class="el-icon-discover"></i> 探索社团
              </el-button>
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-card>

      <!-- 主要内容区域 -->
      <div class="section-title">
        <div class="title-line"></div>
        <div class="title-content">校园动态</div>
        <div class="title-line"></div>
      </div>

      <el-row :gutter="20" class="content-section">
        <!-- 社团活动区域 -->
        <el-col :span="12">
          <el-card class="content-card fancy-card" shadow="hover">
            <div slot="header" class="card-header">
              <i class="el-icon-star-on"></i>
              <span class="card-title">社团活动</span>
              <div class="card-decoration"></div>
            </div>
            <el-empty v-if="activityData.length === 0" description="暂无活动信息"></el-empty>
            <div v-else>
              <el-card v-for="item in activityData" :key="item.id"
                       class="activity-item" shadow="never" @click.native="navTo('/front/activityDetail?id=' + item.id)">
                <el-row :gutter="10">
                  <el-col :span="6">
                    <div class="image-container">
                      <img :src="item.img" alt="" class="activity-image">
                      <div class="image-overlay">
                        <i class="el-icon-view"></i>
                      </div>
                    </div>
                  </el-col>
                  <el-col :span="18">
                    <div class="activity-title">{{ item.name }}</div>
                    <div class="activity-desc">{{ item.description }}</div>
                    <div class="activity-time">
                      <i class="el-icon-time"></i> {{ item.time }}
                    </div>
                  </el-col>
                </el-row>
              </el-card>
              <div class="pagination-wrapper">
                <el-pagination
                    background
                    @current-change="handleActivityCurrentChange"
                    :current-page="activityPageNum"
                    :page-size="activityPageSize"
                    layout="prev, pager, next"
                    :total="activityTotal">
                </el-pagination>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 社团资讯区域 -->
        <el-col :span="12">
          <el-card class="content-card fancy-card" shadow="hover">
            <div slot="header" class="card-header">
              <i class="el-icon-news"></i>
              <span class="card-title">社团资讯</span>
              <div class="card-decoration"></div>
            </div>
            <el-empty v-if="informationData.length === 0" description="暂无资讯信息"></el-empty>
            <div v-else>
              <el-card v-for="item in informationData" :key="item.id"
                       class="info-item" shadow="never" @click.native="navTo('/front/informationDetail?id=' + item.id)">
                <div class="info-title">
                  <i class="el-icon-info"></i>
                  {{ item.name }}
                </div>
                <div class="info-time">
                  <i class="el-icon-date"></i> {{ item.time }}
                </div>
                <div class="info-tag">最新</div>
              </el-card>
              <div class="pagination-wrapper">
                <el-pagination
                    background
                    @current-change="handleInformationCurrentChange"
                    :current-page="informationPageNum"
                    :page-size="informationPageSize"
                    layout="prev, pager, next"
                    :total="informationTotal">
                </el-pagination>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 优秀社团区域 -->
      <div class="section-title">
        <div class="title-line"></div>
        <div class="title-content">优秀社团</div>
        <div class="title-line"></div>
      </div>

      <el-card class="club-card fancy-card" shadow="hover">
        <div slot="header" class="card-header">
          <i class="el-icon-trophy"></i>
          <span class="card-title">风采展示</span>
          <div class="card-decoration"></div>
        </div>
        <el-empty v-if="departmentData.length === 0" description="暂无社团信息"></el-empty>
        <div v-else class="club-container">
          <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="item in departmentData" :key="item.id" class="club-col">
            <el-card shadow="hover" class="club-item" @click.native="navTo('/front/departmentDetail?id=' + item.id)">
              <div class="club-badge"><i class="el-icon-medal"></i></div>
              <div class="club-ribbon">优秀社团</div>
              <img :src="item.img" alt="" class="club-image">
              <div class="club-name">
                <i class="el-icon-s-flag"></i> {{ item.name }}
              </div>
              <el-button type="primary" size="mini" round class="view-btn">
                <i class="el-icon-view"></i> 查看详情
              </el-button>
            </el-card>
          </el-col>
        </div>
      </el-card>

      <!-- 加入社团区域 -->
      <div class="join-section">
        <div class="join-container">
          <div class="join-text">
            <h3>找到你的兴趣圈子</h3>
            <p>加入校园社团，开启精彩大学生活</p>
          </div>
          <el-button type="primary" size="medium" round class="join-btn">
            <i class="el-icon-plus"></i> 加入社团
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      carousel: [
        require('@/assets/imgs/lun-1.png'),
        require('@/assets/imgs/lun-2.png'),
        require('@/assets/imgs/lun-3.png'),
      ],
      departmentData: [],
      activityData: [],
      activityPageNum: 1,
      activityPageSize: 3,
      activityTotal: 0,

      informationData: [],
      informationPageNum: 1,
      informationPageSize: 6,
      informationTotal: 0,
    }
  },
  mounted() {
    this.loadDepartment()
    this.loadActivity()
    this.loadInformation()
    window.addEventListener('scroll', this.checkScroll)
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.checkScroll)
  },
  methods: {
    loadInformation(pageNum) {
      if (pageNum) this.informationPageNum = pageNum
      this.$request.get('/information/selectPage2', {
        params: {
          pageNum: this.informationPageNum,
          pageSize: this.informationPageSize,
        }
      }).then(res => {
        if (res.code === '200') {
          this.informationData = res.data?.list
          this.informationTotal = res.data?.total
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    loadActivity(pageNum) {
      if (pageNum) this.activityPageNum = pageNum
      this.$request.get('/activity/selectPage', {
        params: {
          pageNum: this.activityPageNum,
          pageSize: this.activityPageSize,
        }
      }).then(res => {
        if (res.code === '200') {
          this.activityData = res.data?.list
          this.activityTotal = res.data?.total
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    loadDepartment() {
      this.$request.get('/department/selectAll').then(res => {
        if (res.code === '200') {
          this.departmentData = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    navTo(url) {
      location.href = url
    },
    handleActivityCurrentChange(pageNum) {
      this.loadActivity(pageNum)
    },
    handleInformationCurrentChange(pageNum) {
      this.loadInformation(pageNum)
    },
    checkScroll() {
      const elements = document.querySelectorAll('.animated-on-scroll')
      elements.forEach(element => {
        const position = element.getBoundingClientRect()
        if (position.top < window.innerHeight && position.bottom >= 0) {
          element.classList.add('appear')
        }
      })
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f8f9fa;
  padding: 30px 0;

  background-size: 200px;
}

.main-content {
  width: 85%;
  max-width: 1200px;
  margin: 0 auto;
}

.carousel-card {
  margin-bottom: 30px;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.12) !important;
  border: none;
  position: relative;
}

.carousel-card::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 10%;
  right: 10%;
  height: 10px;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 50%;
  z-index: -1;
}

.carousel-image {
  width: 100%;
  height: 350px;
  object-fit: cover;
  border-radius: 10px;
  filter: brightness(0.85);
  transition: all 0.5s;
}

.el-carousel__item:hover .carousel-image {
  transform: scale(1.05);
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 50px;
  background: linear-gradient(to top, rgba(0,0,0,0.7) 0%, rgba(0,0,0,0) 100%);
  color: white;
  text-align: center;
}

.overlay-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.overlay-subtitle {
  font-size: 18px;
  margin: 0 0 20px;
  text-shadow: 1px 1px 3px rgba(0,0,0,0.5);
}

.overlay-btn {
  padding: 10px 25px;
  font-weight: bold;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.section-title {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 40px 0 20px;
}

.title-line {
  height: 1px;
  width: 80px;
  background: linear-gradient(to right, transparent, #409EFF, transparent);
}

.title-content {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin: 0 15px;
  position: relative;
}

.title-content::before, .title-content::after {
  content: "✦";
  font-size: 14px;
  color: #67C23A;
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
}

.title-content::before {
  left: -20px;
}

.title-content::after {
  right: -20px;
}

.content-section {
  margin-bottom: 30px;
}

.content-card {
  height: 100%;
  border-radius: 15px;
  border: none;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.08) !important;
  transition: all 0.3s;
}

.fancy-card {
  position: relative;
  overflow: hidden;
  background-color: white;
}

.fancy-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 5px;
  background: linear-gradient(to right, #409EFF, #67C23A);
  z-index: 1;
}

.card-header {
  display: flex;
  align-items: center;
  color: #409EFF;
  font-weight: bold;
  position: relative;
  padding-bottom: 10px;
  border-bottom: 1px dashed #ebeef5;
}

.card-title {
  margin-left: 8px;
  font-size: 18px;
}

.card-decoration {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  width: 30px;
  height: 30px;
  background-image: radial-gradient(circle, #409EFF 10%, transparent 10%),
  radial-gradient(circle, #409EFF 10%, transparent 10%);
  background-size: 10px 10px;
  background-position: 0 0, 5px 5px;
  opacity: 0.2;
}

.activity-item {
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 10px;
  border: none;
  background-color: #f9fcff;
}

.activity-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1) !important;
}

.activity-item:hover::after {
  opacity: 1;
}

.image-container {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 3px 6px rgba(0, 0, 0, 0.1);
  position: relative;
}

.activity-image {
  width: 100%;
  height: 80px;
  object-fit: cover;
  transition: all 0.5s;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  font-size: 24px;
  opacity: 0;
  transition: all 0.3s;
}

.activity-item:hover .image-overlay {
  opacity: 1;
}

.activity-item:hover .activity-image {
  transform: scale(1.1);
}

.activity-title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.activity-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.activity-time {
  font-size: 12px;
  color: #909399;
  text-align: right;
}

.info-item {
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 10px;
  border: none;
  padding: 12px;
  position: relative;
  background-color: #f9fcff;
}

.info-item:hover {
  transform: translateX(5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1) !important;
  background-color: #f0f9ff;
}

.info-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.info-time {
  font-size: 12px;
  color: #909399;
  text-align: right;
}

.info-tag {
  position: absolute;
  top: -5px;
  right: -5px;
  background-color: #F56C6C;
  color: white;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 10px;
  box-shadow: 0 3px 5px rgba(245, 108, 108, 0.3);
}

.club-card {
  border-radius: 15px;
  background-color: white;
  margin-bottom: 30px;
}

.club-container {
  display: flex;
  flex-wrap: wrap;
  margin: 0 -10px;
}

.club-col {
  padding: 10px;
}

.club-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s;
  height: 100%;
  border-radius: 15px;
  border: none;
  position: relative;
  overflow: hidden;
  background-color: #f9fcff;
}

.club-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 30px;
  height: 30px;
  background-color: #f56c6c;
  color: white;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 16px;
  box-shadow: 0 3px 5px rgba(0, 0, 0, 0.2);
  z-index: 1;
}

.club-ribbon {
  position: absolute;
  top: 25px;
  left: -35px;
  background-color: #E6A23C;
  color: white;
  font-size: 12px;
  padding: 3px 30px;
  transform: rotate(-45deg);
  box-shadow: 0 3px 5px rgba(0, 0, 0, 0.2);
  z-index: 1;
}

.club-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15) !important;
}

.club-image {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  margin: 25px 0 15px;
  border: 4px solid #ebeef5;
  transition: all 0.3s;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.club-item:hover .club-image {
  border-color: #409EFF;
  transform: scale(1.05);
}

.club-name {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
  text-align: center;
  font-weight: bold;
}

.view-btn {
  margin: 10px auto 20px;
  box-shadow: 0 3px 5px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}

.view-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 8px rgba(64, 158, 255, 0.5);
}

.pagination-wrapper {
  text-align: right;
  margin-top: 20px;
}

.el-pagination.is-background .el-pager li:not(.disabled).active {
  background-color: #409EFF;
  color: white;
}

.el-carousel__indicators {
  transform: translateY(10px);
}

.el-carousel__button {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.7);
}

.el-carousel__item--card.is-active {
  transform: scale(1.05);
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.2);
}

/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translate3d(0, 50px, 0);
  }
  to {
    opacity: 1;
    transform: translate3d(0, 0, 0);
  }
}

.animated {
  animation-duration: 1s;
  animation-fill-mode: both;
}

.fadeInUp {
  animation-name: fadeInUp;
}

.animated:nth-child(2) {
  animation-delay: 0.2s;
}

.animated:nth-child(3) {
  animation-delay: 0.4s;
}

.animated-on-scroll {
  opacity: 0;
  transform: translateY(30px);
  transition: all 0.8s ease-out;
}

.animated-on-scroll.appear {
  opacity: 1;
  transform: translateY(0);
}

/* 加入社团区块 */
.join-section {
  margin: 30px 0 50px;
  background: linear-gradient(135deg, #409EFF, #67C23A);
  border-radius: 15px;
  padding: 30px;
  color: white;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.12);
  position: relative;
  overflow: hidden;
}

.join-section::before {
  content: '';
  position: absolute;
  top: -20px;
  right: -20px;
  width: 200px;
  height: 200px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.join-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.join-text h3 {
  font-size: 24px;
  margin-bottom: 5px;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
}

.join-text p {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.join-btn {
  background-color: white;
  color: #409EFF;
  padding: 12px 25px;
  font-weight: bold;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
  border: none;
}

.join-btn:hover {
  background-color: #f5f7fa;
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
}
</style>
