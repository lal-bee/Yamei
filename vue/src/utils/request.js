import axios from 'axios'
import router from "@/router";

// 创建可一个新的axios对象
const request = axios.create({
    // 设置直接的后端URL，使用正确的端口号9090
    baseURL: process.env.VUE_APP_BASEURL || 'http://localhost:9090',   // 后端的接口地址  ip:port
    timeout: 30000                          // 30s请求超时
    // 移除withCredentials设置，避免CORS问题
})

// request 拦截器
// 可以自请求发送前对请求做一些处理
// 比如统一加token，对请求参数统一加密
request.interceptors.request.use(config => {
    console.log('发送请求:', config.url, config);

    config.headers['Content-Type'] = 'application/json;charset=utf-8';        // 设置请求头格式
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
    config.headers['token'] = user.token  // 设置请求头

    return config
}, error => {
    console.error('请求拦截器错误:', error) // for debug
    return Promise.reject(error)
});

// response 拦截器
// 可以在接口响应后统一处理结果
request.interceptors.response.use(
    response => {
        console.log('收到响应:', response);
        let res = response.data;

        // 兼容服务端返回的字符串数据
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        if (res.code === '401') {
            router.push('/login')
        }
        return res;
    },
    error => {
        console.error('响应错误:', error);
        if (error.response) {
            console.error('错误状态码:', error.response.status);
            console.error('错误数据:', error.response.data);
        } else if (error.request) {
            console.error('没有收到响应，请求配置:', error.request);
        } else {
            console.error('请求设置错误:', error.message);
        }
        console.error('错误配置:', error.config);
        return Promise.reject(error)
    }
)

export default request