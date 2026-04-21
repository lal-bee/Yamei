<template>
  <div class="home-container">

  </div>
</template>

<script>
export default {
  data() {
    return {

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

    window.addEventListener('scroll', this.checkScroll)
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.checkScroll)
  },
  methods: {


    navTo(url) {
      // 将url字符串解析为路径和查询参数
      const [path, query] = url.split('?')
      const queryObj = {}
      if (query) {
        const [key, value] = query.split('=')
        queryObj[key] = value
      }
      // 使用router.push进行导航
      this.$router.push({
        path: path,
        query: queryObj
      })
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
